/*
 * Decompiled with CFR 0.152.
 */
package io.papermc.paper.datacomponent.item;

import io.papermc.paper.datacomponent.item.ItemComponentTypesBridge;
import org.jetbrains.annotations.ApiStatus;
import org.jetbrains.annotations.Contract;
import org.jspecify.annotations.NullMarked;

@NullMarked
@ApiStatus.NonExtendable
@ApiStatus.Experimental
public interface MapId {
    @Contract(value="_ -> new", pure=true)
    public static MapId mapId(int id) {
        return ItemComponentTypesBridge.bridge().mapId(id);
    }

    @Contract(pure=true)
    public int id();
}

