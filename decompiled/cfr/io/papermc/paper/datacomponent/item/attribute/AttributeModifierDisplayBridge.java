/*
 * Decompiled with CFR 0.152.
 */
package io.papermc.paper.datacomponent.item.attribute;

import io.papermc.paper.datacomponent.item.attribute.AttributeModifierDisplay;
import java.util.Optional;
import java.util.ServiceLoader;
import net.kyori.adventure.text.ComponentLike;
import org.jetbrains.annotations.ApiStatus;
import org.jspecify.annotations.NullMarked;

@NullMarked
@ApiStatus.Internal
interface AttributeModifierDisplayBridge {
    public static final Optional<AttributeModifierDisplayBridge> BRIDGE = ServiceLoader.load(AttributeModifierDisplayBridge.class, AttributeModifierDisplayBridge.class.getClassLoader()).findFirst();

    public static AttributeModifierDisplayBridge bridge() {
        return BRIDGE.orElseThrow();
    }

    public AttributeModifierDisplay.Default reset();

    public AttributeModifierDisplay.Hidden hidden();

    public AttributeModifierDisplay.OverrideText override(ComponentLike var1);
}

