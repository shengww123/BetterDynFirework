package com.betterdynfirework.paper.protocol;

import java.io.DataOutputStream;
import java.io.IOException;

/**
 * A payload sent to a BetterDynFirework companion client on {@link #channel()}.
 * <p>
 * Encoding MUST stay byte-for-byte compatible with the matching Fabric payload codec:
 * big-endian {@code writeDouble} / {@code writeInt} / {@code writeBoolean} only,
 * no length prefix and no channel name in the body.
 */
public interface DfPayload {

    /** Full plugin-message channel, e.g. {@code better_dynfirework:single_layer}. */
    String channel();

    /** Writes the payload body to {@code out} (big-endian by contract of DataOutputStream). */
    void write(DataOutputStream out) throws IOException;

    /**
     * Squared distance from the point {@code (px, py, pz)} to the closest point of this effect,
     * used for distance-based recipient filtering. Returns a negative value if this payload has
     * no meaningful world position.
     */
    default double distanceSquaredTo(double px, double py, double pz) {
        return -1.0;
    }
}
