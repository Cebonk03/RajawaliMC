// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.storage.loot.predicates;

import com.mojang.datafixers.util.Function3;
import net.minecraft.core.Vec3i;
import com.mojang.serialization.Codec;
import java.util.function.BiFunction;
import com.mojang.datafixers.kinds.Applicative;
import com.mojang.datafixers.kinds.App;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.util.context.ContextKey;
import java.util.Set;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.level.storage.loot.LootContext;
import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.advancements.criterion.LocationPredicate;
import java.util.Optional;

record LocationCheck(Optional<LocationPredicate> predicate, BlockPos offset) implements LootItemCondition {
    private static final MapCodec<BlockPos> OFFSET_CODEC;
    public static final MapCodec<LocationCheck> CODEC;
    
    @Override
    public LootItemConditionType getType() {
        return LootItemConditions.LOCATION_CHECK;
    }
    
    @Override
    public boolean test(final LootContext context) {
        final Vec3 vec3 = context.getOptionalParameter(LootContextParams.ORIGIN);
        return vec3 != null && (this.predicate.isEmpty() || this.predicate.get().matches(context.getLevel(), vec3.x() + this.offset.getX(), vec3.y() + this.offset.getY(), vec3.z() + this.offset.getZ()));
    }
    
    @Override
    public Set<ContextKey<?>> getReferencedContextParams() {
        return (Set<ContextKey<?>>)Set.of(LootContextParams.ORIGIN);
    }
    
    public static Builder checkLocation(final LocationPredicate.Builder locationPredicateBuilder) {
        return () -> new LocationCheck(Optional.of(locationPredicateBuilder.build()), BlockPos.ZERO);
    }
    
    public static Builder checkLocation(final LocationPredicate.Builder locationPredicateBuilder, final BlockPos offset) {
        return () -> new LocationCheck(Optional.of(locationPredicateBuilder.build()), offset);
    }
    
    static {
        OFFSET_CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(Codec.INT.optionalFieldOf("offsetX", 0).forGetter(Vec3i::getX), Codec.INT.optionalFieldOf("offsetY", 0).forGetter(Vec3i::getY), Codec.INT.optionalFieldOf("offsetZ", 0).forGetter(Vec3i::getZ)).apply(instance, BlockPos::new));
        CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(LocationPredicate.CODEC.optionalFieldOf("predicate").forGetter(LocationCheck::predicate), LocationCheck.OFFSET_CODEC.forGetter(LocationCheck::offset)).apply(instance, LocationCheck::new));
    }
}
