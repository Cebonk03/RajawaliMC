// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.entity;

import java.util.Set;
import org.jetbrains.annotations.NotNull;
import org.bukkit.Material;
import com.destroystokyo.paper.entity.RangedEntity;
import org.bukkit.inventory.InventoryHolder;

public interface Piglin extends PiglinAbstract, InventoryHolder, RangedEntity
{
    boolean isAbleToHunt();
    
    void setIsAbleToHunt(final boolean p0);
    
    boolean addBarterMaterial(@NotNull final Material p0);
    
    boolean removeBarterMaterial(@NotNull final Material p0);
    
    boolean addMaterialOfInterest(@NotNull final Material p0);
    
    boolean removeMaterialOfInterest(@NotNull final Material p0);
    
    @NotNull
    Set<Material> getInterestList();
    
    @NotNull
    Set<Material> getBarterList();
    
    void setChargingCrossbow(final boolean p0);
    
    boolean isChargingCrossbow();
    
    void setDancing(final boolean p0);
    
    void setDancing(final long p0);
    
    boolean isDancing();
}
