// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.entity;

import org.bukkit.loot.LootTable;
import org.bukkit.Sound;
import org.bukkit.Location;
import com.destroystokyo.paper.entity.Pathfinder;
import org.bukkit.inventory.EntityEquipment;
import net.kyori.adventure.util.TriState;
import org.jspecify.annotations.NullMarked;
import io.papermc.paper.entity.Leashable;
import org.bukkit.loot.Lootable;

@NullMarked
public interface Mob extends LivingEntity, Lootable, Leashable
{
    boolean shouldDespawnInPeaceful();
    
    void setDespawnInPeacefulOverride(final TriState p0);
    
    TriState getDespawnInPeacefulOverride();
    
    EntityEquipment getEquipment();
    
    Pathfinder getPathfinder();
    
    boolean isInDaylight();
    
    void lookAt(final Location p0);
    
    void lookAt(final Location p0, final float p1, final float p2);
    
    void lookAt(final Entity p0);
    
    void lookAt(final Entity p0, final float p1, final float p2);
    
    void lookAt(final double p0, final double p1, final double p2);
    
    void lookAt(final double p0, final double p1, final double p2, final float p3, final float p4);
    
    int getHeadRotationSpeed();
    
    int getMaxHeadPitch();
    
    void setTarget(final LivingEntity p0);
    
    LivingEntity getTarget();
    
    void setAware(final boolean p0);
    
    boolean isAware();
    
    Sound getAmbientSound();
    
    default void setLootTable(final LootTable table, final long seed) {
        this.setLootTable(table);
        this.setSeed(seed);
    }
    
    boolean isAggressive();
    
    void setAggressive(final boolean p0);
    
    boolean isLeftHanded();
    
    void setLeftHanded(final boolean p0);
    
    int getPossibleExperienceReward();
}
