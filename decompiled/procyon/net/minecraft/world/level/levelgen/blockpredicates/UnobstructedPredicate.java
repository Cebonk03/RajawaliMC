// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.levelgen.blockpredicates;

import java.util.function.Function;
import com.mojang.datafixers.kinds.Applicative;
import com.mojang.datafixers.kinds.App;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.WorldGenLevel;
import com.mojang.serialization.MapCodec;
import net.minecraft.core.Vec3i;

record UnobstructedPredicate(Vec3i offset) implements BlockPredicate {
    public static MapCodec<UnobstructedPredicate> CODEC;
    
    @Override
    public BlockPredicateType<?> type() {
        return BlockPredicateType.UNOBSTRUCTED;
    }
    
    @Override
    public boolean test(final WorldGenLevel level, final BlockPos pos) {
        return level.isUnobstructed(null, Shapes.block().move(pos));
    }
    
    static {
        UnobstructedPredicate.CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(Vec3i.CODEC.optionalFieldOf("offset", Vec3i.ZERO).forGetter(UnobstructedPredicate::offset)).apply(instance, UnobstructedPredicate::new));
    }
}
