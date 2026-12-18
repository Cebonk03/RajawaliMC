// 
// Decompiled by Procyon v0.6.0
// 

package io.papermc.paper.datapack;

import org.bukkit.FeatureFlag;
import java.util.Set;
import net.kyori.adventure.text.Component;
import org.jetbrains.annotations.Contract;
import org.jetbrains.annotations.ApiStatus;
import org.jspecify.annotations.NullMarked;

@NullMarked
@ApiStatus.NonExtendable
public interface DiscoveredDatapack
{
    @Contract(pure = true)
    String getName();
    
    Component getTitle();
    
    Component getDescription();
    
    boolean isRequired();
    
    Datapack.Compatibility getCompatibility();
    
    Set<FeatureFlag> getRequiredFeatures();
    
    DatapackSource getSource();
}
