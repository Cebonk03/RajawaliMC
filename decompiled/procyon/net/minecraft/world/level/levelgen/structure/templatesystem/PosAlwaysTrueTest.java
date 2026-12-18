// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.levelgen.structure.templatesystem;

import net.minecraft.util.RandomSource;
import net.minecraft.core.BlockPos;
import com.mojang.serialization.MapCodec;

public class PosAlwaysTrueTest extends PosRuleTest
{
    public static final MapCodec<PosAlwaysTrueTest> CODEC;
    public static final PosAlwaysTrueTest INSTANCE;
    
    private PosAlwaysTrueTest() {
    }
    
    @Override
    public boolean test(final BlockPos localPos, final BlockPos relativePos, final BlockPos structurePos, final RandomSource random) {
        return true;
    }
    
    @Override
    protected PosRuleTestType<?> getType() {
        return PosRuleTestType.ALWAYS_TRUE_TEST;
    }
    
    static {
        CODEC = MapCodec.unit(() -> PosAlwaysTrueTest.INSTANCE);
        INSTANCE = new PosAlwaysTrueTest();
    }
}
