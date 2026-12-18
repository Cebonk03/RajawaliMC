// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.levelgen.structure.templatesystem;

import com.mojang.serialization.MapCodec;
import java.util.function.Function;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.state.BlockState;
import com.mojang.serialization.Codec;

public abstract class RuleTest
{
    public static final Codec<RuleTest> CODEC;
    
    public abstract boolean test(final BlockState p0, final RandomSource p1);
    
    protected abstract RuleTestType<?> getType();
    
    static {
        CODEC = BuiltInRegistries.RULE_TEST.byNameCodec().dispatch("predicate_type", (Function<? super RuleTest, ? extends RuleTestType<?>>)RuleTest::getType, (Function<? super RuleTestType<?>, ? extends MapCodec<? extends RuleTest>>)RuleTestType::codec);
    }
}
