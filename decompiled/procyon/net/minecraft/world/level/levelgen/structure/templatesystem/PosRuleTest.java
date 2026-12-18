// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.levelgen.structure.templatesystem;

import com.mojang.serialization.MapCodec;
import java.util.function.Function;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.util.RandomSource;
import net.minecraft.core.BlockPos;
import com.mojang.serialization.Codec;

public abstract class PosRuleTest
{
    public static final Codec<PosRuleTest> CODEC;
    
    public abstract boolean test(final BlockPos p0, final BlockPos p1, final BlockPos p2, final RandomSource p3);
    
    protected abstract PosRuleTestType<?> getType();
    
    static {
        CODEC = BuiltInRegistries.POS_RULE_TEST.byNameCodec().dispatch("predicate_type", (Function<? super PosRuleTest, ? extends PosRuleTestType<?>>)PosRuleTest::getType, (Function<? super PosRuleTestType<?>, ? extends MapCodec<? extends PosRuleTest>>)PosRuleTestType::codec);
    }
}
