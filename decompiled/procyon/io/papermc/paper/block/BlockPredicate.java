// 
// Decompiled by Procyon v0.6.0
// 

package io.papermc.paper.block;

import org.jetbrains.annotations.Contract;
import org.bukkit.block.BlockType;
import io.papermc.paper.registry.set.RegistryKeySet;
import org.jetbrains.annotations.ApiStatus;
import org.jspecify.annotations.NullMarked;

@NullMarked
@ApiStatus.Experimental
@ApiStatus.NonExtendable
public interface BlockPredicate
{
    default Builder predicate() {
        class BuilderImpl implements Builder
        {
            private RegistryKeySet<BlockType> blocks;
            
            @Override
            public Builder blocks(final RegistryKeySet<BlockType> blocks) {
                this.blocks = blocks;
                return this;
            }
            
            @Override
            public BlockPredicate build() {
                return new BlockPredicateImpl(this.blocks);
            }
        }
        
        record BlockPredicateImpl(RegistryKeySet<BlockType> blocks) implements BlockPredicate {}
        
        return new BuilderImpl();
    }
    
    RegistryKeySet<BlockType> blocks();
    
    @ApiStatus.Experimental
    @ApiStatus.NonExtendable
    public interface Builder
    {
        @Contract(value = "_ -> this", mutates = "this")
        Builder blocks(final RegistryKeySet<BlockType> p0);
        
        BlockPredicate build();
    }
}
