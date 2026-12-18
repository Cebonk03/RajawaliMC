// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.storage.loot.predicates;

import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.RegistryFileCodec;
import net.minecraft.core.registries.Registries;
import com.mojang.serialization.MapCodec;
import java.util.function.Function;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.Holder;
import com.mojang.serialization.Codec;
import net.minecraft.world.level.storage.loot.LootContext;
import java.util.function.Predicate;
import net.minecraft.world.level.storage.loot.LootContextUser;

public interface LootItemCondition extends LootContextUser, Predicate<LootContext>
{
    public static final Codec<LootItemCondition> TYPED_CODEC = BuiltInRegistries.LOOT_CONDITION_TYPE.byNameCodec().dispatch("condition", (Function<? super LootItemCondition, ? extends LootItemConditionType>)LootItemCondition::getType, (Function<? super LootItemConditionType, ? extends MapCodec<? extends LootItemCondition>>)LootItemConditionType::codec);
    public static final Codec<LootItemCondition> DIRECT_CODEC = Codec.lazyInitialized(() -> Codec.withAlternative(LootItemCondition.TYPED_CODEC, AllOfCondition.INLINE_CODEC));
    public static final Codec<Holder<LootItemCondition>> CODEC = RegistryFileCodec.create(Registries.PREDICATE, LootItemCondition.DIRECT_CODEC);
    
    LootItemConditionType getType();
    
    @FunctionalInterface
    public interface Builder
    {
        LootItemCondition build();
        
        default Builder invert() {
            return InvertedLootItemCondition.invert(this);
        }
        
        default AnyOfCondition.Builder or(final Builder condition) {
            return AnyOfCondition.anyOf(this, condition);
        }
        
        default AllOfCondition.Builder and(final Builder condition) {
            return AllOfCondition.allOf(this, condition);
        }
    }
}
