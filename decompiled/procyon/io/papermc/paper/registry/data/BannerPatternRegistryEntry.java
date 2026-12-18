// 
// Decompiled by Procyon v0.6.0
// 

package io.papermc.paper.registry.data;

import org.jetbrains.annotations.Contract;
import org.bukkit.block.banner.PatternType;
import io.papermc.paper.registry.RegistryBuilder;
import net.kyori.adventure.key.Key;
import org.jetbrains.annotations.ApiStatus;

@ApiStatus.Experimental
@ApiStatus.NonExtendable
public interface BannerPatternRegistryEntry
{
    Key assetId();
    
    String translationKey();
    
    @ApiStatus.Experimental
    @ApiStatus.NonExtendable
    public interface Builder extends BannerPatternRegistryEntry, RegistryBuilder<PatternType>
    {
        @Contract(value = "_ -> this", mutates = "this")
        Builder assetId(final Key p0);
        
        @Contract(value = "_ -> this", mutates = "this")
        Builder translationKey(final String p0);
    }
}
