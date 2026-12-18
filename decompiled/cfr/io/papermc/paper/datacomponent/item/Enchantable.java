/*
 * Decompiled with CFR 0.152.
 */
package io.papermc.paper.datacomponent.item;

import io.papermc.paper.datacomponent.item.ItemComponentTypesBridge;
import org.checkerframework.checker.index.qual.Positive;
import org.jetbrains.annotations.ApiStatus;
import org.jetbrains.annotations.Contract;
import org.jspecify.annotations.NullMarked;

@NullMarked
@ApiStatus.Experimental
@ApiStatus.NonExtendable
public interface Enchantable {
    @Contract(value="_ -> new", pure=true)
    public static Enchantable enchantable(@Positive int level) {
        return ItemComponentTypesBridge.bridge().enchantable(level);
    }

    @Contract(pure=true)
    public @Positive int value();
}

