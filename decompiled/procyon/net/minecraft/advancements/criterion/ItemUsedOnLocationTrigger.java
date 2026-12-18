// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.advancements.criterion;

import java.util.function.BiFunction;
import com.mojang.datafixers.kinds.Applicative;
import com.mojang.datafixers.kinds.App;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.world.level.storage.loot.predicates.MatchTool;
import net.minecraft.world.level.storage.loot.predicates.LocationCheck;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.level.block.state.properties.Property;
import java.util.function.Function;
import java.util.Arrays;
import net.minecraft.advancements.CriteriaTriggers;
import net.minecraft.world.level.storage.loot.predicates.LootItemBlockStatePropertyCondition;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;
import net.minecraft.advancements.Criterion;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.server.level.ServerLevel;
import java.util.Optional;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.parameters.LootContextParamSets;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.item.ItemStack;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerPlayer;
import com.mojang.serialization.Codec;

public class ItemUsedOnLocationTrigger extends SimpleCriterionTrigger<TriggerInstance>
{
    @Override
    public Codec<TriggerInstance> codec() {
        return TriggerInstance.CODEC;
    }
    
    public void trigger(final ServerPlayer player, final BlockPos pos, final ItemStack stack) {
        final ServerLevel serverLevel = player.level();
        final BlockState blockState = serverLevel.getBlockState(pos);
        final LootParams lootParams = new LootParams.Builder(serverLevel).withParameter(LootContextParams.ORIGIN, pos.getCenter()).withParameter(LootContextParams.THIS_ENTITY, player).withParameter(LootContextParams.BLOCK_STATE, blockState).withParameter(LootContextParams.TOOL, stack).create(LootContextParamSets.ADVANCEMENT_LOCATION);
        final LootContext lootContext = new LootContext.Builder(lootParams).create(Optional.empty());
        this.trigger(player, trigger -> trigger.matches(lootContext));
    }
    
    record TriggerInstance(Optional<ContextAwarePredicate> player, Optional<ContextAwarePredicate> location) implements SimpleInstance {
        public static final Codec<TriggerInstance> CODEC;
        
        public static Criterion<TriggerInstance> placedBlock(final Block block) {
            final ContextAwarePredicate contextAwarePredicate = ContextAwarePredicate.create(LootItemBlockStatePropertyCondition.hasBlockStateProperties(block).build());
            return CriteriaTriggers.PLACED_BLOCK.createCriterion(new TriggerInstance(Optional.empty(), Optional.of(contextAwarePredicate)));
        }
        
        public static Criterion<TriggerInstance> placedBlock(final LootItemCondition.Builder... conditions) {
            final ContextAwarePredicate contextAwarePredicate = ContextAwarePredicate.create((LootItemCondition[])Arrays.stream(conditions).map((Function<? super LootItemCondition.Builder, ?>)LootItemCondition.Builder::build).toArray(LootItemCondition[]::new));
            return CriteriaTriggers.PLACED_BLOCK.createCriterion(new TriggerInstance(Optional.empty(), Optional.of(contextAwarePredicate)));
        }
        
        public static <T extends Comparable<T>> Criterion<TriggerInstance> placedBlockWithProperties(final Block block, final Property<T> property, final String value) {
            final StatePropertiesPredicate.Builder builder = StatePropertiesPredicate.Builder.properties().hasProperty(property, value);
            final ContextAwarePredicate contextAwarePredicate = ContextAwarePredicate.create(LootItemBlockStatePropertyCondition.hasBlockStateProperties(block).setProperties(builder).build());
            return CriteriaTriggers.PLACED_BLOCK.createCriterion(new TriggerInstance(Optional.empty(), Optional.of(contextAwarePredicate)));
        }
        
        public static Criterion<TriggerInstance> placedBlockWithProperties(final Block block, final Property<Boolean> property, final boolean value) {
            return placedBlockWithProperties(block, property, String.valueOf(value));
        }
        
        public static Criterion<TriggerInstance> placedBlockWithProperties(final Block block, final Property<Integer> property, final int value) {
            return placedBlockWithProperties(block, property, String.valueOf(value));
        }
        
        public static <T extends Comparable<T> & StringRepresentable> Criterion<TriggerInstance> placedBlockWithProperties(final Block block, final Property<T> property, final T value) {
            return placedBlockWithProperties(block, property, value.getSerializedName());
        }
        
        private static TriggerInstance itemUsedOnLocation(final LocationPredicate.Builder location, final ItemPredicate.Builder tool) {
            final ContextAwarePredicate contextAwarePredicate = ContextAwarePredicate.create(LocationCheck.checkLocation(location).build(), MatchTool.toolMatches(tool).build());
            return new TriggerInstance(Optional.empty(), Optional.of(contextAwarePredicate));
        }
        
        public static Criterion<TriggerInstance> itemUsedOnBlock(final LocationPredicate.Builder location, final ItemPredicate.Builder tool) {
            return CriteriaTriggers.ITEM_USED_ON_BLOCK.createCriterion(itemUsedOnLocation(location, tool));
        }
        
        public static Criterion<TriggerInstance> allayDropItemOnBlock(final LocationPredicate.Builder location, final ItemPredicate.Builder tool) {
            return CriteriaTriggers.ALLAY_DROP_ITEM_ON_BLOCK.createCriterion(itemUsedOnLocation(location, tool));
        }
        
        public boolean matches(final LootContext context) {
            return this.location.isEmpty() || this.location.get().matches(context);
        }
        
        @Override
        public void validate(final CriterionValidator validator) {
            super.validate(validator);
            this.location.ifPresent(contextAwarePredicate -> validator.validate(contextAwarePredicate, LootContextParamSets.ADVANCEMENT_LOCATION, "location"));
        }
        
        static {
            CODEC = RecordCodecBuilder.create(instance -> instance.group(EntityPredicate.ADVANCEMENT_CODEC.optionalFieldOf("player").forGetter(TriggerInstance::player), ContextAwarePredicate.CODEC.optionalFieldOf("location").forGetter(TriggerInstance::location)).apply(instance, TriggerInstance::new));
        }
    }
}
