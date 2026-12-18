/*
 * Decompiled with CFR 0.152.
 */
package org.bukkit.craftbukkit.generator.structure;

import net.minecraft.world.level.levelgen.structure.StructurePiece;
import org.bukkit.util.BoundingBox;

public class CraftStructurePiece
implements org.bukkit.generator.structure.StructurePiece {
    private final StructurePiece handle;
    private static transient /* synthetic */ String nvBzVqbcTk = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    public CraftStructurePiece(StructurePiece handle) {
        this.handle = handle;
    }

    @Override
    public BoundingBox getBoundingBox() {
        net.minecraft.world.level.levelgen.structure.BoundingBox box = this.handle.getBoundingBox();
        return new BoundingBox(box.minX(), box.minY(), box.minZ(), box.maxX(), box.maxY(), box.maxZ());
    }
}

