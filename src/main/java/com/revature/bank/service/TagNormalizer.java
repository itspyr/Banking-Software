package com.revature.bank.service;

import com.revature.bank.exception.ValidationException;

import java.util.*;

public final class TagNormalizer {
    public static final List<String> SUGGESTED_TAGS = List.of(
            "general", "suspicious-activity", "customer-request", "wire-transfer",
            "identity-verified", "fraud-review", "account-frozen", "account-unfrozen",
            "large-deposit", "large-withdrawal", "customer-contact", "address-change",
            "complaint", "follow-up-required", "resolved");

    private TagNormalizer() {
        // only static helpers, so block "new TagNormalizer()"
    }

    public static String normalizeTag(String raw) {
        if (raw == null) {
            return "";
        }
        String tag = raw.trim().toLowerCase()
                .replaceAll("[\\s_]+", "-") // spaces or underscores -> one hyphen
                .replaceAll("[^a-z0-9-]", "") // remove anything that isn't a letter, digit, or hyphen
                .replaceAll("-{2,}", "-") // "--" or "---" -> "-"
                .replaceAll("^-|-$", ""); // no hyphen at the start or end
        if (!tag.isEmpty() && !Character.isLetter(tag.charAt(0))) {
            throw new ValidationException("Tags must start with a letter: " + raw.trim());
        }
        return tag;
    }
    public static List<String> normalize(List<String> rawTags) {
        Set<String> result = new LinkedHashSet<>();
        if (rawTags != null) {
            for (String raw : rawTags) {
                String tag = normalizeTag(raw);
                if (!tag.isEmpty()) {
                    result.add(tag);
                }
            }
        }
        if (result.isEmpty()) {
            throw new ValidationException("A note needs at least one tag.");
        }
        return new ArrayList<>(result);
    }
    public static List<String> parse(String commaSeparated) {
        if (commaSeparated == null) {
            return normalize(null);
        }
        return normalize(List.of(commaSeparated.split(",")));
    }

}