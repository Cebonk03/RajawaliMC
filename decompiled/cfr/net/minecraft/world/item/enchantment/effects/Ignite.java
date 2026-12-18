/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.world.item.enchantment.effects;

import com.mojang.datafixers.kinds.Applicative;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.enchantment.EnchantedItemInUse;
import net.minecraft.world.item.enchantment.LevelBasedValue;
import net.minecraft.world.item.enchantment.effects.EnchantmentEntityEffect;
import net.minecraft.world.phys.Vec3;
import org.bukkit.Bukkit;
import org.bukkit.entity.Entity;
import org.bukkit.event.entity.EntityCombustByEntityEvent;
import org.bukkit.event.entity.EntityCombustEvent;

public record Ignite(LevelBasedValue duration) implements EnchantmentEntityEffect
{
    public static final MapCodec<Ignite> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(((MapCodec)LevelBasedValue.CODEC.fieldOf("duration")).forGetter(ignite -> ignite.duration)).apply((Applicative<Ignite, ?>)instance, Ignite::new));
    private static transient /* synthetic */ String CSoBwEsabW = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    @Override
    public void apply(ServerLevel level, int enchantmentLevel, EnchantedItemInUse item, net.minecraft.world.entity.Entity entity, Vec3 origin) {
        EntityCombustEvent entityCombustEvent = item.owner() != null ? new EntityCombustByEntityEvent((Entity)item.owner().getBukkitEntity(), (Entity)entity.getBukkitEntity(), this.duration.calculate(enchantmentLevel)) : new EntityCombustEvent((Entity)entity.getBukkitEntity(), this.duration.calculate(enchantmentLevel));
        Bukkit.getPluginManager().callEvent(entityCombustEvent);
        if (entityCombustEvent.isCancelled()) {
            return;
        }
        entity.igniteForSeconds(entityCombustEvent.getDuration(), false);
    }

    public MapCodec<Ignite> codec() {
        return CODEC;
    }
}

