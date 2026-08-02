package me.harnocca.multisearch;

import java.util.*;

import me.harnocca.multisearch.util.Constants;
import net.minecraft.client.Minecraft;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.ResourceManager;
import net.neoforged.neoforge.common.ModConfigSpec;

public class Config {
    private static final ModConfigSpec.Builder BUILDER = new ModConfigSpec.Builder();

    // a list of strings that are treated as resource locations for languages
    public static final ModConfigSpec.ConfigValue<List<? extends String>> LANGS = BUILDER
            .comment("A list of languages to be able to search in.")
            .defineListAllowEmpty("langs", List.of("en_us"), () -> Constants.EMPTY, Config::validateLang);

    // Whether or not to load all entries
    public static final ModConfigSpec.ConfigValue<Boolean> LOAD_ALL_ENTRIES = BUILDER
            .comment("Whether or not to load all entries, off is suggested for better performance.")
            .define("load_all_entries", false);

    public static final ModConfigSpec.ConfigValue<Boolean> FORCE_LIST = BUILDER
            .comment("When true, only the languages listed above are loaded into the search cache. " +
                    "When false, the currently selected game language is always included automatically.")
            .define("force_list", false);

    static final ModConfigSpec SPEC = BUILDER.build();

    // Validate a string to see if it is a valid language code in Minecraft
    // If ResourceManager is not loaded, we just check if the string is a valid
    // resource location
    public static boolean validateLang(Object obj) {
        if (!(obj instanceof String str))
            return false;
        if (!MultiSearch.isInitialized()) {
            return str.matches("[a-zA-Z_]+");
        }
        Minecraft mc = Minecraft.getInstance();

        ResourceManager manager = mc.getResourceManager();
        String path = "lang/" + str.toLowerCase() + ".json";
        if (!ResourceLocation.isValidPath(path))
            return false;

        ResourceLocation lang = ResourceLocation.withDefaultNamespace(path);
        return !manager.getResource(lang).isEmpty();
    }

    public record Snapshot(List<? extends String> langs, boolean loadAllEntries, boolean forceList) {
        public Snapshot() {
            this(LANGS.get(), LOAD_ALL_ENTRIES.get(), FORCE_LIST.get());
        }
    }

}
