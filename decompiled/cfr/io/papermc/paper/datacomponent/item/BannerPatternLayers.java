/*
 * Decompiled with CFR 0.152.
 */
package io.papermc.paper.datacomponent.item;

import io.papermc.paper.datacomponent.DataComponentBuilder;
import io.papermc.paper.datacomponent.item.ItemComponentTypesBridge;
import java.util.List;
import org.bukkit.block.banner.Pattern;
import org.jetbrains.annotations.ApiStatus;
import org.jetbrains.annotations.Contract;
import org.jetbrains.annotations.Unmodifiable;
import org.jspecify.annotations.NullMarked;

@NullMarked
@ApiStatus.Experimental
@ApiStatus.NonExtendable
public interface BannerPatternLayers {
    @Contract(value="_ -> new", pure=true)
    public static BannerPatternLayers bannerPatternLayers(List<Pattern> patterns) {
        return (BannerPatternLayers)BannerPatternLayers.bannerPatternLayers().addAll(patterns).build();
    }

    @Contract(value="-> new", pure=true)
    public static Builder bannerPatternLayers() {
        return ItemComponentTypesBridge.bridge().bannerPatternLayers();
    }

    @Contract(pure=true)
    public @Unmodifiable List<Pattern> patterns();

    @ApiStatus.Experimental
    @ApiStatus.NonExtendable
    public static interface Builder
    extends DataComponentBuilder<BannerPatternLayers> {
        @Contract(value="_ -> this", mutates="this")
        public Builder add(Pattern var1);

        @Contract(value="_ -> this", mutates="this")
        public Builder addAll(List<Pattern> var1);
    }
}

