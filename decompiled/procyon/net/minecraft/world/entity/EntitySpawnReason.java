// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.entity;

import com.universeprojects.config.UniverseConfig;

public enum EntitySpawnReason
{
    NATURAL, 
    CHUNK_GENERATION, 
    SPAWNER, 
    STRUCTURE, 
    BREEDING, 
    MOB_SUMMONED, 
    JOCKEY, 
    EVENT, 
    CONVERSION, 
    REINFORCEMENT, 
    TRIGGERED, 
    BUCKET, 
    SPAWN_ITEM_USE, 
    COMMAND, 
    DISPENSER, 
    PATROL, 
    TRIAL_SPAWNER, 
    LOAD, 
    DIMENSION_TRAVEL;
    
    public static boolean isSpawner(final EntitySpawnReason reason) {
        return reason == EntitySpawnReason.SPAWNER || reason == EntitySpawnReason.TRIAL_SPAWNER;
    }
    
    public static boolean ignoresLightRequirements(final EntitySpawnReason reason) {
        return (reason == EntitySpawnReason.SPAWNER) ? UniverseConfig.disableSpawnerLightChecks : (reason == EntitySpawnReason.TRIAL_SPAWNER);
    }
}
