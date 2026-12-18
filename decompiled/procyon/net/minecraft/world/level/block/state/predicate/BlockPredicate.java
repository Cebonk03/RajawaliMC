// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.block.state.predicate;

import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import java.util.function.Predicate;

public class BlockPredicate implements Predicate<BlockState>
{
    private final Block block;
    
    public BlockPredicate(final Block block) {
        this.block = block;
    }
    
    public static BlockPredicate forBlock(final Block block) {
        return new BlockPredicate(block);
    }
    
    @Override
    public boolean test(final BlockState state) {
        return state != null && state.is(this.block);
    }
}
