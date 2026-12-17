package com.betterdynfirework.paper.protocol;

import java.io.ByteArrayOutputStream;
import java.io.DataOutputStream;
import java.io.IOException;
import java.io.UncheckedIOException;

/** Serialises {@link DfPayload} records into the raw plugin-message byte array. */
public final class PayloadWriter {

    private PayloadWriter() {
    }

    /** Encodes a payload body once; the returned array can be reused for every recipient. */
    public static byte[] toBytes(DfPayload payload) {
        try (ByteArrayOutputStream buffer = new ByteArrayOutputStream(256);
             DataOutputStream out = new DataOutputStream(buffer)) {
            payload.write(out);
            out.flush();
            return buffer.toByteArray();
        } catch (IOException e) {
            // ByteArrayOutputStream never throws IOException in practice
            throw new UncheckedIOException(e);
        }
    }
}
