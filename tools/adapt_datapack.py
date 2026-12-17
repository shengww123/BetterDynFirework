#!/usr/bin/env python3
# -*- coding: utf-8 -*-
"""
adapt_datapack.py — 把原版 DynFirework 数据包命令适配为 BetterDynFirework 插件命令
================================================================================

输入：一个目录，里面是形如 ``0.mcfunction``、``1.mcfunction`` … 的逐 tick 函数文件
      （即原版 DynFirework 仓库的 ``step1`` / ``dist`` 等目录）。

输出：一个可直接放进服务端 ``world/datapacks/`` 的数据包目录，包含
      ``pack.mcmeta`` 与 ``data/<namespace>/function/<原文件名>``。

适配规则
--------
1. ``particle minecraft:dust_color_transition{from_color:[..],scale:..,to_color:[..]} x y z dx dy dz speed count force``
   → 合并进当前 tick 的 ``dfpbatch [[x,y,z,r1,g1,b1,r2,g2,b2,0,0,0,<dust_lifetime>,0], ...]``。
   颜色 0..1 浮点 → 0..255 整数（0.8627→220、0.3922→100、0.902→230）；位置原样保留；
   速度 0；lifetime 默认 20 tick（对应生成器 lifetime=1.0s）；``scale``/``delta`` 不保留
   （dfpbatch 的粒子大小固定 0.3；原文的随机散布改为精确点位，轨迹更干净）。
2. ``particle minecraft:end_rod x y z dx dy dz speed count force``，三种模式（``--end-rod-mode``）：
   - ``batch``（默认）：展开为 ``count`` 个白色粒子（255,255,255 → 255,255,255）并入同一 tick 的
     ``dfpbatch``；当 ``count==1`` 且 delta 为 0 时位置原样保留；否则按原 delta 做确定性高斯抖动
     （σ = delta，每轴独立，随机种子 = tick*100000 + 源文件行号），近似原版的随机散布。
   - ``constant``：展开为 ``count`` 条 ``dfp constant ...``（白色恒定大小粒子，参数见 CLI 选项）。
   - ``vanilla``：原样保留原版 end_rod 命令（仍由原版客户端渲染）。
3. ``playsound ...``：原样保留（原版命令，Paper 26.4 直接支持）。
4. ``schedule function <ns>:<fn> <n>t``：原样保留（文件编号与命名空间不变，链式调度不变）。
5. 以 ``#`` 开头的注释行保留在文件顶部；空行忽略；**其它任何命令都会直接报错**（带文件名与行号），
   不会静默丢弃。

用法示例
--------
    # 适配整个 dist（约 333 万条命令），生成根目录下的 dist-adapted 数据包
    python adapt_datapack.py path/to/DynFirework/dist ../dist-adapted --overwrite

    # 复刻 step1-adapted 的生成方式（end_rod 用 dfp constant）
    python adapt_datapack.py path/to/DynFirework/step1 /tmp/step1-out --end-rod-mode constant

    # 适配为 Minecraft 1.21.11 数据包（pack.mcmeta 格式 94.1；默认 129.0 对应 26.4）
    python adapt_datapack.py path/to/DynFirework/dist ../dist-adapted-1.21.11 --pack-major 94 --pack-minor 1

    # 只检查不写文件
    python adapt_datapack.py ../BetterDynFirework-main/dist out --dry-run

参数说明见 ``--help``。
"""
from __future__ import annotations

import argparse
import json
import random
import re
import sys
import time
from pathlib import Path

# --------------------------------------------------------------------------- regexes

DUST_RE = re.compile(
    r"^particle minecraft:dust_color_transition\{"
    r"from_color:\[([\d.]+),([\d.]+),([\d.]+)\],"
    r"scale:([\d.]+),"
    r"to_color:\[([\d.]+),([\d.]+),([\d.]+)\]\}\s+"
    r"(-?[\d.]+)\s+(-?[\d.]+)\s+(-?[\d.]+)\s+"
    r"([\d.]+)\s+([\d.]+)\s+([\d.]+)\s+"
    r"([\d.]+)\s+(\d+)(?:\s+(?:force|normal))?$"
)

