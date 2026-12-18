// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.levelgen.structure.templatesystem;

import com.mojang.datafixers.util.Function5;
import com.mojang.datafixers.kinds.Applicative;
import com.mojang.serialization.Codec;
import com.mojang.datafixers.kinds.App;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import com.mojang.serialization.MapCodec;

public class AxisAlignedLinearPosTest extends PosRuleTest
{
    public static final MapCodec<AxisAlignedLinearPosTest> CODEC;
    private final float minChance;
    private final float maxChance;
    private final int minDist;
    private final int maxDist;
    private final Direction.Axis axis;
    
    public AxisAlignedLinearPosTest(final float minChance, final float maxChance, final int minDist, final int maxDist, final Direction.Axis axis) {
        if (minDist >= maxDist) {
            throw new IllegalArgumentException("Invalid range: [" + minDist + "," + maxDist);
        }
        this.minChance = minChance;
        this.maxChance = maxChance;
        this.minDist = minDist;
        this.maxDist = maxDist;
        this.axis = axis;
    }
    
    @Override
    public boolean test(final BlockPos localPos, final BlockPos relativePos, final BlockPos structurePos, final RandomSource random) {
        final Direction direction = Direction.get(Direction.AxisDirection.POSITIVE, this.axis);
        final float f = (float)Math.abs((relativePos.getX() - structurePos.getX()) * direction.getStepX());
        final float f2 = (float)Math.abs((relativePos.getY() - structurePos.getY()) * direction.getStepY());
        final float f3 = (float)Math.abs((relativePos.getZ() - structurePos.getZ()) * direction.getStepZ());
        final int i = (int)(f + f2 + f3);
        final float randomFloat = random.nextFloat();
        return randomFloat <= Mth.clampedLerp(Mth.inverseLerp((float)i, (float)this.minDist, (float)this.maxDist), this.minChance, this.maxChance);
    }
    
    @Override
    protected PosRuleTestType<?> getType() {
        return PosRuleTestType.AXIS_ALIGNED_LINEAR_POS_TEST;
    }
    
    static {
        CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(Codec.FLOAT.fieldOf("min_chance").orElse(0.0f).forGetter(axisAlignedLinearPosTest -> axisAlignedLinearPosTest.minChance), Codec.FLOAT.fieldOf("max_chance").orElse(0.0f).forGetter(axisAlignedLinearPosTest -> axisAlignedLinearPosTest.maxChance), Codec.INT.fieldOf("min_dist").orElse(0).forGetter(axisAlignedLinearPosTest -> axisAlignedLinearPosTest.minDist), Codec.INT.fieldOf("max_dist").orElse(0).forGetter(axisAlignedLinearPosTest -> axisAlignedLinearPosTest.maxDist), Direction.Axis.CODEC.fieldOf("axis").orElse(Direction.Axis.Y).forGetter(axisAlignedLinearPosTest -> axisAlignedLinearPosTest.axis)).apply(instance, AxisAlignedLinearPosTest::new));
    }
}
