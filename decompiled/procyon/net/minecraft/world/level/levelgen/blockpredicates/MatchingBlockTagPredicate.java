// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.levelgen.blockpredicates;

import com.mojang.datafixers.kinds.Applicative;
import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceKey;
import net.minecraft.core.registries.Registries;
import com.mojang.datafixers.kinds.App;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.core.Vec3i;
import com.mojang.serialization.MapCodec;
import net.minecraft.world.level.block.Block;
import net.minecraft.tags.TagKey;

public class MatchingBlockTagPredicate extends StateTestingPredicate
{
    final TagKey<Block> tag;
    public static final MapCodec<MatchingBlockTagPredicate> CODEC;
    
    protected MatchingBlockTagPredicate(final Vec3i offset, final TagKey<Block> tag) {
        super(offset);
        this.tag = tag;
    }
    
    @Override
    protected boolean test(final BlockState state) {
        return state.is(this.tag);
    }
    
    @Override
    public BlockPredicateType<?> type() {
        return BlockPredicateType.MATCHING_BLOCK_TAG;
    }
    
    static {
        CODEC = RecordCodecBuilder.mapCodec(instance -> StateTestingPredicate.stateTestingCodec((RecordCodecBuilder.Instance<StateTestingPredicate>)instance).and((App<RecordCodecBuilder.Mu<StateTestingPredicate>, TagKey<Object>>)TagKey.codec((ResourceKey<? extends Registry<Object>>)Registries.BLOCK).fieldOf("tag").forGetter(matchingBlockTagPredicate -> matchingBlockTagPredicate.tag)).apply(instance, MatchingBlockTagPredicate::new));
    }
}
