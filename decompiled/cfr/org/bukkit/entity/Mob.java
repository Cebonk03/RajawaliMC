/*
 * Decompiled with CFR 0.152.
 */
package org.bukkit.entity;

import com.destroystokyo.paper.entity.Pathfinder;
import io.papermc.paper.entity.Leashable;
import net.kyori.adventure.util.TriState;
import org.bukkit.Location;
import org.bukkit.Sound;
import org.bukkit.entity.Entity;
import org.bukkit.entity.LivingEntity;
import org.bukkit.inventory.EntityEquipment;
import org.bukkit.loot.LootTable;
import org.bukkit.loot.Lootable;
import org.jspecify.annotations.NullMarked;
import org.jspecify.annotations.Nullable;

@NullMarked
public interface Mob
extends LivingEntity,
Lootable,
Leashable {
    public boolean shouldDespawnInPeaceful();

    public void setDespawnInPeacefulOverride(TriState var1);

    public TriState getDespawnInPeacefulOverride();

    @Override
    public EntityEquipment getEquipment();

    public Pathfinder getPathfinder();

    public boolean isInDaylight();

    public void lookAt(Location var1);

    public void lookAt(Location var1, float var2, float var3);

    public void lookAt(Entity var1);

    public void lookAt(Entity var1, float var2, float var3);

    public void lookAt(double var1, double var3, double var5);

    public void lookAt(double var1, double var3, double var5, float var7, float var8);

    public int getHeadRotationSpeed();

    public int getMaxHeadPitch();

    public void setTarget(@Nullable LivingEntity var1);

    public @Nullable LivingEntity getTarget();

    public void setAware(boolean var1);

    public boolean isAware();

    public @Nullable Sound getAmbientSound();

    @Override
    default public void setLootTable(@Nullable LootTable table, long seed) {
        this.setLootTable(table);
        this.setSeed(seed);
    }

    public boolean isAggressive();

    public void setAggressive(boolean var1);

    public boolean isLeftHanded();

    public void setLeftHanded(boolean var1);

    public int getPossibleExperienceReward();
}

