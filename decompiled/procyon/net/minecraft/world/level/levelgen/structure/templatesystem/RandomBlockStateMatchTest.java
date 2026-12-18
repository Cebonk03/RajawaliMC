// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.levelgen.structure.templatesystem;

import java.util.function.BiFunction;
import com.mojang.datafixers.kinds.Applicative;
import com.mojang.serialization.Codec;
import com.mojang.datafixers.kinds.App;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.state.BlockState;
import com.mojang.serialization.MapCodec;

public class RandomBlockStateMatchTest extends RuleTest
{
    public static final MapCodec<RandomBlockStateMatchTest> CODEC;
    private final BlockState blockState;
    private final float probability;
    
    public RandomBlockStateMatchTest(final BlockState blockState, final float probability) {
        this.blockState = blockState;
        this.probability = probability;
    }
    
    @Override
    public boolean test(final BlockState state, final RandomSource random) {
        return state == this.blockState && random.nextFloat() < this.probability;
    }
    
    @Override
    protected RuleTestType<?> getType() {
        return RuleTestType.RANDOM_BLOCKSTATE_TEST;
    }
    
    static {
        CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(BlockState.CODEC.fieldOf("block_state").forGetter(randomBlockStateMatchTest -> randomBlockStateMatchTest.blockState), Codec.FLOAT.fieldOf("probability").forGetter(randomBlockStateMatchTest -> randomBlockStateMatchTest.probability)).apply(instance, RandomBlockStateMatchTest::new));
    }
}
