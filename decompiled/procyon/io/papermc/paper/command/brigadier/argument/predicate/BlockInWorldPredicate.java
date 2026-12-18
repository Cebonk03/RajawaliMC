// 
// Decompiled by Procyon v0.6.0
// 

package io.papermc.paper.command.brigadier.argument.predicate;

import org.bukkit.block.Block;
import org.jetbrains.annotations.ApiStatus;

@ApiStatus.Experimental
@ApiStatus.NonExtendable
public interface BlockInWorldPredicate
{
    default Result testBlock(final Block block) {
        return this.testBlock(block, true);
    }
    
    Result testBlock(final Block p0, final boolean p1);
    
    public enum Result
    {
        TRUE, 
        FALSE, 
        UNLOADED_CHUNK;
        
        public boolean asBoolean() {
            return this == Result.TRUE;
        }
    }
}
