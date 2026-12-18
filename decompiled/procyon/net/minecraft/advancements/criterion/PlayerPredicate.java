// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.advancements.criterion;

import net.minecraft.core.registries.BuiltInRegistries;
import com.google.common.base.Suppliers;
import net.minecraft.stats.Stat;
import java.util.function.Supplier;
import net.minecraft.core.Holder;
import net.minecraft.stats.StatType;
import com.google.common.collect.Maps;
import it.unimi.dsi.fastutil.objects.Object2BooleanOpenHashMap;
import com.google.common.collect.ImmutableList;
import com.mojang.datafixers.util.Either;
import java.util.function.Predicate;
import java.util.function.Function;
import net.minecraft.advancements.CriterionProgress;
import net.minecraft.advancements.AdvancementProgress;
import com.mojang.datafixers.util.Function7;
import com.mojang.datafixers.kinds.Applicative;
import com.mojang.serialization.Codec;
import it.unimi.dsi.fastutil.objects.Object2BooleanMaps;
import net.minecraft.util.ExtraCodecs;
import com.mojang.datafixers.kinds.App;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.advancements.AdvancementHolder;
import net.minecraft.server.ServerAdvancementManager;
import net.minecraft.server.PlayerAdvancements;
import it.unimi.dsi.fastutil.objects.ObjectIterator;
import net.minecraft.stats.ServerRecipeBook;
import java.util.Iterator;
import net.minecraft.stats.StatsCounter;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.level.Level;
import net.minecraft.world.entity.projectile.ProjectileUtil;
import net.minecraft.world.phys.AABB;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.phys.Vec3;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import com.mojang.serialization.MapCodec;
import java.util.Optional;
import net.minecraft.resources.Identifier;
import java.util.Map;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.resources.ResourceKey;
import it.unimi.dsi.fastutil.objects.Object2BooleanMap;
import java.util.List;

record PlayerPredicate(MinMaxBounds.Ints level, GameTypePredicate gameType, List<StatMatcher<?>> stats, Object2BooleanMap<ResourceKey<Recipe<?>>> recipes, Map<Identifier, AdvancementPredicate> advancements, Optional<EntityPredicate> lookingAt, Optional<InputPredicate> input) implements EntitySubPredicate {
    public static final int LOOKING_AT_RANGE = 100;
    public static final MapCodec<PlayerPredicate> CODEC;
    
    @Override
    public boolean matches(final Entity entity, final ServerLevel level, final Vec3 position) {
        if (!(entity instanceof ServerPlayer)) {
            return false;
        }
        final ServerPlayer serverPlayer = (ServerPlayer)entity;
        if (!this.level.matches(serverPlayer.experienceLevel)) {
            return false;
        }
        if (!this.gameType.matches(serverPlayer.gameMode())) {
            return false;
        }
        final StatsCounter stats = serverPlayer.getStats();
        for (final StatMatcher<?> statMatcher : this.stats) {
            if (!statMatcher.matches(stats)) {
                return false;
            }
        }
        final ServerRecipeBook recipeBook = serverPlayer.getRecipeBook();
        for (final Object2BooleanMap.Entry<ResourceKey<Recipe<?>>> entry : this.recipes.object2BooleanEntrySet()) {
            if (recipeBook.contains(entry.getKey()) != entry.getBooleanValue()) {
                return false;
            }
        }
        if (!this.advancements.isEmpty()) {
            final PlayerAdvancements advancements = serverPlayer.getAdvancements();
            final ServerAdvancementManager advancements2 = serverPlayer.level().getServer().getAdvancements();
            for (final Map.Entry<Identifier, AdvancementPredicate> entry2 : this.advancements.entrySet()) {
                final AdvancementHolder advancementHolder = advancements2.get(entry2.getKey());
                if (advancementHolder == null || !entry2.getValue().test(advancements.getOrStartProgress(advancementHolder))) {
                    return false;
                }
            }
        }
        if (this.lookingAt.isPresent()) {
            final Vec3 eyePosition = serverPlayer.getEyePosition();
            final Vec3 viewVector = serverPlayer.getViewVector(1.0f);
            final Vec3 vec3 = eyePosition.add(viewVector.x * 100.0, viewVector.y * 100.0, viewVector.z * 100.0);
            final Entity entity2;
            final EntityHitResult entityHitResult = ProjectileUtil.getEntityHitResult(serverPlayer.level(), serverPlayer, eyePosition, vec3, new AABB(eyePosition, vec3).inflate(1.0), entity2 -> !entity2.isSpectator(), 0.0f);
            if (entityHitResult == null || entityHitResult.getType() != HitResult.Type.ENTITY) {
                return false;
            }
            entity2 = entityHitResult.getEntity();
            if (!this.lookingAt.get().matches(serverPlayer, entity2) || !serverPlayer.hasLineOfSight(entity2)) {
                return false;
            }
        }
        return !this.input.isPresent() || this.input.get().matches(serverPlayer.getLastClientInput());
    }
    
