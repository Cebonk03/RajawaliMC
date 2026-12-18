// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.entity;

import org.bukkit.Material;
import org.jetbrains.annotations.NotNull;
import org.bukkit.TreeSpecies;
import io.papermc.paper.entity.Leashable;

public interface Boat extends Vehicle, Leashable
{
    @Deprecated(since = "1.19", forRemoval = true)
    @NotNull
    TreeSpecies getWoodType();
    
    @Deprecated(since = "1.19", forRemoval = true)
    void setWoodType(@NotNull final TreeSpecies p0);
    
    @Deprecated(since = "1.21.2")
    @NotNull
    Type getBoatType();
    
    @Deprecated(since = "1.21.2")
    void setBoatType(@NotNull final Type p0);
    
    @Deprecated(since = "1.9")
    double getMaxSpeed();
    
    @Deprecated(since = "1.9")
    void setMaxSpeed(final double p0);
    
    @Deprecated(since = "1.9")
    double getOccupiedDeceleration();
    
    @Deprecated(since = "1.9")
    void setOccupiedDeceleration(final double p0);
    
    @Deprecated(since = "1.9")
    double getUnoccupiedDeceleration();
    
    @Deprecated(since = "1.9")
    void setUnoccupiedDeceleration(final double p0);
    
    @Deprecated(since = "1.9")
    boolean getWorkOnLand();
    
    @Deprecated(since = "1.9")
    void setWorkOnLand(final boolean p0);
    
    @NotNull
    Status getStatus();
    
    @NotNull
    Material getBoatMaterial();
    
    @Deprecated(since = "1.21.2")
    public enum Type
    {
        OAK(Material.OAK_PLANKS), 
        SPRUCE(Material.SPRUCE_PLANKS), 
        BIRCH(Material.BIRCH_PLANKS), 
        JUNGLE(Material.JUNGLE_PLANKS), 
        ACACIA(Material.ACACIA_PLANKS), 
        CHERRY(Material.CHERRY_PLANKS), 
        DARK_OAK(Material.DARK_OAK_PLANKS), 
        MANGROVE(Material.MANGROVE_PLANKS), 
        BAMBOO(Material.BAMBOO_PLANKS);
        
        private final Material materialBlock;
        
        private Type(final Material materialBlock) {
            this.materialBlock = materialBlock;
        }
        
        @NotNull
        public Material getMaterial() {
            return this.materialBlock;
        }
    }
    
    public enum Status
    {
        NOT_IN_WORLD, 
        IN_WATER, 
        UNDER_WATER, 
        UNDER_FLOWING_WATER, 
        ON_LAND, 
        IN_AIR;
    }
}
