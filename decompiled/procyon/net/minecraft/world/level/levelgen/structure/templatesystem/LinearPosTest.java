// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.levelgen.structure.templatesystem;

import com.mojang.datafixers.util.Function4;
import com.mojang.datafixers.kinds.Applicative;
import com.mojang.serialization.Codec;
import com.mojang.datafixers.kinds.App;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.util.Mth;
import net.minecraft.core.Vec3i;
import net.minecraft.util.RandomSource;
import net.minecraft.core.BlockPos;
import com.mojang.serialization.MapCodec;

public class LinearPosTest extends PosRuleTest
{
    public static final MapCodec<LinearPosTest> CODEC;
    private final float minChance;
    private final float maxChance;
    private final int minDist;
    private final int maxDist;
    
    public LinearPosTest(final float minChance, final float maxChance, final int minDist, final int maxDist) {
        if (minDist >= maxDist) {
            throw new IllegalArgumentException("Invalid range: [" + minDist + "," + maxDist);
        }
        this.minChance = minChance;
        this.maxChance = maxChance;
        this.minDist = minDist;
        this.maxDist = maxDist;
    }
    
    @Override
    public boolean test(final BlockPos localPos, final BlockPos relativePos, final BlockPos structurePos, final RandomSource random) {
        final int i = relativePos.distManhattan(structurePos);
        final float randomFloat = random.nextFloat();
        return randomFloat <= Mth.clampedLerp(Mth.inverseLerp((float)i, (float)this.minDist, (float)this.maxDist), this.minChance, this.maxChance);
    }
    
    @Override
    protected PosRuleTestType<?> getType() {
        return PosRuleTestType.LINEAR_POS_TEST;
    }
    
    static {
        CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(Codec.FLOAT.fieldOf("min_chance").orElse(0.0f).forGetter(linearPosTest -> linearPosTest.minChance), Codec.FLOAT.fieldOf("max_chance").orElse(0.0f).forGetter(linearPosTest -> linearPosTest.maxChance), Codec.INT.fieldOf("min_dist").orElse(0).forGetter(linearPosTest -> linearPosTest.minDist), Codec.INT.fieldOf("max_dist").orElse(0).forGetter(linearPosTest -> linearPosTest.maxDist)).apply(instance, LinearPosTest::new));
    }
}
