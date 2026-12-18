// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.levelgen.blockpredicates;

import java.util.function.Function;
import com.mojang.datafixers.kinds.Applicative;
import com.mojang.datafixers.kinds.App;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.core.Vec3i;
import com.mojang.serialization.MapCodec;

public class InsideWorldBoundsPredicate implements BlockPredicate
{
    public static final MapCodec<InsideWorldBoundsPredicate> CODEC;
    private final Vec3i offset;
    
    public InsideWorldBoundsPredicate(final Vec3i offset) {
        this.offset = offset;
    }
    
    @Override
    public boolean test(final WorldGenLevel level, final BlockPos pos) {
        return !level.isOutsideBuildHeight(pos.offset(this.offset));
    }
    
    @Override
    public BlockPredicateType<?> type() {
        return BlockPredicateType.INSIDE_WORLD_BOUNDS;
    }
    
    static {
        CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(Vec3i.offsetCodec(16).optionalFieldOf("offset", BlockPos.ZERO).forGetter(insideWorldBoundsPredicate -> insideWorldBoundsPredicate.offset)).apply(instance, InsideWorldBoundsPredicate::new));
    }
}