END_ROD_RE = re.compile(
    r"^particle minecraft:end_rod\s+"
    r"(-?[\d.]+)\s+(-?[\d.]+)\s+(-?[\d.]+)\s+"
    r"([\d.]+)\s+([\d.]+)\s+([\d.]+)\s+"
    r"([\d.]+)\s+(\d+)(?:\s+(?:force|normal))?$"
)

SCHEDULE_RE = re.compile(r"^schedule function ([a-z0-9_.-]+):([a-z0-9_./-]+)\s+(\d+)t$")


# --------------------------------------------------------------------------- helpers

def rgb_to_int(r_token: str, g_token: str, b_token: str):
    """0..1 floats -> 0..255 ints; if any component is > 1 the triple is treated as already 0..255."""
    r, g, b = float(r_token), float(g_token), float(b_token)
    if max(r, g, b) <= 1.0:
        return int(round(r * 255.0)), int(round(g * 255.0)), int(round(b * 255.0))
    return int(round(r)), int(round(g)), int(round(b))


def fmt(v: float) -> str:
    """Compact 4-decimal number without trailing zeros (keeps at least one decimal, e.g. 0.0)."""
    s = f"{v:.4f}".rstrip("0")
    if s.endswith("."):
        s += "0"
    if s == "-0.0":
        s = "0.0"
    return s


def natural_index(path: Path):
    """Returns the integer tick index for a numeric .mcfunction file, or None."""
    try:
        return int(path.stem)
    except ValueError:
        return None


# --------------------------------------------------------------------------- core adapter

