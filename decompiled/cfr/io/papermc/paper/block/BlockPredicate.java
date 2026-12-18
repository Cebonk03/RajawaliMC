/*
 * Decompiled with CFR 0.152.
 */
package io.papermc.paper.block;

import io.papermc.paper.registry.set.RegistryKeySet;
import org.bukkit.block.BlockType;
import org.jetbrains.annotations.ApiStatus;
import org.jetbrains.annotations.Contract;
import org.jspecify.annotations.NullMarked;
import org.jspecify.annotations.Nullable;

@NullMarked
@ApiStatus.Experimental
@ApiStatus.NonExtendable
public interface BlockPredicate {
    public static Builder predicate() {
        class BuilderImpl
        implements Builder {
            private @Nullable RegistryKeySet<BlockType> blocks;
            private static transient /* synthetic */ String UGRodSMgcg = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

            BuilderImpl() {
            }

            @Override
            public Builder blocks(@Nullable RegistryKeySet<BlockType> blocks) {
                this.blocks = blocks;
                return this;
            }

            @Override
            public BlockPredicate build() {
                record BlockPredicateImpl(@Nullable RegistryKeySet<BlockType> blocks) implements BlockPredicate
                {
                    private static transient /* synthetic */ String DviixeyRPu = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";
                }
                return new BlockPredicateImpl(this.blocks);
            }
        }
        return new BuilderImpl();
    }

    public @Nullable RegistryKeySet<BlockType> blocks();

    @ApiStatus.Experimental
    @ApiStatus.NonExtendable
    public static interface Builder {
        @Contract(value="_ -> this", mutates="this")
        public Builder blocks(@Nullable RegistryKeySet<BlockType> var1);

        public BlockPredicate build();
    }
}

