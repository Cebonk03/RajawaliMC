/*
 * Decompiled with CFR 0.152.
 */
package io.papermc.paper.datacomponent;

import org.bukkit.Keyed;
import org.jetbrains.annotations.ApiStatus;
import org.jspecify.annotations.NullMarked;

@NullMarked
@ApiStatus.Experimental
@ApiStatus.NonExtendable
public interface DataComponentType
extends Keyed {
    public boolean isPersistent();

    @ApiStatus.NonExtendable
    public static interface NonValued
    extends DataComponentType {
    }

    @ApiStatus.NonExtendable
    public static interface Valued<T>
    extends DataComponentType {
    }
}

