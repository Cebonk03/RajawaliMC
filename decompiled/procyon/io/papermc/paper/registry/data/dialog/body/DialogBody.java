// 
// Decompiled by Procyon v0.6.0
// 

package io.papermc.paper.registry.data.dialog.body;

import net.kyori.adventure.text.Component;
import io.papermc.paper.registry.data.dialog.DialogInstancesProvider;
import org.jetbrains.annotations.Contract;
import org.bukkit.inventory.ItemStack;

public sealed interface DialogBody permits ItemDialogBody, PlainMessageDialogBody
{
    @Contract(pure = true, value = "_, _, _, _, _, _ -> new")
    default ItemDialogBody item(final ItemStack item, final PlainMessageDialogBody description, final boolean showDecorations, final boolean showTooltip, final int width, final int height) {
        return item(item).description(description).showDecorations(showDecorations).showTooltip(showTooltip).width(width).height(height).build();
    }
    
    @Contract(pure = true, value = "_ -> new")
    default ItemDialogBody.Builder item(final ItemStack item) {
        return DialogInstancesProvider.instance().itemDialogBodyBuilder(item);
    }
    
    @Contract(pure = true, value = "_ -> new")
    default PlainMessageDialogBody plainMessage(final Component contents) {
        return DialogInstancesProvider.instance().plainMessageDialogBody(contents);
    }
    
    @Contract(pure = true, value = "_, _ -> new")
    default PlainMessageDialogBody plainMessage(final Component contents, final int width) {
        return DialogInstancesProvider.instance().plainMessageDialogBody(contents, width);
    }
}
