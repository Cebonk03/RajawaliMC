// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.levelgen.structure.templatesystem;

import java.util.function.Function;
import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceKey;
import net.minecraft.core.registries.Registries;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.Block;
import net.minecraft.tags.TagKey;
import com.mojang.serialization.MapCodec;

public class TagMatchTest extends RuleTest
{
    public static final MapCodec<TagMatchTest> CODEC;
    private final TagKey<Block> tag;
    
    public TagMatchTest(final TagKey<Block> tag) {
        this.tag = tag;
    }
    
    @Override
    public boolean test(final BlockState state, final RandomSource random) {
        return state.is(this.tag);
    }
    
    @Override
    protected RuleTestType<?> getType() {
        return RuleTestType.TAG_TEST;
    }
    
    static {
        CODEC = TagKey.codec((ResourceKey<? extends Registry<Object>>)Registries.BLOCK).fieldOf("tag").xmap((Function<? super TagKey<Object>, ? extends TagMatchTest>)TagMatchTest::new, tagMatchTest -> tagMatchTest.tag);
    }
}