class Adapter:
    def __init__(self, args):
        self.args = args
        self.namespace = args.namespace
        self.batch_cap = args.max_batch_particles
        self.line_cap = args.max_line_length
        self.dust_life = args.dust_lifetime
        self.end_mode = args.end_rod_mode
        self.end_life = args.end_rod_lifetime
        self.stats = {
            "files": 0,
            "source_lines": 0,
            "dust_particles": 0,
            "end_rod_lines": 0,
            "end_rod_particles": 0,
            "end_rod_expanded_particles": 0,
            "playsound_lines": 0,
            "schedule_lines": 0,
            "comment_lines": 0,
            "batch_commands": 0,
            "batch_particles": 0,
            "constant_commands": 0,
            "vanilla_end_rod_lines": 0,
            "max_batch_particles": 0,
            "max_line_length": 0,
            "output_bytes": 0,
            "parse_seconds": 0.0,
        }
        self.detected_namespace = None

    # ---- parse one source function file into adapted lines
    def adapt_lines(self, raw_lines, tick: int, source_name: str):
        comments = []
        sounds = []
        schedules = []
        particles = []          # strings like "[x,y,z,r1,g1,b1,r2,g2,b2,0,0,0,20,0]"
        constants = []          # "dfp constant ..." lines (constant mode)
        vanilla_end = []        # original end_rod lines (vanilla mode)

        dust_n = end_lines_n = end_particles_n = play_n = sched_n = comment_n = 0
        const_size = self.args.constant_size
        const_mass = self.args.constant_mass
        const_air = self.args.constant_air_resistance
        const_grav = self.args.constant_gravity
        dust_life = self.dust_life
        end_life = self.end_life
        end_mode = self.end_mode

        for line_no, raw in enumerate(raw_lines, start=1):
            line = raw.strip()
            if not line:
                continue
            if line.startswith("#"):
                comments.append(line)
                comment_n += 1
                continue

            if line.startswith("playsound "):
                sounds.append(line)
                play_n += 1
                continue

            if line.startswith("schedule "):
                m = SCHEDULE_RE.match(line)
                if not m:
                    raise ValueError(
                        f"{source_name}:{line_no}: unsupported schedule command: {line[:160]}")
                ns, fn, _delay = m.groups()
                if self.namespace is None:
                    self.namespace = ns
                    self.detected_namespace = ns
                elif ns != self.namespace:
                    raise ValueError(
                        f"{source_name}:{line_no}: schedule namespace '{ns}' != '{self.namespace}'")
                schedules.append(line)
                sched_n += 1
                continue

            if line.startswith("particle minecraft:dust_color_transition"):
                m = DUST_RE.match(line)
                if not m:
                    raise ValueError(
                        f"{source_name}:{line_no}: unsupported dust command: {line[:200]}")
                fr, fg, fb = rgb_to_int(m.group(1), m.group(2), m.group(3))
                tr, tg, tb = rgb_to_int(m.group(5), m.group(6), m.group(7))
                x, y, z = m.group(8), m.group(9), m.group(10)
                particles.append(
                    f"[{x},{y},{z},{fr},{fg},{fb},{tr},{tg},{tb},0,0,0,{dust_life},0]")
                dust_n += 1
                continue

            if line.startswith("particle minecraft:end_rod"):
                m = END_ROD_RE.match(line)
                if not m:
                    raise ValueError(
                        f"{source_name}:{line_no}: unsupported end_rod command: {line[:200]}")
                x_s, y_s, z_s = m.group(1), m.group(2), m.group(3)
                dx, dy, dz = float(m.group(4)), float(m.group(5)), float(m.group(6))
                count = int(m.group(8))
                end_lines_n += 1
                end_particles_n += count

                if end_mode == "vanilla":
                    vanilla_end.append(line)
                    continue

                # Deterministic jitter reproducing vanilla's gaussian(delta) offset.
                if count == 1 and dx == 0.0 and dy == 0.0 and dz == 0.0:
                    if end_mode == "batch":
                        particles.append(
                            f"[{x_s},{y_s},{z_s},255,255,255,255,255,255,0,0,0,{end_life},0]")
                    else:
                        constants.append(
                            f"dfp constant {x_s} {y_s} {z_s} 255 255 255 255 255 255 0 0 0 "
                            f"{end_life} {const_size} {const_mass} {const_air} {const_grav}")
                    self.stats["end_rod_expanded_particles"] += 1
                    continue

                x, y, z = float(x_s), float(y_s), float(z_s)
                rng = random.Random(tick * 100_000 + line_no)
                for _ in range(count):
                    jx = x + rng.gauss(0.0, dx)
                    jy = y + rng.gauss(0.0, dy)
                    jz = z + rng.gauss(0.0, dz)
                    if end_mode == "batch":
                        particles.append(
                            f"[{fmt(jx)},{fmt(jy)},{fmt(jz)},255,255,255,255,255,255,0,0,0,{end_life},0]")
                    else:
                        constants.append(
                            f"dfp constant {fmt(jx)} {fmt(jy)} {fmt(jz)} 255 255 255 255 255 255 0 0 0 "
                            f"{end_life} {const_size} {const_mass} {const_air} {const_grav}")
                    self.stats["end_rod_expanded_particles"] += 1
                continue

            raise ValueError(
                f"{source_name}:{line_no}: unexpected command (not adapted): {line[:200]}")

        out = []
        out.extend(comments)
        out.extend(sounds)

        # Batch(es): split by particle count AND by resulting command line length.
        batch_prefix = "dfpbatch ["
        budget = self.line_cap - len(batch_prefix) - 1 if self.line_cap > 0 else 0
        idx = 0
        total = len(particles)
        while idx < total:
            end = min(total, idx + self.batch_cap)
            if budget > 0:
                # shrink chunk so the JSON line stays within the length cap
                used = 0
                cur = idx
                while cur < end:
                    add = len(particles[cur]) + (1 if cur > idx else 0)
                    if cur > idx and used + add > budget:
                        break
                    used += add
                    cur += 1
                if cur == idx:  # single entry longer than budget: still emit it alone
                    cur = idx + 1
                end = cur
            chunk_line = batch_prefix + ",".join(particles[idx:end]) + "]"
            json.loads(chunk_line[len("dfpbatch "):])  # sanity check
            out.append(chunk_line)
            self.stats["batch_commands"] += 1
            self.stats["batch_particles"] += end - idx
            if end - idx > self.stats["max_batch_particles"]:
                self.stats["max_batch_particles"] = end - idx
            if len(chunk_line) > self.stats["max_line_length"]:
                self.stats["max_line_length"] = len(chunk_line)
            idx = end

        out.extend(constants)
        self.stats["constant_commands"] += len(constants)
        out.extend(vanilla_end)
        self.stats["vanilla_end_rod_lines"] += len(vanilla_end)

        for s in schedules:
            out.append(s)
            if len(s) > self.stats["max_line_length"]:
                self.stats["max_line_length"] = len(s)

        return out, {
            "dust": dust_n,
            "end_lines": end_lines_n,
            "end_particles": end_particles_n,
            "playsound": play_n,
            "schedule": sched_n,
            "comments": comment_n,
        }

    # ---- main entry
    def run(self, src_dir: Path, out_dir: Path, overwrite: bool, dry_run: bool):
        t0 = time.time()
        files = [p for p in src_dir.glob("*.mcfunction") if natural_index(p) is not None]
        if not files:
            raise SystemExit(f"no numeric .mcfunction files found in {src_dir}")
        files.sort(key=natural_index)
        indices = [natural_index(p) for p in files]
        contiguous = indices == list(range(indices[0], indices[0] + len(indices)))
        if not contiguous:
            missing = sorted(set(range(indices[0], indices[-1] + 1)) - set(indices))
            print(f"[warn] file indices are not contiguous; missing {len(missing)} tick(s), "
                  f"e.g. {missing[:8]}", file=sys.stderr)
        idx_set = set(indices)

        fn_dir = out_dir / "data" / (self.namespace or "firework") / "function"
        if not dry_run:
            if out_dir.exists() and any(out_dir.iterdir()) and not overwrite:
                raise SystemExit(f"output directory {out_dir} is not empty; pass --overwrite to replace it")
            # Replace a previous run's managed files only (never other datapacks/files).
            if fn_dir.exists():
                for old in fn_dir.glob("*.mcfunction"):
                    old.unlink()
            fn_dir.mkdir(parents=True, exist_ok=True)

        adapted_refs = []  # (source_name, expected_tick_dict, out_lines)
        parse_errors = 0
        for pos, src in enumerate(files):
            tick = natural_index(src)
            raw = src.read_text(encoding="utf-8", errors="strict").splitlines()
            self.stats["source_lines"] += len(raw)
            lines, counts = self.adapt_lines(raw, tick, src.name)
            self.stats["dust_particles"] += counts["dust"]
            self.stats["end_rod_lines"] += counts["end_lines"]
            self.stats["end_rod_particles"] += counts["end_particles"]
            self.stats["playsound_lines"] += counts["playsound"]
            self.stats["schedule_lines"] += counts["schedule"]
            self.stats["comment_lines"] += counts["comments"]

            # schedule targets must exist in source
            for s in lines:
                if s.startswith("schedule function "):
                    m = SCHEDULE_RE.match(s)
                    target = m.group(2)
                    if target.isdigit() and int(target) not in idx_set:
                        raise ValueError(
                            f"{src.name}: schedule target {m.group(1)}:{target} does not exist in source")

            adapted_refs.append((src, counts, lines))

        self.stats["files"] = len(files)
        if self.namespace is None:
            self.namespace = "firework"
        if not dry_run:
            fn_dir = out_dir / "data" / self.namespace / "function"
            fn_dir.mkdir(parents=True, exist_ok=True)
        out_bytes = 0
        for src, counts, lines in adapted_refs:
            if dry_run:
                out_bytes += sum(len(l.encode("utf-8")) + 1 for l in lines)
                continue
            text = "\n".join(lines) + ("\n" if lines else "")
            dst = fn_dir / src.name
            dst.write_text(text, encoding="utf-8", newline="\n")
            out_bytes += dst.stat().st_size

        self.stats["output_bytes"] = out_bytes
        self.stats["parse_seconds"] = round(time.time() - t0, 2)

        if not dry_run:
            meta = {
                "pack": {
                    "description": self.args.description or f"BetterDynFirework adapted datapack ({src_dir.name})",
                    "min_format": [self.args.pack_major, self.args.pack_minor],
                    "max_format": [self.args.pack_major, self.args.pack_minor],
                }
            }
            (out_dir / "pack.mcmeta").write_text(
                json.dumps(meta, ensure_ascii=False, indent=2) + "\n", encoding="utf-8", newline="\n")

        # ---- conservation checks against the per-file source counts
        exp = {
            "dust_particles": self.stats["dust_particles"],
            "end_rod_expanded_particles": self.stats["end_rod_expanded_particles"],
        }
        if self.end_mode == "batch":
            expected_batch_particles = exp["dust_particles"] + exp["end_rod_expanded_particles"]
            if self.stats["batch_particles"] != expected_batch_particles:
                raise AssertionError(
                    f"batch particle conservation failed: {self.stats['batch_particles']} != {expected_batch_particles}")
        elif self.end_mode == "vanilla":
            if self.stats["batch_particles"] != exp["dust_particles"]:
                raise AssertionError("dust particle conservation failed")
        else:  # constant
            if self.stats["batch_particles"] != exp["dust_particles"]:
                raise AssertionError("dust particle conservation failed")
            if self.stats["constant_commands"] != exp["end_rod_expanded_particles"]:
                raise AssertionError("constant command conservation failed")

        return self.stats