    @Override
    public MapCodec<PlayerPredicate> codec() {
        return EntitySubPredicates.PLAYER;
    }
    
    static {
        CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(MinMaxBounds.Ints.CODEC.optionalFieldOf("level", MinMaxBounds.Ints.ANY).forGetter(PlayerPredicate::level), GameTypePredicate.CODEC.optionalFieldOf("gamemode", GameTypePredicate.ANY).forGetter(PlayerPredicate::gameType), StatMatcher.CODEC.listOf().optionalFieldOf("stats", List.of()).forGetter(PlayerPredicate::stats), ExtraCodecs.object2BooleanMap(Recipe.KEY_CODEC).optionalFieldOf("recipes", Object2BooleanMaps.emptyMap()).forGetter(PlayerPredicate::recipes), Codec.unboundedMap(Identifier.CODEC, AdvancementPredicate.CODEC).optionalFieldOf("advancements", Map.of()).forGetter(PlayerPredicate::advancements), EntityPredicate.CODEC.optionalFieldOf("looking_at").forGetter(PlayerPredicate::lookingAt), InputPredicate.CODEC.optionalFieldOf("input").forGetter(PlayerPredicate::input)).apply(instance, PlayerPredicate::new));
    }
    
    record AdvancementCriterionsPredicate(Object2BooleanMap<String> criterions) implements AdvancementPredicate {
        public static final Codec<AdvancementCriterionsPredicate> CODEC;
        
        @Override
        public boolean test(final AdvancementProgress progress) {
            for (final Object2BooleanMap.Entry<String> entry : this.criterions.object2BooleanEntrySet()) {
                final CriterionProgress criterion = progress.getCriterion(entry.getKey());
                if (criterion == null || criterion.isDone() != entry.getBooleanValue()) {
                    return false;
                }
            }
            return true;
        }
        
        static {
            CODEC = ExtraCodecs.object2BooleanMap(Codec.STRING).xmap((Function<? super Object2BooleanMap<String>, ? extends AdvancementCriterionsPredicate>)AdvancementCriterionsPredicate::new, (Function<? super AdvancementCriterionsPredicate, ? extends Object2BooleanMap<String>>)AdvancementCriterionsPredicate::criterions);
        }
    }
    
    record AdvancementDonePredicate(boolean state) implements AdvancementPredicate {
        public static final Codec<AdvancementDonePredicate> CODEC;
        
        @Override
        public boolean test(final AdvancementProgress progress) {
            return progress.isDone() == this.state;
        }
        
        static {
            CODEC = Codec.BOOL.xmap((Function<? super Object, ? extends AdvancementDonePredicate>)AdvancementDonePredicate::new, (Function<? super AdvancementDonePredicate, ?>)AdvancementDonePredicate::state);
        }
    }
    
    interface AdvancementPredicate extends Predicate<AdvancementProgress>
    {
        public static final Codec<AdvancementPredicate> CODEC = Codec.either(AdvancementDonePredicate.CODEC, AdvancementCriterionsPredicate.CODEC).xmap((Function<? super Either<AdvancementDonePredicate, AdvancementCriterionsPredicate>, ? extends AdvancementPredicate>)Either::unwrap, advancementPredicate -> {
            if (advancementPredicate instanceof final AdvancementDonePredicate advancementDonePredicate) {
                return Either.left(advancementDonePredicate);
            }
            else if (advancementPredicate instanceof final AdvancementCriterionsPredicate advancementCriterionsPredicate) {
                return (Either<AdvancementDonePredicate, Object>)Either.right(advancementCriterionsPredicate);
            }
            else {
                throw new UnsupportedOperationException();
            }
        });
    }
    
    public static class Builder
    {
        private MinMaxBounds.Ints level;
        private GameTypePredicate gameType;
        private final ImmutableList.Builder<StatMatcher<?>> stats;
        private final Object2BooleanMap<ResourceKey<Recipe<?>>> recipes;
        private final Map<Identifier, AdvancementPredicate> advancements;
        private Optional<EntityPredicate> lookingAt;
        private Optional<InputPredicate> input;
        
        public Builder() {
            this.level = MinMaxBounds.Ints.ANY;
            this.gameType = GameTypePredicate.ANY;
            this.stats = ImmutableList.builder();
            this.recipes = new Object2BooleanOpenHashMap<ResourceKey<Recipe<?>>>();
            this.advancements = (Map<Identifier, AdvancementPredicate>)Maps.newHashMap();
            this.lookingAt = Optional.empty();
            this.input = Optional.empty();
        }
        
        public static Builder player() {
            return new Builder();
        }
        
        public Builder setLevel(final MinMaxBounds.Ints level) {
            this.level = level;
            return this;
        }
        
        public <T> Builder addStat(final StatType<T> type, final Holder.Reference<T> value, final MinMaxBounds.Ints range) {
            this.stats.add(new StatMatcher<Object>((StatType<Object>)type, (Holder<Object>)value, range));
            return this;
        }
        
        public Builder addRecipe(final ResourceKey<Recipe<?>> recipe, final boolean unlocked) {
            this.recipes.put(recipe, unlocked);
            return this;
        }
        
        public Builder setGameType(final GameTypePredicate gameType) {
            this.gameType = gameType;
            return this;
        }
        
        public Builder setLookingAt(final EntityPredicate.Builder lookingAt) {
            this.lookingAt = Optional.of(lookingAt.build());
            return this;
        }
        
        public Builder checkAdvancementDone(final Identifier advancement, final boolean done) {
            this.advancements.put(advancement, new AdvancementDonePredicate(done));
            return this;
        }
        
        public Builder checkAdvancementCriterions(final Identifier advancement, final Map<String, Boolean> criterions) {
            this.advancements.put(advancement, new AdvancementCriterionsPredicate(new Object2BooleanOpenHashMap<String>(criterions)));
            return this;
        }
        
        public Builder hasInput(final InputPredicate input) {
            this.input = Optional.of(input);
            return this;
        }
        
        public PlayerPredicate build() {
            return new PlayerPredicate(this.level, this.gameType, this.stats.build(), this.recipes, this.advancements, this.lookingAt, this.input);
        }
    }
    
    record StatMatcher<T>(StatType<T> type, Holder<T> value, MinMaxBounds.Ints range, Supplier<Stat<T>> stat) {
        public static final Codec<StatMatcher<?>> CODEC;
        
        public StatMatcher(final StatType<T> type, final Holder<T> value, final MinMaxBounds.Ints range) {
            this((StatType<Object>)type, (Holder<Object>)value, range, Suppliers.memoize(() -> type.get(value.value())));
        }
        
        private static <T> MapCodec<StatMatcher<T>> createTypedCodec(final StatType<T> statType) {
            return RecordCodecBuilder.mapCodec(instance -> instance.group(statType.getRegistry().holderByNameCodec().fieldOf("stat").forGetter(StatMatcher::value), MinMaxBounds.Ints.CODEC.optionalFieldOf("value", MinMaxBounds.Ints.ANY).forGetter(StatMatcher::range)).apply(instance, (holder, ints) -> new StatMatcher(statType, holder, ints)));
        }
        
        public boolean matches(final StatsCounter statsCounter) {
            return this.range.matches(statsCounter.getValue(this.stat.get()));
        }
        
        static {
            CODEC = BuiltInRegistries.STAT_TYPE.byNameCodec().dispatch((Function<? super StatMatcher<?>, ? extends StatType<?>>)StatMatcher::type, (Function<? super StatType<?>, ? extends MapCodec<? extends StatMatcher<?>>>)StatMatcher::createTypedCodec);
        }
    }
}
