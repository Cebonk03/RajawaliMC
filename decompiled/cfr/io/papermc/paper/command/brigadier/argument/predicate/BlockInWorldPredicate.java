/*
 * Decompiled with CFR 0.152.
 */
package io.papermc.paper.command.brigadier.argument.predicate;

import org.bukkit.block.Block;
import org.jetbrains.annotations.ApiStatus;

@ApiStatus.Experimental
@ApiStatus.NonExtendable
public interface BlockInWorldPredicate {
    default public Result testBlock(Block block) {
        return this.testBlock(block, true);
    }

    public Result testBlock(Block var1, boolean var2);

    public static enum Result {
        TRUE,
        FALSE,
        UNLOADED_CHUNK;


        public boolean asBoolean() {
            return this == TRUE;
        }
    }
}

