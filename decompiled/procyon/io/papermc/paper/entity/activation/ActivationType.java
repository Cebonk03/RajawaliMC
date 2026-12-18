// 
// Decompiled by Procyon v0.6.0
// 

package io.papermc.paper.entity.activation;

import net.minecraft.world.entity.ambient.AmbientCreature;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.raid.Raider;
import net.minecraft.world.entity.monster.Phantom;
import net.minecraft.world.entity.monster.Ghast;
import net.minecraft.world.entity.npc.villager.Villager;
import net.minecraft.world.entity.animal.nautilus.AbstractNautilus;
import net.minecraft.world.entity.animal.AgeableWaterCreature;
import net.minecraft.world.entity.animal.fish.WaterAnimal;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.AABB;

public enum ActivationType
{
    WATER, 
    FLYING_MONSTER, 
    VILLAGER, 
    MONSTER, 
    ANIMAL, 
    RAIDER, 
    MISC;
    
    AABB boundingBox;
    
    private ActivationType() {
        this.boundingBox = new AABB(0.0, 0.0, 0.0, 0.0, 0.0, 0.0);
    }
    
    public static ActivationType activationTypeFor(final Entity entity) {
        if (entity instanceof WaterAnimal || entity instanceof AgeableWaterCreature || entity instanceof AbstractNautilus) {
            return ActivationType.WATER;
        }
        if (entity instanceof Villager) {
            return ActivationType.VILLAGER;
        }
        if (entity instanceof Ghast || entity instanceof Phantom) {
            return ActivationType.FLYING_MONSTER;
        }
        if (entity instanceof Raider) {
            return ActivationType.RAIDER;
        }
        if (entity instanceof Enemy) {
            return ActivationType.MONSTER;
        }
        if (entity instanceof PathfinderMob || entity instanceof AmbientCreature) {
            return ActivationType.ANIMAL;
        }
        return ActivationType.MISC;
    }
}
