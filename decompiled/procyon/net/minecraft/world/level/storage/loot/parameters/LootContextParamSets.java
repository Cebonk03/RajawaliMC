// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.storage.loot.parameters;

import java.util.Objects;
import com.google.common.collect.HashBiMap;
import java.util.function.Function;
import java.util.Optional;
import com.mojang.serialization.DataResult;
import net.minecraft.util.context.ContextKey;
import java.util.function.Consumer;
import com.mojang.serialization.Codec;
import net.minecraft.util.context.ContextKeySet;
import net.minecraft.resources.Identifier;
import com.google.common.collect.BiMap;

public class LootContextParamSets
{
    private static final BiMap<Identifier, ContextKeySet> REGISTRY;
    public static final Codec<ContextKeySet> CODEC;
    public static final ContextKeySet EMPTY;
    public static final ContextKeySet CHEST;
    public static final ContextKeySet COMMAND;
    public static final ContextKeySet SELECTOR;
    public static final ContextKeySet FISHING;
    public static final ContextKeySet ENTITY;
    public static final ContextKeySet EQUIPMENT;
    public static final ContextKeySet ARCHAEOLOGY;
    public static final ContextKeySet GIFT;
    public static final ContextKeySet PIGLIN_BARTER;
    public static final ContextKeySet VAULT;
    public static final ContextKeySet ADVANCEMENT_REWARD;
    public static final ContextKeySet ADVANCEMENT_ENTITY;
    public static final ContextKeySet ADVANCEMENT_LOCATION;
    public static final ContextKeySet BLOCK_USE;
    public static final ContextKeySet ALL_PARAMS;
    public static final ContextKeySet BLOCK;
    public static final ContextKeySet SHEARING;
    public static final ContextKeySet ENTITY_INTERACT;
    public static final ContextKeySet BLOCK_INTERACT;
    public static final ContextKeySet ENCHANTED_DAMAGE;
    public static final ContextKeySet ENCHANTED_ITEM;
    public static final ContextKeySet ENCHANTED_LOCATION;
    public static final ContextKeySet ENCHANTED_ENTITY;
    public static final ContextKeySet HIT_BLOCK;
    
    private static ContextKeySet register(final String name, final Consumer<ContextKeySet.Builder> constructor) {
        final ContextKeySet.Builder builder = new ContextKeySet.Builder();
        constructor.accept(builder);
        final ContextKeySet contextKeySet = builder.build();
        final Identifier identifier = Identifier.withDefaultNamespace(name);
        final ContextKeySet contextKeySet2 = LootContextParamSets.REGISTRY.put(identifier, contextKeySet);
        if (contextKeySet2 != null) {
            throw new IllegalStateException("Loot table parameter set " + String.valueOf(identifier) + " is already registered");
        }
        return contextKeySet;
    }
    
