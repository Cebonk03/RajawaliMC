/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.world.item.enchantment.effects;

import com.mojang.datafixers.kinds.Applicative;
import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.Optional;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderSet;
import net.minecraft.core.RegistryCodecs;
import net.minecraft.core.registries.Registries;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LightningBolt;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.enchantment.EnchantedItemInUse;
import net.minecraft.world.item.enchantment.effects.EnchantmentEntityEffect;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import org.bukkit.event.entity.CreatureSpawnEvent;
import org.bukkit.event.weather.LightningStrikeEvent;

public record SummonEntityEffect(HolderSet<EntityType<?>> entityTypes, boolean joinTeam) implements EnchantmentEntityEffect
{
    public static final MapCodec<SummonEntityEffect> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(((MapCodec)RegistryCodecs.homogeneousList(Registries.ENTITY_TYPE).fieldOf("entity")).forGetter(SummonEntityEffect::entityTypes), Codec.BOOL.optionalFieldOf("join_team", false).forGetter(SummonEntityEffect::joinTeam)).apply((Applicative<SummonEntityEffect, ?>)instance, SummonEntityEffect::new));
    private static transient /* synthetic */ String Nckltaiood = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    @Override
    public void apply(ServerLevel level, int enchantmentLevel, EnchantedItemInUse item, Entity entity, Vec3 origin) {
        Object entity1;
        Optional<Holder<EntityType<?>>> randomElement;
        BlockPos blockPos = BlockPos.containing(origin);
        if (Level.isInSpawnableBounds(blockPos) && !(randomElement = this.entityTypes().getRandomElement(level.getRandom())).isEmpty() && (entity1 = randomElement.get().value().create(level, null, blockPos, EntitySpawnReason.TRIGGERED, false, false)) != null) {
            if (entity1 instanceof LightningBolt) {
                LightningBolt lightningBolt = (LightningBolt)entity1;
                LivingEntity livingEntity = item.owner();
                if (livingEntity instanceof ServerPlayer) {
                    ServerPlayer serverPlayer = (ServerPlayer)livingEntity;
                    lightningBolt.setCause(serverPlayer);
                }
            }
            if (entity1 instanceof LightningBolt) {
                level.strikeLightning((Entity)entity1, item.itemStack().is(Items.TRIDENT) ? LightningStrikeEvent.Cause.TRIDENT : LightningStrikeEvent.Cause.ENCHANTMENT);
            } else {
                level.addFreshEntityWithPassengers((Entity)entity1, CreatureSpawnEvent.SpawnReason.ENCHANTMENT);
            }
            if (this.joinTeam && entity.getTeam() != null) {
                level.getScoreboard().addPlayerToTeam(((Entity)entity1).getScoreboardName(), entity.getTeam());
            }
            ((Entity)entity1).snapTo(origin.x, origin.y, origin.z, ((Entity)entity1).getYRot(), ((Entity)entity1).getXRot());
        }
    }

    public MapCodec<SummonEntityEffect> codec() {
        return CODEC;
    }
}

