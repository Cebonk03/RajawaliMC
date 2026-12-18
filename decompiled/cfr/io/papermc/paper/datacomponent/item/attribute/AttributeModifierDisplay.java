/*
 * Decompiled with CFR 0.152.
 */
package io.papermc.paper.datacomponent.item.attribute;

import io.papermc.paper.datacomponent.item.attribute.AttributeModifierDisplayBridge;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.ComponentLike;
import org.jetbrains.annotations.ApiStatus;
import org.jetbrains.annotations.Contract;
import org.jspecify.annotations.NullMarked;

@NullMarked
@ApiStatus.Experimental
@ApiStatus.NonExtendable
public interface AttributeModifierDisplay {
    @Contract(value="-> new", pure=true)
    public static Default reset() {
        return AttributeModifierDisplayBridge.bridge().reset();
    }

    @Contract(value="-> new", pure=true)
    public static Hidden hidden() {
        return AttributeModifierDisplayBridge.bridge().hidden();
    }

    @Contract(value="_ -> new", pure=true)
    public static OverrideText override(ComponentLike text) {
        return AttributeModifierDisplayBridge.bridge().override(text);
    }

    @ApiStatus.Experimental
    @ApiStatus.NonExtendable
    public static interface Default
    extends AttributeModifierDisplay {
    }

    @ApiStatus.Experimental
    @ApiStatus.NonExtendable
    public static interface Hidden
    extends AttributeModifierDisplay {
    }

    @ApiStatus.Experimental
    @ApiStatus.NonExtendable
    public static interface OverrideText
    extends AttributeModifierDisplay {
        public Component text();
    }
}

