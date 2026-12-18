/*
 * Decompiled with CFR 0.152.
 */
package io.papermc.paper.datacomponent.item;

import io.papermc.paper.datacomponent.DataComponentBuilder;
import io.papermc.paper.datacomponent.item.ItemComponentTypesBridge;
import org.bukkit.Location;
import org.jetbrains.annotations.ApiStatus;
import org.jetbrains.annotations.Contract;
import org.jspecify.annotations.NullMarked;
import org.jspecify.annotations.Nullable;

@NullMarked
@ApiStatus.Experimental
@ApiStatus.NonExtendable
public interface LodestoneTracker {
    @Contract(value="_, _ -> new", pure=true)
    public static LodestoneTracker lodestoneTracker(@Nullable Location location, boolean tracked) {
        return (LodestoneTracker)LodestoneTracker.lodestoneTracker().location(location).tracked(tracked).build();
    }

    @Contract(value="-> new", pure=true)
    public static Builder lodestoneTracker() {
        return ItemComponentTypesBridge.bridge().lodestoneTracker();
    }

    @Contract(value="-> new", pure=true)
    public @Nullable Location location();

    @Contract(pure=true)
    public boolean tracked();

    @ApiStatus.Experimental
    @ApiStatus.NonExtendable
    public static interface Builder
    extends DataComponentBuilder<LodestoneTracker> {
        @Contract(value="_ -> this", mutates="this")
        public Builder location(@Nullable Location var1);

        @Contract(value="_ -> this", mutates="this")
        public Builder tracked(boolean var1);
    }
}

