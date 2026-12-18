// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.craftbukkit.damage;

import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceKey;
import org.bukkit.craftbukkit.CraftRegistry;
import net.minecraft.core.registries.Registries;
import org.bukkit.damage.DeathMessageType;
import org.bukkit.damage.DamageEffect;
import org.bukkit.damage.DamageScaling;
import net.minecraft.core.Holder;
import org.jspecify.annotations.NullMarked;
import net.minecraft.world.damagesource.DamageType;
import io.papermc.paper.registry.HolderableBase;

@NullMarked
public class CraftDamageType extends HolderableBase<net.minecraft.world.damagesource.DamageType> implements DamageType
{
    public CraftDamageType(final Holder<net.minecraft.world.damagesource.DamageType> holder) {
        super(holder);
    }
    
    @Override
    public String getTranslationKey() {
        return this.getHandle().msgId();
    }
    
    @Override
    public DamageScaling getDamageScaling() {
        return damageScalingToBukkit(this.getHandle().scaling());
    }
    
    @Override
    public DamageEffect getDamageEffect() {
        return CraftDamageEffect.toBukkit(this.getHandle().effects());
    }
    
    @Override
    public DeathMessageType getDeathMessageType() {
        return deathMessageTypeToBukkit(this.getHandle().deathMessageType());
    }
    
    @Override
    public float getExhaustion() {
        return this.getHandle().exhaustion();
    }
    
    public static DeathMessageType deathMessageTypeToBukkit(final net.minecraft.world.damagesource.DeathMessageType deathMessageType) {
        return switch (deathMessageType) {
            default -> throw new MatchException(null, null);
            case DEFAULT -> DeathMessageType.DEFAULT;
            case FALL_VARIANTS -> DeathMessageType.FALL_VARIANTS;
            case INTENTIONAL_GAME_DESIGN -> DeathMessageType.INTENTIONAL_GAME_DESIGN;
        };
    }
    
    public static net.minecraft.world.damagesource.DeathMessageType deathMessageTypeToNMS(final DeathMessageType deathMessageType) {
        return switch (deathMessageType) {
            default -> throw new MatchException(null, null);
            case DEFAULT -> net.minecraft.world.damagesource.DeathMessageType.DEFAULT;
            case FALL_VARIANTS -> net.minecraft.world.damagesource.DeathMessageType.FALL_VARIANTS;
            case INTENTIONAL_GAME_DESIGN -> net.minecraft.world.damagesource.DeathMessageType.INTENTIONAL_GAME_DESIGN;
        };
    }
    
    public static DamageScaling damageScalingToBukkit(final net.minecraft.world.damagesource.DamageScaling damageScaling) {
        return switch (damageScaling) {
            default -> throw new MatchException(null, null);
            case ALWAYS -> DamageScaling.ALWAYS;
            case WHEN_CAUSED_BY_LIVING_NON_PLAYER -> DamageScaling.WHEN_CAUSED_BY_LIVING_NON_PLAYER;
            case NEVER -> DamageScaling.NEVER;
        };
    }
    
    public static net.minecraft.world.damagesource.DamageScaling damageScalingToNMS(final DamageScaling damageScaling) {
        return switch (damageScaling) {
            default -> throw new MatchException(null, null);
            case ALWAYS -> net.minecraft.world.damagesource.DamageScaling.ALWAYS;
            case WHEN_CAUSED_BY_LIVING_NON_PLAYER -> net.minecraft.world.damagesource.DamageScaling.WHEN_CAUSED_BY_LIVING_NON_PLAYER;
            case NEVER -> net.minecraft.world.damagesource.DamageScaling.NEVER;
        };
    }
    
    public static DamageType minecraftHolderToBukkit(final Holder<net.minecraft.world.damagesource.DamageType> minecraftHolder) {
        return CraftRegistry.minecraftHolderToBukkit(minecraftHolder, Registries.DAMAGE_TYPE);
    }
    
    public static Holder<net.minecraft.world.damagesource.DamageType> bukkitToMinecraftHolder(final DamageType bukkitDamageType) {
        return CraftRegistry.bukkitToMinecraftHolder(bukkitDamageType);
    }
}
