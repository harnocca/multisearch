package me.harnocca.multisearch.util;

import java.util.ArrayList;
import java.util.IllegalFormatException;
import java.util.List;

import me.harnocca.multisearch.Config;
import me.harnocca.multisearch.MultiSearch;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.ComponentContents;
import net.minecraft.network.chat.contents.PlainTextContents;
import net.minecraft.network.chat.contents.TranslatableContents;

public class TooltipParser {

    /*
     * This method recursively parses a Component and its siblings, extracting the
     * text content and adding it to the Set<String> out.
     */
    public static List<String> extractTexts(Component component, String locale, LocaleLoader ll) {
        List<String> out = new ArrayList<>();
        ComponentContents contents = component.getContents();

        if (contents instanceof PlainTextContents.LiteralContents literal) {
            String text = literal.text().trim();
            if (!text.isEmpty())
                out.add(text);
        } else if (contents instanceof TranslatableContents translatable) {
            String translated = translateWithArgs(translatable, locale, ll).trim();
            if (!translated.isEmpty())
                out.add(translated);
        }

        for (Component sibling : component.getSiblings()) {
            out.addAll(extractTexts(sibling, locale, ll));
        }
        return out;
    }

    /**
     * Combine all translated entries into a list of strings
     */
    public static List<String> allTranslationsFor(Component key, LocaleLoader ll) {
        List<String> all = new ArrayList<String>();
        if (!MultiSearch.getConfig().forceList())
            all.add(key.getString()); // Load the current locale
        for (String locale : ll.locales()) {
            if (locale.equals(Minecraft.getInstance().getLanguageManager().getSelected()) && !MultiSearch.getConfig().forceList())
                continue;
            all.addAll(extractTexts(key, locale, ll));
        }
        return all;
    }

    private static String translateWithArgs(TranslatableContents translatable, String locale, LocaleLoader ll) {
        String format = ll.translationFor(translatable.getKey(), locale);
        if (format.isEmpty())
            return Constants.EMPTY;

        Object[] args = translatable.getArgs();
        Object[] resolved = new Object[args.length];

        for (int i = 0; i < args.length; i++) {
            Object arg = args[i];

            if (arg instanceof Component argComponent) {
                List<String> argStrings = new ArrayList<>();
                argStrings.addAll(extractTexts(argComponent, locale, ll));

                resolved[i] = String.join(" ", argStrings);
            } else {
                resolved[i] = arg;
            }
        }

        try {
            return String.format(format, resolved);
        } catch (IllegalFormatException e) {
            MultiSearch.LOGGER.debug("Failed to format: {}", format, e);
            return format;
        }
    }
}
