// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.inventory.meta.components;

import org.bukkit.Tag;
import java.util.Collection;
import org.jetbrains.annotations.Nullable;
import org.bukkit.Material;
import org.jetbrains.annotations.NotNull;
import java.util.List;
import org.jetbrains.annotations.ApiStatus;
import org.bukkit.configuration.serialization.ConfigurationSerializable;

@ApiStatus.Experimental
public interface ToolComponent extends ConfigurationSerializable
{
    float getDefaultMiningSpeed();
    
    void setDefaultMiningSpeed(final float p0);
    
    int getDamagePerBlock();
    
    void setDamagePerBlock(final int p0);
    
    @NotNull
    List<ToolRule> getRules();
    
    void setRules(@NotNull final List<ToolRule> p0);
    
    @NotNull
    ToolRule addRule(@NotNull final Material p0, @Nullable final Float p1, @Nullable final Boolean p2);
    
    @NotNull
    ToolRule addRule(@NotNull final Collection<Material> p0, @Nullable final Float p1, @Nullable final Boolean p2);
    
    @NotNull
    ToolRule addRule(@NotNull final Tag<Material> p0, @Nullable final Float p1, @Nullable final Boolean p2);
    
    boolean removeRule(@NotNull final ToolRule p0);
    
    public interface ToolRule extends ConfigurationSerializable
    {
        @NotNull
        Collection<Material> getBlocks();
        
        void setBlocks(@NotNull final Material p0);
        
        void setBlocks(@NotNull final Collection<Material> p0);
        
        void setBlocks(@NotNull final Tag<Material> p0);
        
        @Nullable
        Float getSpeed();
        
        void setSpeed(@Nullable final Float p0);
        
        @Nullable
        Boolean isCorrectForDrops();
        
        void setCorrectForDrops(@Nullable final Boolean p0);
    }
}
