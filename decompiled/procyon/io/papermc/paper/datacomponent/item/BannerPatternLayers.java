// 
// Decompiled by Procyon v0.6.0
// 

package io.papermc.paper.datacomponent.item;

import io.papermc.paper.datacomponent.DataComponentBuilder;
import org.jetbrains.annotations.Contract;
import org.bukkit.block.banner.Pattern;
import java.util.List;
import org.jetbrains.annotations.ApiStatus;
import org.jspecify.annotations.NullMarked;

@NullMarked
@ApiStatus.Experimental
@ApiStatus.NonExtendable
public interface BannerPatternLayers
{
    @Contract(value = "_ -> new", pure = true)
    default BannerPatternLayers bannerPatternLayers(final List<Pattern> patterns) {
        return bannerPatternLayers().addAll(patterns).build();
    }
    
    @Contract(value = "-> new", pure = true)
    default Builder bannerPatternLayers() {
        return ItemComponentTypesBridge.bridge().bannerPatternLayers();
    }
    
    @Contract(pure = true)
    List<Pattern> patterns();
    
    @ApiStatus.Experimental
    @ApiStatus.NonExtendable
    public interface Builder extends DataComponentBuilder<BannerPatternLayers>
    {
        @Contract(value = "_ -> this", mutates = "this")
        Builder add(final Pattern p0);
        
        @Contract(value = "_ -> this", mutates = "this")
        Builder addAll(final List<Pattern> p0);
    }
}
