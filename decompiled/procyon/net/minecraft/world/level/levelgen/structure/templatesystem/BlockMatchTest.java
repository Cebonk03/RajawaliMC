// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.levelgen.structure.templatesystem;

import java.util.function.Function;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.Block;
import com.mojang.serialization.MapCodec;

public class BlockMatchTest extends RuleTest
{
    public static final MapCodec<BlockMatchTest> CODEC;
    private final Block block;
    
    public BlockMatchTest(final Block block) {
        this.block = block;
    }
    
    @Override
    public boolean test(final BlockState state, final RandomSource random) {
        return state.is(this.block);
    }
    
    @Override
    protected RuleTestType<?> getType() {
        return RuleTestType.BLOCK_TEST;
    }
    
    static {
        CODEC = BuiltInRegistries.BLOCK.byNameCodec().fieldOf("block").xmap((Function<? super Object, ? extends BlockMatchTest>)BlockMatchTest::new, test -> test.block);
    }
}
