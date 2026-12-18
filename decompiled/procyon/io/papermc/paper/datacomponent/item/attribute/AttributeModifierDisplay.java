// 
// Decompiled by Procyon v0.6.0
// 

package io.papermc.paper.datacomponent.item.attribute;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.ComponentLike;
import org.jetbrains.annotations.Contract;
import org.jetbrains.annotations.ApiStatus;
import org.jspecify.annotations.NullMarked;

@NullMarked
@ApiStatus.Experimental
@ApiStatus.NonExtendable
public interface AttributeModifierDisplay
{
    @Contract(value = "-> new", pure = true)
    default Default reset() {
        return AttributeModifierDisplayBridge.bridge().reset();
    }
    
    @Contract(value = "-> new", pure = true)
    default Hidden hidden() {
        return AttributeModifierDisplayBridge.bridge().hidden();
    }
    
    @Contract(value = "_ -> new", pure = true)
    default OverrideText override(final ComponentLike text) {
        return AttributeModifierDisplayBridge.bridge().override(text);
    }
    
    @ApiStatus.Experimental
    @ApiStatus.NonExtendable
    public interface Default extends AttributeModifierDisplay
    {
    }
    
    @ApiStatus.Experimental
    @ApiStatus.NonExtendable
    public interface Hidden extends AttributeModifierDisplay
    {
    }
    
    @ApiStatus.Experimental
    @ApiStatus.NonExtendable
    public interface OverrideText extends AttributeModifierDisplay
    {
        Component text();
    }
}
