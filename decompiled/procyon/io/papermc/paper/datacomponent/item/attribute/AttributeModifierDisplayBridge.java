// 
// Decompiled by Procyon v0.6.0
// 

package io.papermc.paper.datacomponent.item.attribute;

import java.util.ServiceLoader;
import net.kyori.adventure.text.ComponentLike;
import java.util.Optional;
import org.jetbrains.annotations.ApiStatus;
import org.jspecify.annotations.NullMarked;

@NullMarked
@ApiStatus.Internal
interface AttributeModifierDisplayBridge
{
    public static final Optional<AttributeModifierDisplayBridge> BRIDGE = ServiceLoader.load(AttributeModifierDisplayBridge.class, AttributeModifierDisplayBridge.class.getClassLoader()).findFirst();
    
    default AttributeModifierDisplayBridge bridge() {
        return AttributeModifierDisplayBridge.BRIDGE.orElseThrow();
    }
    
    AttributeModifierDisplay.Default reset();
    
    AttributeModifierDisplay.Hidden hidden();
    
    AttributeModifierDisplay.OverrideText override(final ComponentLike p0);
}
