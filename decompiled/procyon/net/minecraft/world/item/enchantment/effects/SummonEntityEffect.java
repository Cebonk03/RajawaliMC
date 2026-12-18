// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.item.enchantment.effects;

import java.util.function.BiFunction;
import com.mojang.datafixers.kinds.Applicative;
import com.mojang.serialization.Codec;
import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceKey;
import net.minecraft.core.RegistryCodecs;
import net.minecraft.core.registries.Registries;
import com.mojang.datafixers.kinds.App;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.world.entity.LivingEntity;
import java.util.Optional;
import org.bukkit.event.entity.CreatureSpawnEvent;
import org.bukkit.event.weather.LightningStrikeEvent;
import net.minecraft.world.item.Items;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LightningBolt;
import java.util.function.Consumer;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.core.Holder;
import net.minecraft.world.level.Level;
import net.minecraft.core.Position;
import net.minecraft.core.BlockPos;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.enchantment.EnchantedItemInUse;
import net.minecraft.server.level.ServerLevel;
import com.mojang.serialization.MapCodec;
import net.minecraft.world.entity.EntityType;
import net.minecraft.core.HolderSet;

record SummonEntityEffect(HolderSet<EntityType<?>> entityTypes, boolean joinTeam) implements EnchantmentEntityEffect {
    public static final MapCodec<SummonEntityEffect> CODEC;
    
    @Override
    public void apply(final ServerLevel level, final int enchantmentLevel, final EnchantedItemInUse item, final Entity entity, final Vec3 origin) {
        final BlockPos blockPos = BlockPos.containing(origin);
        if (Level.isInSpawnableBounds(blockPos)) {
            final Optional<Holder<EntityType<?>>> randomElement = this.entityTypes().getRandomElement(level.getRandom());
            if (!randomElement.isEmpty()) {
                final Entity entity2 = ((EntityType)randomElement.get().value()).create(level, null, blockPos, EntitySpawnReason.TRIGGERED, false, false);
                if (entity2 != null) {
                    if (entity2 instanceof final LightningBolt lightningBolt) {
                        final LivingEntity owner = item.owner();
                        if (owner instanceof final ServerPlayer serverPlayer) {
                            lightningBolt.setCause(serverPlayer);
                        }
                    }
                    if (entity2 instanceof LightningBolt) {
                        level.strikeLightning(entity2, item.itemStack().is(Items.TRIDENT) ? LightningStrikeEvent.Cause.TRIDENT : LightningStrikeEvent.Cause.ENCHANTMENT);
                    }
                    else {
                        level.addFreshEntityWithPassengers(entity2, CreatureSpawnEvent.SpawnReason.ENCHANTMENT);
                    }
                    if (this.joinTeam && entity.getTeam() != null) {
                        level.getScoreboard().addPlayerToTeam(entity2.getScoreboardName(), entity.getTeam());
                    }
                    entity2.snapTo(origin.x, origin.y, origin.z, entity2.getYRot(), entity2.getXRot());
                }
            }
        }
    }
    
    @Override
    public MapCodec<SummonEntityEffect> codec() {
        return SummonEntityEffect.CODEC;
    }
    
    static {
        CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(RegistryCodecs.homogeneousList((ResourceKey<? extends Registry<Object>>)Registries.ENTITY_TYPE).fieldOf("entity").forGetter(SummonEntityEffect::entityTypes), Codec.BOOL.optionalFieldOf("join_team", false).forGetter(SummonEntityEffect::joinTeam)).apply(instance, SummonEntityEffect::new));
    }
}
