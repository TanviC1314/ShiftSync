package com.shiftsync.business;

import java.util.Locale;
import java.util.UUID;

public final class SlugGenerator {

    private SlugGenerator() {
    }

    public static String fromName(String name) {
        String base = name.toLowerCase(Locale.ROOT)
                .replaceAll("[^a-z0-9]+", "-")
                .replaceAll("^-+|-+$", "");
        if (base.isBlank()) {
            base = "business";
        }
        String suffix = UUID.randomUUID().toString().substring(0, 6);
        return base + "-" + suffix;
    }
}