    static {
        REGISTRY = HashBiMap.create();
        final Codec<Identifier> codec = Identifier.CODEC;
        final Function<Object, DataResult<?>> to = identifier -> Optional.ofNullable(LootContextParamSets.REGISTRY.get(identifier)).map((Function<? super ContextKeySet, ? extends DataResult<?>>)DataResult::success).orElseGet(() -> DataResult.error(() -> "No parameter set exists with id: '" + String.valueOf(identifier)));
        final BiMap<ContextKeySet, Identifier> inverse = LootContextParamSets.REGISTRY.inverse();
        Objects.requireNonNull(inverse);
        CODEC = codec.comapFlatMap((Function<? super Identifier, ? extends DataResult<?>>)to, (Function<? super Object, ? extends Identifier>)inverse::get);
        EMPTY = register("empty", builder -> {});
        CHEST = register("chest", builder -> builder.required(LootContextParams.ORIGIN).optional(LootContextParams.THIS_ENTITY));
        COMMAND = register("command", builder -> builder.required(LootContextParams.ORIGIN).optional(LootContextParams.THIS_ENTITY));
        SELECTOR = register("selector", builder -> builder.required(LootContextParams.ORIGIN).required(LootContextParams.THIS_ENTITY));
        FISHING = register("fishing", builder -> builder.required(LootContextParams.ORIGIN).required(LootContextParams.TOOL).optional(LootContextParams.THIS_ENTITY));
        ENTITY = register("entity", builder -> builder.required(LootContextParams.THIS_ENTITY).required(LootContextParams.ORIGIN).required(LootContextParams.DAMAGE_SOURCE).optional(LootContextParams.ATTACKING_ENTITY).optional(LootContextParams.DIRECT_ATTACKING_ENTITY).optional(LootContextParams.LAST_DAMAGE_PLAYER));
        EQUIPMENT = register("equipment", builder -> builder.required(LootContextParams.ORIGIN).required(LootContextParams.THIS_ENTITY));
        ARCHAEOLOGY = register("archaeology", builder -> builder.required(LootContextParams.ORIGIN).required(LootContextParams.THIS_ENTITY).required(LootContextParams.TOOL));
        GIFT = register("gift", builder -> builder.required(LootContextParams.ORIGIN).required(LootContextParams.THIS_ENTITY));
        PIGLIN_BARTER = register("barter", builder -> builder.required(LootContextParams.THIS_ENTITY));
        VAULT = register("vault", builder -> builder.required(LootContextParams.ORIGIN).optional(LootContextParams.THIS_ENTITY).optional(LootContextParams.TOOL));
        ADVANCEMENT_REWARD = register("advancement_reward", builder -> builder.required(LootContextParams.THIS_ENTITY).required(LootContextParams.ORIGIN));
        ADVANCEMENT_ENTITY = register("advancement_entity", builder -> builder.required(LootContextParams.THIS_ENTITY).required(LootContextParams.ORIGIN));
        ADVANCEMENT_LOCATION = register("advancement_location", builder -> builder.required(LootContextParams.THIS_ENTITY).required(LootContextParams.ORIGIN).required(LootContextParams.TOOL).required(LootContextParams.BLOCK_STATE));
        BLOCK_USE = register("block_use", builder -> builder.required(LootContextParams.THIS_ENTITY).required(LootContextParams.ORIGIN).required(LootContextParams.BLOCK_STATE));
        ALL_PARAMS = register("generic", builder -> builder.required(LootContextParams.THIS_ENTITY).required(LootContextParams.LAST_DAMAGE_PLAYER).required(LootContextParams.DAMAGE_SOURCE).required(LootContextParams.ATTACKING_ENTITY).required(LootContextParams.DIRECT_ATTACKING_ENTITY).required(LootContextParams.ORIGIN).required(LootContextParams.BLOCK_STATE).required(LootContextParams.BLOCK_ENTITY).required(LootContextParams.TOOL).required(LootContextParams.EXPLOSION_RADIUS));
        BLOCK = register("block", builder -> builder.required(LootContextParams.BLOCK_STATE).required(LootContextParams.ORIGIN).required(LootContextParams.TOOL).optional(LootContextParams.THIS_ENTITY).optional(LootContextParams.BLOCK_ENTITY).optional(LootContextParams.EXPLOSION_RADIUS));
        SHEARING = register("shearing", builder -> builder.required(LootContextParams.ORIGIN).required(LootContextParams.THIS_ENTITY).required(LootContextParams.TOOL));
        ENTITY_INTERACT = register("entity_interact", builder -> builder.required(LootContextParams.TARGET_ENTITY).optional(LootContextParams.INTERACTING_ENTITY).required(LootContextParams.TOOL));
        BLOCK_INTERACT = register("block_interact", builder -> builder.required(LootContextParams.BLOCK_STATE).optional(LootContextParams.BLOCK_ENTITY).optional(LootContextParams.INTERACTING_ENTITY).optional(LootContextParams.TOOL));
        ENCHANTED_DAMAGE = register("enchanted_damage", builder -> builder.required(LootContextParams.THIS_ENTITY).required(LootContextParams.ENCHANTMENT_LEVEL).required(LootContextParams.ORIGIN).required(LootContextParams.DAMAGE_SOURCE).optional(LootContextParams.DIRECT_ATTACKING_ENTITY).optional(LootContextParams.ATTACKING_ENTITY));
        ENCHANTED_ITEM = register("enchanted_item", builder -> builder.required(LootContextParams.TOOL).required(LootContextParams.ENCHANTMENT_LEVEL));
        ENCHANTED_LOCATION = register("enchanted_location", builder -> builder.required(LootContextParams.THIS_ENTITY).required(LootContextParams.ENCHANTMENT_LEVEL).required(LootContextParams.ORIGIN).required(LootContextParams.ENCHANTMENT_ACTIVE));
        ENCHANTED_ENTITY = register("enchanted_entity", builder -> builder.required(LootContextParams.THIS_ENTITY).required(LootContextParams.ENCHANTMENT_LEVEL).required(LootContextParams.ORIGIN));
        HIT_BLOCK = register("hit_block", builder -> builder.required(LootContextParams.THIS_ENTITY).required(LootContextParams.ENCHANTMENT_LEVEL).required(LootContextParams.ORIGIN).required(LootContextParams.BLOCK_STATE));
    }
}
