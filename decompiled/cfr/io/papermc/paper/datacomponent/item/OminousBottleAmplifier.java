/*
 * Decompiled with CFR 0.152.
 */
package io.papermc.paper.datacomponent.item;

import io.papermc.paper.datacomponent.item.ItemComponentTypesBridge;
import org.checkerframework.common.value.qual.IntRange;
import org.jetbrains.annotations.ApiStatus;
import org.jetbrains.annotations.Contract;
import org.jspecify.annotations.NullMarked;

@NullMarked
@ApiStatus.Experimental
@ApiStatus.NonExtendable
public interface OminousBottleAmplifier {
    @Contract(value="_ -> new", pure=true)
    public static OminousBottleAmplifier amplifier(@IntRange(from=0L, to=4L) int amplifier) {
        return ItemComponentTypesBridge.bridge().ominousBottleAmplifier(amplifier);
    }

    @Contract(pure=true)
    public @IntRange(from=0L, to=4L) int amplifier();
}

