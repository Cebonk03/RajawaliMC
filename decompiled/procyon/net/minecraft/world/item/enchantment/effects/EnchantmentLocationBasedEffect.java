// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.item.enchantment.effects;

import java.util.function.Function;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.enchantment.EnchantedItemInUse;
import net.minecraft.server.level.ServerLevel;
import com.mojang.serialization.MapCodec;
import net.minecraft.core.Registry;
import com.mojang.serialization.Codec;

public interface EnchantmentLocationBasedEffect
{
    public static final Codec<EnchantmentLocationBasedEffect> CODEC = BuiltInRegistries.ENCHANTMENT_LOCATION_BASED_EFFECT_TYPE.byNameCodec().dispatch((Function<? super EnchantmentLocationBasedEffect, ? extends MapCodec<? extends EnchantmentLocationBasedEffect>>)EnchantmentLocationBasedEffect::codec, (Function<? super MapCodec<? extends EnchantmentLocationBasedEffect>, ? extends MapCodec<? extends EnchantmentLocationBasedEffect>>)Function.identity());
    
    default MapCodec<? extends EnchantmentLocationBasedEffect> bootstrap(final Registry<MapCodec<? extends EnchantmentLocationBasedEffect>> registry) {
        Registry.register(registry, "all_of", AllOf.LocationBasedEffects.CODEC);
        Registry.register(registry, "apply_mob_effect", ApplyMobEffect.CODEC);
        Registry.register(registry, "attribute", EnchantmentAttributeEffect.CODEC);
        Registry.register(registry, "change_item_damage", ChangeItemDamage.CODEC);
        Registry.register(registry, "damage_entity", DamageEntity.CODEC);
        Registry.register(registry, "explode", ExplodeEffect.CODEC);
        Registry.register(registry, "ignite", Ignite.CODEC);
        Registry.register(registry, "apply_impulse", ApplyEntityImpulse.CODEC);
        Registry.register(registry, "apply_exhaustion", ApplyExhaustion.CODEC);
        Registry.register(registry, "play_sound", PlaySoundEffect.CODEC);
        Registry.register(registry, "replace_block", ReplaceBlock.CODEC);
        Registry.register(registry, "replace_disk", ReplaceDisk.CODEC);
        Registry.register(registry, "run_function", RunFunction.CODEC);
        Registry.register(registry, "set_block_properties", SetBlockProperties.CODEC);
        Registry.register(registry, "spawn_particles", SpawnParticlesEffect.CODEC);
        return Registry.register(registry, "summon_entity", SummonEntityEffect.CODEC);
    }
    
    void onChangedBlock(final ServerLevel p0, final int p1, final EnchantedItemInUse p2, final Entity p3, final Vec3 p4, final boolean p5);
    
    default void onDeactivated(final EnchantedItemInUse item, final Entity entity, final Vec3 pos, final int enchantmentLevel) {
    }
    
    MapCodec<? extends EnchantmentLocationBasedEffect> codec();
}
