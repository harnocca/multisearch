package me.harnocca.multisearch.util;

import java.util.List;

public class Constants {

    public static final String MODID = "multisearch";
    // Skip normally irrelevent entries that are too bulky to save RAM.
    public static final List<String> SKIP_PREFIXES = List.of(
            "telemetry.",
            "title.",
            "tutorial.",
            "commands.",
            "arguments.",
            "advancements.",
            "gui.",
            "options.",
            "death.",
            "chat.",
            "stat.",
            "subtitle.");
    public static final String FALLBACK_LOCALE = "en_us";
    public static final String EMPTY = "";
}
