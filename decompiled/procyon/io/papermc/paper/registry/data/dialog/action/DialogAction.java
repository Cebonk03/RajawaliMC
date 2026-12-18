// 
// Decompiled by Procyon v0.6.0
// 

package io.papermc.paper.registry.data.dialog.action;

import org.jetbrains.annotations.ApiStatus;
import net.kyori.adventure.text.event.ClickCallback;
import net.kyori.adventure.nbt.api.BinaryTagHolder;
import net.kyori.adventure.key.Key;
import net.kyori.adventure.text.event.ClickEvent;
import org.jetbrains.annotations.Contract;
import io.papermc.paper.registry.data.dialog.DialogInstancesProvider;

public sealed interface DialogAction permits CommandTemplateAction, CustomClickAction, StaticAction
{
    @Contract(pure = true, value = "_ -> new")
    default CommandTemplateAction commandTemplate(final String template) {
        return DialogInstancesProvider.instance().commandTemplate(template);
    }
    
    @Contract(pure = true, value = "_ -> new")
    default StaticAction staticAction(ClickEvent value) {
        return DialogInstancesProvider.instance().staticAction(value);
    }
    
    @Contract(pure = true, value = "_, _ -> new")
    default CustomClickAction customClick(final Key id, final BinaryTagHolder additions) {
        return DialogInstancesProvider.instance().customClick(id, additions);
    }
    
    @Contract(pure = true, value = "_, _ -> new")
    default CustomClickAction customClick(final DialogActionCallback callback, final ClickCallback.Options options) {
        return DialogInstancesProvider.instance().register(callback, options);
    }
    
    @ApiStatus.NonExtendable
    public non-sealed interface CommandTemplateAction extends DialogAction
    {
        @Contract(pure = true)
        String template();
    }
    
    @ApiStatus.NonExtendable
    public non-sealed interface StaticAction extends DialogAction
    {
        @Contract(pure = true)
        ClickEvent value();
    }
    
    @ApiStatus.NonExtendable
    public non-sealed interface CustomClickAction extends DialogAction
    {
        @Contract(pure = true)
        Key id();
        
        @Contract(pure = true)
        BinaryTagHolder additions();
    }
}
