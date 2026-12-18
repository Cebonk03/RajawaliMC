// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.advancements.criterion;

import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import com.mojang.serialization.MapCodec;

public class EntitySubPredicates
{
    public static final MapCodec<LightningBoltPredicate> LIGHTNING;
    public static final MapCodec<FishingHookPredicate> FISHING_HOOK;
    public static final MapCodec<PlayerPredicate> PLAYER;
    public static final MapCodec<SlimePredicate> SLIME;
    public static final MapCodec<RaiderPredicate> RAIDER;
    public static final MapCodec<SheepPredicate> SHEEP;
    
    private static <T extends EntitySubPredicate> MapCodec<T> register(final String name, final MapCodec<T> codec) {
        return Registry.register(BuiltInRegistries.ENTITY_SUB_PREDICATE_TYPE, name, codec);
    }
    
    public static MapCodec<? extends EntitySubPredicate> bootstrap(final Registry<MapCodec<? extends EntitySubPredicate>> registry) {
        return EntitySubPredicates.LIGHTNING;
    }
    
    static {
        LIGHTNING = register("lightning", LightningBoltPredicate.CODEC);
        FISHING_HOOK = register("fishing_hook", FishingHookPredicate.CODEC);
        PLAYER = register("player", PlayerPredicate.CODEC);
        SLIME = register("slime", SlimePredicate.CODEC);
        RAIDER = register("raider", RaiderPredicate.CODEC);
        SHEEP = register("sheep", SheepPredicate.CODEC);
    }
}
