package com.repairroot.repair.service;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.HexFormat;
import java.util.List;
import java.util.UUID;

public final class HashChain {
    public static final String GENESIS = "GENESIS";
    private HashChain() {}

    public static String hash(UUID productId, String technician, String diagnosis,
                              String work, List<String> parts, String previousHash, String timestamp) {
        // Length-prefixed canonical fields avoid delimiter ambiguity.
        String canonical = field(productId.toString()) + field(technician) + field(diagnosis)
                + field(work) + field(String.join("\u001f", parts))
                + field(previousHash) + field(timestamp);
        try {
            byte[] digest = MessageDigest.getInstance("SHA-256")
                    .digest(canonical.getBytes(StandardCharsets.UTF_8));
            return HexFormat.of().formatHex(digest);
        } catch (NoSuchAlgorithmException impossible) {
            throw new IllegalStateException("SHA-256 is unavailable", impossible);
        }
    }

    private static String field(String value) {
        return value.length() + ":" + value;
    }
}
