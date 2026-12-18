// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.levelgen.structure.templatesystem;

import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.state.BlockState;
import com.mojang.serialization.MapCodec;

public class AlwaysTrueTest extends RuleTest
{
    public static final MapCodec<AlwaysTrueTest> CODEC;
    public static final AlwaysTrueTest INSTANCE;
    
    private AlwaysTrueTest() {
    }
    
    @Override
    public boolean test(final BlockState state, final RandomSource random) {
        return true;
    }
    
    @Override
    protected RuleTestType<?> getType() {
        return RuleTestType.ALWAYS_TRUE_TEST;
    }
    
    static {
        CODEC = MapCodec.unit(() -> AlwaysTrueTest.INSTANCE);
        INSTANCE = new AlwaysTrueTest();
    }
}
