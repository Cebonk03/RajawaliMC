// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.generator;

import org.bukkit.World;
import java.util.UUID;
import org.jetbrains.annotations.NotNull;
import io.papermc.paper.world.flag.FeatureFlagSetHolder;

public interface WorldInfo extends FeatureFlagSetHolder
{
    @NotNull
    String getName();
    
    @NotNull
    UUID getUID();
    
    @NotNull
    World.Environment getEnvironment();
    
    long getSeed();
    
    int getMinHeight();
    
    int getMaxHeight();
    
    @NotNull
    BiomeProvider vanillaBiomeProvider();
}
