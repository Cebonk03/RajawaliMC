// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.levelgen.structure.templatesystem;

import java.util.function.Function;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.state.BlockState;
import com.mojang.serialization.MapCodec;

public class BlockStateMatchTest extends RuleTest
{
    public static final MapCodec<BlockStateMatchTest> CODEC;
    private final BlockState blockState;
    
    public BlockStateMatchTest(final BlockState blockState) {
        this.blockState = blockState;
    }
    
    @Override
    public boolean test(final BlockState state, final RandomSource random) {
        return state == this.blockState;
    }
    
    @Override
    protected RuleTestType<?> getType() {
        return RuleTestType.BLOCKSTATE_TEST;
    }
    
    static {
        CODEC = BlockState.CODEC.fieldOf("block_state").xmap((Function<? super BlockState, ? extends BlockStateMatchTest>)BlockStateMatchTest::new, blockStateMatchTest -> blockStateMatchTest.blockState);
    }
}
