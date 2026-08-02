package me.harnocca.multisearch.mixin;

import java.util.stream.Stream;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import me.harnocca.multisearch.MultiSearch;
import me.harnocca.multisearch.util.TooltipParser;
import net.minecraft.ChatFormatting;
import net.minecraft.client.multiplayer.SessionSearchTrees;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;

@Mixin(SessionSearchTrees.class)
public class MixinSessionSearchTrees {

    /**
     * This method was previously used to grab the display names of items from their
     * ItemToolTips, and then to pipe them out to the search.
     * Not sure why they're doing it this way..?
     * Now we just grab the names from the HashMap.
     * It could be potentially be faster than vanilla.
     */

    @Inject(method = "getTooltipLines", at = @At("HEAD"), cancellable = true)
    private static void multisearch$replaceTooltipLines(Stream<ItemStack> items, Item.TooltipContext context,
            TooltipFlag tooltipFlag, CallbackInfoReturnable<Stream<String>> cir) {
        // The arguments try to recreate what vanilla Minecraft does
        cir.setReturnValue(
                items.<Component>flatMap(i -> i.getTooltipLines(context, null, tooltipFlag).stream())
                        .flatMap(t -> TooltipParser.allTranslationsFor(t, MultiSearch.getLocaleLoader()).stream())
                        .map(ChatFormatting::stripFormatting)
                        .filter(s -> !s.isEmpty()));
    }

}
