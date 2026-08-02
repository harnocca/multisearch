package me.harnocca.multisearch.util;

import java.io.BufferedReader;
import java.io.IOException;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.Optional;

import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;

import me.harnocca.multisearch.Config;
import me.harnocca.multisearch.MultiSearch;
import net.minecraft.client.Minecraft;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.Resource;
import net.minecraft.server.packs.resources.ResourceManager;
import net.neoforged.fml.ModList;
import net.neoforged.neoforgespi.language.IModInfo;

public final class LocaleLoader {

    private final Map<String, Map<String, String>> localeMap;
    private Map<String, String> fallback;
    private final List<String> mods;
    private static final Gson GSON = new Gson();

    public LocaleLoader() {
        localeMap = new HashMap<>();
        fallback = new HashMap<>();
        mods = ModList.get()
                .getMods()
                .stream()
                .map(IModInfo::getModId)
                .filter(c -> !c.equals(Constants.MODID)) // We don't load ourselves since we don't have item entries
                .toList();
    }

    /**
     * Loads all locales, including the currently active one though it not be
     * written in the config file.
     */
    public boolean loadAllLocales(ResourceManager rm, boolean clear) {
        boolean loadedAtAll = false;
        if (clear) {
            localeMap.clear();
            fallback.clear();
            loadedAtAll = true;
        }
        List<? extends String> list = Config.LANGS.get();
        for (String locale : list) {
            locale = locale.toLowerCase();
            boolean loadedOne = loadLocale(rm, locale, false);
            if (!loadedAtAll && loadedOne)
                loadedAtAll = true;
            if (loadedOne)
                MultiSearch.LOGGER.info("Loaded locale: {}", locale);
        }
        if (loadCurrent(rm)) {
            loadedAtAll = true;
            MultiSearch.LOGGER.info("Loaded current locale.");
        }

        if (loadFallback(rm)) {
            loadedAtAll = true;
            MultiSearch.LOGGER.info("Loaded fallback.");
        }

        // I was wondering how there could be so many entries..
        // MultiSearch.LOGGER.debug("Peek at the map: {}", localeMap.toString());
        return loadedAtAll;
    }

    /*
     * Returns the translation for a given key in a given locale, or the fallback
     * if the key is not found.
     */
    public String translationFor(String key, String locale) {
        Map<String, String> translation = localeMap.getOrDefault(
                locale,
                Map.of());
        if (!translation.containsKey(key)) {
            MultiSearch.LOGGER.debug("Missing: {}, falling back!", key);
            return fallback.getOrDefault(key, Constants.EMPTY);
        }
        return translation.getOrDefault(key, Constants.EMPTY);
    }

    /**
     * Clears unused locale from cache, otherwise it's going to keep appearing in
     * the search results.
     * Returns true if anything was cleared, otherwise false.
     */
    public boolean clearUnused() {
        String current = Minecraft.getInstance()
                .getLanguageManager()
                .getSelected();
        List<String> langs = Config.LANGS.get()
                .stream()
                .map(String::toLowerCase)
                .toList();

        boolean cleared = localeMap
                .entrySet()
                .removeIf(
                        entry -> !langs.contains(entry.getKey()) &&
                                !current.equals(entry.getKey()));
        return cleared;
    }

    /*
     * Returns all loaded locales (not including the fallback)
     */
    public Iterable<String> locales() {
        return localeMap.keySet();
    }

    /**
     * Load all the keys and translations of a locale from a specified namespace to
     * a {@link HashMap}, and put them into another {@link HashMap}
     * Returns whether this operation has resulted in any modifications.
     */
    private boolean loadLocaleByNamespaceToMap(
            ResourceManager rm,
            String namespace,
            String locale,
            Map<String, String> translation) {
        ResourceLocation file = ResourceLocation.fromNamespaceAndPath(
                namespace,
                "lang/" + locale + ".json");

        Optional<Resource> resource = rm.getResource(file);
        if (resource.isEmpty()) {
            // Most mods don't ship every language, so this is expected rather than an error.
            MultiSearch.LOGGER.debug(
                    "Mod {} has no locale {}.",
                    namespace,
                    locale);
            return false;
        }

        try (BufferedReader reader = resource.get().openAsReader()) {
            Map<String, String> lang = GSON.fromJson(
                    reader,
                    new TypeToken<Map<String, String>>() {
                    }.getType());

            for (Entry<String, String> entry : lang.entrySet()) {
                String key = entry.getKey();
                if (!shouldSkip(key)) translation.put(key, entry.getValue());
            }
            MultiSearch.LOGGER.debug("Loaded {}:{}.", namespace, locale);
            MultiSearch.LOGGER.debug(
                    "Size of {} is now {}.",
                    locale,
                    translation.size());
            return true;
        } catch (IOException ex) {
            MultiSearch.LOGGER.error(
                    "Failed to load locale {}:{}.",
                    namespace,
                    locale,
                    ex);
            return false;
        }
    }

    /*
     * Loads the fallback locale: en_us
     * Returns whether this operation has resulted in any modifications.
     */
    private boolean loadFallback(ResourceManager rm) {
        if (!fallback.isEmpty())
            return false;
        if (localeMap.containsKey(Constants.FALLBACK_LOCALE)) {
            fallback = localeMap.get(Constants.FALLBACK_LOCALE);
            return true;
        }
        boolean loadedAtAll = false;
        for (String mod : mods) {
            if (loadLocaleByNamespaceToMap(
                    rm,
                    mod,
                    Constants.FALLBACK_LOCALE,
                    fallback) &&
                    !loadedAtAll)
                loadedAtAll = true;
        }
        return loadedAtAll;
    }

    /*
     * Loads all the specific locale from all namespaces.
     * Returns whether this operation has resulted in any modifications.
     */
    private boolean loadLocale(
            ResourceManager rm,
            String locale,
            boolean force) {
        if (!force && localeMap.containsKey(locale))
            return false;

        boolean loadedAtAll = false;
        Map<String, String> translation = localeMap.computeIfAbsent(locale, k -> new HashMap<>());
        for (String mod : mods) {
            if (loadLocaleByNamespaceToMap(rm, mod, locale, translation) &&
                    !loadedAtAll)
                loadedAtAll = true;
        }
        return loadedAtAll;
    }

    private boolean loadCurrent(ResourceManager rm) {
        String current = Minecraft.getInstance()
                .getLanguageManager()
                .getSelected();
        // This should always lazy load
        return loadLocale(rm, current, false);
    }

    private boolean shouldSkip(String key) {
        if (Config.LOAD_ALL_ENTRIES.get()) return false;
        for (String prefix : Constants.SKIP_PREFIXES) {
            if (key.startsWith(prefix)) return true;
        }
        return false;
    }
}
