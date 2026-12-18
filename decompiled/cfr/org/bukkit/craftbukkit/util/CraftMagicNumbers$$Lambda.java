/*
 * Decompiled with CFR 0.152.
 */
package org.bukkit.craftbukkit.util;

import java.util.function.Consumer;
import net.minecraft.world.level.block.Block;
import org.bukkit.Material;
import org.bukkit.craftbukkit.util.CraftMagicNumbers;

final class CraftMagicNumbers$$Lambda
implements Consumer {
    private final Material arg$1;
    private static transient /* synthetic */ String blmmrrGEPM = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private CraftMagicNumbers$$Lambda(Material material) {
        this.arg$1 = material;
    }

    public void accept(Object object) {
        CraftMagicNumbers.lambda$static$1(this.arg$1, (Block)object);
    }
}