# --------------------------------------------------------------------------- CLI

def build_parser():
    p = argparse.ArgumentParser(
        description="Adapt an original DynFirework vanilla-command datapack (step*/dist) to BetterDynFirework plugin commands.",
        formatter_class=argparse.RawDescriptionHelpFormatter,
        epilog=__doc__,
    )
    p.add_argument("source", type=Path, help="source directory containing <tick>.mcfunction files")
    p.add_argument("output", type=Path, help="output datapack directory (pack.mcmeta + data/<ns>/function)")
    p.add_argument("--namespace", default=None,
                   help="datapack namespace (default: auto-detect from schedule lines, else 'firework')")
    p.add_argument("--overwrite", action="store_true",
                   help="allow writing into a non-empty output directory (replaces managed *.mcfunction files)")
    p.add_argument("--dry-run", action="store_true", help="parse and validate only; write nothing")
    p.add_argument("--quiet", action="store_true", help="only print the final JSON stats")

    g = p.add_argument_group("particle adaptation")
    g.add_argument("--dust-lifetime", type=int, default=20,
                   help="lifetime in ticks for adapted dust particles (default 20 = 1.0 s)")
    g.add_argument("--end-rod-mode", choices=("batch", "constant", "vanilla"), default="batch",
                   help="how to adapt particle minecraft:end_rod (default: batch -> white dfpbatch particles)")
    g.add_argument("--end-rod-lifetime", type=int, default=20,
                   help="lifetime in ticks for adapted end_rod particles in batch/constant modes (default 20)")
    g.add_argument("--constant-size", type=float, default=0.3, help="dfp constant size (constant mode)")
    g.add_argument("--constant-mass", type=float, default=0.02, help="dfp constant mass (constant mode)")
    g.add_argument("--constant-air-resistance", type=float, default=3.0,
                   help="dfp constant airResistance (constant mode)")
    g.add_argument("--constant-gravity", type=float, default=9.8, help="dfp constant gravity (constant mode)")

    g = p.add_argument_group("output limits / pack metadata")
    g.add_argument("--max-batch-particles", type=int, default=1000,
                   help="max particles per dfpbatch command (default 1000; keep <= plugin max-batch-particles 4096)")
    g.add_argument("--max-line-length", type=int, default=30000,
                   help="soft cap for a dfpbatch command line length in characters (default 30000; 0 = no cap)")
    g.add_argument("--pack-major", type=int, default=129, help="pack.mcmeta min/max_format major (default 129 = MC 26.4)")
    g.add_argument("--pack-minor", type=int, default=0, help="pack.mcmeta min/max_format minor (default 0)")
    g.add_argument("--description", default=None, help="pack.mcmeta description")
    return p


def main(argv=None):
    args = build_parser().parse_args(argv)
    src = args.source.resolve()
    out = args.output.resolve()
    if not src.is_dir():
        raise SystemExit(f"source directory not found: {src}")
    if src == out:
        raise SystemExit("source and output must be different directories")
    adapter = Adapter(args)
    try:
        stats = adapter.run(src, out, args.overwrite, args.dry_run)
    except (ValueError, AssertionError) as e:
        print(f"[ERROR] {e}", file=sys.stderr)
        return 1
    print(json.dumps(stats, ensure_ascii=False, indent=2))
    if not args.quiet:
        print(f"done: {stats['files']} files -> {out} (namespace={adapter.namespace}, "
              f"mode={args.end_rod_mode}, dry_run={args.dry_run})")
    return 0


if __name__ == "__main__":
    sys.exit(main())
