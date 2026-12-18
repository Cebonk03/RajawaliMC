// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.event.entity;

import org.jetbrains.annotations.ApiStatus;
import org.bukkit.entity.Entity;
import org.jetbrains.annotations.NotNull;
import org.bukkit.entity.LivingEntity;

public class CreatureSpawnEvent extends EntitySpawnEvent
{
    private final SpawnReason spawnReason;
    
    @ApiStatus.Internal
    public CreatureSpawnEvent(@NotNull final LivingEntity spawnee, @NotNull final SpawnReason spawnReason) {
        super(spawnee);
        this.spawnReason = spawnReason;
    }
    
    @NotNull
    @Override
    public LivingEntity getEntity() {
        return (LivingEntity)this.entity;
    }
    
    @NotNull
    public SpawnReason getSpawnReason() {
        return this.spawnReason;
    }
    
    public enum SpawnReason
    {
        NATURAL, 
        JOCKEY, 
        @Deprecated(since = "1.14", forRemoval = true)
        CHUNK_GEN, 
        SPAWNER, 
        TRIAL_SPAWNER, 
        EGG, 
        SPAWNER_EGG, 
        LIGHTNING, 
        BUILD_SNOWMAN, 
        BUILD_IRONGOLEM, 
        BUILD_COPPERGOLEM, 
        BUILD_WITHER, 
        VILLAGE_DEFENSE, 
        VILLAGE_INVASION, 
        BREEDING, 
        SLIME_SPLIT, 
        REINFORCEMENTS, 
        NETHER_PORTAL, 
        DISPENSE_EGG, 
        INFECTION, 
        CURED, 
        OCELOT_BABY, 
        SILVERFISH_BLOCK, 
        MOUNT, 
        TRAP, 
        ENDER_PEARL, 
        SHOULDER_ENTITY, 
        DROWNED, 
        SHEARED, 
        EXPLOSION, 
        RAID, 
        PATROL, 
        BEEHIVE, 
        PIGLIN_ZOMBIFIED, 
        SPELL, 
        FROZEN, 
        METAMORPHOSIS, 
        DUPLICATION, 
        COMMAND, 
        ENCHANTMENT, 
        OMINOUS_ITEM_SPAWNER, 
        BUCKET, 
        POTION_EFFECT, 
        REANIMATE, 
        REHYDRATION, 
        CUSTOM, 
        DEFAULT;
    }
}
