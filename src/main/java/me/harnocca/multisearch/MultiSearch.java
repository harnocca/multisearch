package me.harnocca.multisearch;

import org.slf4j.Logger;

import com.mojang.logging.LogUtils;

import me.harnocca.multisearch.util.Constants;
import me.harnocca.multisearch.util.LocaleLoader;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.server.packs.resources.ResourceManagerReloadListener;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.config.ModConfig.Type;
import net.neoforged.fml.event.config.ModConfigEvent;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;
import net.neoforged.neoforge.client.event.RegisterClientReloadListenersEvent;
import net.neoforged.neoforge.client.gui.ConfigurationScreen;
import net.neoforged.neoforge.client.gui.IConfigScreenFactory;

@Mod(value = Constants.MODID, dist = Dist.CLIENT)
@EventBusSubscriber(modid = Constants.MODID, value = Dist.CLIENT)
public class MultiSearch {

    public static final Logger LOGGER = LogUtils.getLogger();
    private static final LocaleLoader localeLoader = new LocaleLoader();
    // This ensures we access stuff after they're properly loaded
    private static boolean initialized = false;
    private static Config.Snapshot snapshot;

    public MultiSearch(ModContainer container) {
        container.registerConfig(Type.CLIENT, Config.SPEC);
        container.registerExtensionPoint(
                IConfigScreenFactory.class,
                ConfigurationScreen::new);
    }

    public static boolean isInitialized() {
        return initialized;
    }

    public static LocaleLoader getLocaleLoader() {
        return localeLoader;
    }

    public static Config.Snapshot getConfig() {
        if (snapshot == null) // This should never happen but nevertheless
            snapshot = new Config.Snapshot();
        return snapshot;
    }

    @SubscribeEvent
    public static void onClientSetup(FMLClientSetupEvent event) {
        LOGGER.info("Setting up MultiSearch...");
    }

    @SubscribeEvent
    public static void onConfigReload(ModConfigEvent.Reloading event) {
        if (!initialized) {
            return;
        }

        Config.Snapshot old = snapshot;
        snapshot = new Config.Snapshot();

        boolean cleared = localeLoader.clearUnused();

        if (cleared) {
            MultiSearch.LOGGER.info("Cleared locale.");
        }

        boolean shouldClear = old.loadAllEntries() != snapshot.loadAllEntries();
        Minecraft mc = Minecraft.getInstance();
        boolean reloaded = localeLoader.loadAllLocales(mc.getResourceManager(), shouldClear) || cleared;

        if (reloaded)
            LOGGER.info("Reloaded Locales");
        ClientPacketListener packet = mc.getConnection();

        if (packet != null && reloaded) {
            packet.updateSearchTrees(); // This ensures the updated search results are applied
            LOGGER.info("Updated search trees");
        }
    }

    @SubscribeEvent
    public static void onRegisterClientReloadListeners(RegisterClientReloadListenersEvent event) {
        event.registerReloadListener((ResourceManagerReloadListener) rm -> {
            // This is triggered when the resource is first loaded. That's when we load all
            // our locales for the first time.
            snapshot = new Config.Snapshot();
            initialized = true;
            // Because a resourcepack could add in additional / different translations, we
            // need to clear the map first.
            localeLoader.loadAllLocales(rm, true);

            Minecraft mc = Minecraft.getInstance();
            ClientPacketListener packet = mc.getConnection();
            if (packet != null) {
                mc.execute(packet::updateSearchTrees); // defer until after reload
            }
        });
    }
}
