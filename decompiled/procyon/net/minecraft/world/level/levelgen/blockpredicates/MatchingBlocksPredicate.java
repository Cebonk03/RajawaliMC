// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.levelgen.blockpredicates;

import com.mojang.datafixers.kinds.Applicative;
import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceKey;
import net.minecraft.core.RegistryCodecs;
import net.minecraft.core.registries.Registries;
import com.mojang.datafixers.kinds.App;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.core.Vec3i;
import com.mojang.serialization.MapCodec;
import net.minecraft.world.level.block.Block;
import net.minecraft.core.HolderSet;

class MatchingBlocksPredicate extends StateTestingPredicate
{
    private final HolderSet<Block> blocks;
    public static final MapCodec<MatchingBlocksPredicate> CODEC;
    
    public MatchingBlocksPredicate(final Vec3i offset, final HolderSet<Block> blocks) {
        super(offset);
        this.blocks = blocks;
    }
    
    @Override
    protected boolean test(final BlockState state) {
        return state.is(this.blocks);
    }
    
    @Override
    public BlockPredicateType<?> type() {
        return BlockPredicateType.MATCHING_BLOCKS;
    }
    
    static {
        CODEC = RecordCodecBuilder.mapCodec(instance -> StateTestingPredicate.stateTestingCodec((RecordCodecBuilder.Instance<StateTestingPredicate>)instance).and((App<RecordCodecBuilder.Mu<StateTestingPredicate>, HolderSet<Object>>)RegistryCodecs.homogeneousList((ResourceKey<? extends Registry<Object>>)Registries.BLOCK).fieldOf("blocks").forGetter(matchingBlocksPredicate -> matchingBlocksPredicate.blocks)).apply(instance, MatchingBlocksPredicate::new));
    }
}
