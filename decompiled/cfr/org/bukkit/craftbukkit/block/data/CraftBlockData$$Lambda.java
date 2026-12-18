/*
 * Decompiled with CFR 0.152.
 */
package org.bukkit.craftbukkit.block.data;

import java.util.function.Consumer;
import net.minecraft.world.level.block.state.BlockState;
import org.bukkit.craftbukkit.block.data.CraftBlockData;

final class CraftBlockData$$Lambda
implements Consumer {
    private static transient /* synthetic */ String PKnvAZlulA = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private CraftBlockData$$Lambda() {
    }

    public void accept(Object object) {
        CraftBlockData.lambda$reloadCache$1((BlockState)object);
    }
}

