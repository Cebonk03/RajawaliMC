/*
 * Decompiled with CFR 0.152.
 */
package org.bukkit.craftbukkit.generator.structure;

import com.google.common.collect.ImmutableList;
import java.util.Collection;
import java.util.List;
import net.minecraft.world.level.levelgen.structure.StructurePiece;
import net.minecraft.world.level.levelgen.structure.StructureStart;
import org.bukkit.craftbukkit.generator.structure.CraftStructure;
import org.bukkit.craftbukkit.generator.structure.CraftStructurePiece;
import org.bukkit.generator.structure.GeneratedStructure;
import org.bukkit.generator.structure.Structure;
import org.bukkit.persistence.PersistentDataContainer;
import org.bukkit.util.BoundingBox;

public class CraftGeneratedStructure
implements GeneratedStructure {
    private final StructureStart handle;
    private List<org.bukkit.generator.structure.StructurePiece> pieces;
    private static transient /* synthetic */ String yAYURfbvzJ = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    public CraftGeneratedStructure(StructureStart handle) {
        this.handle = handle;
    }

    @Override
    public BoundingBox getBoundingBox() {
        net.minecraft.world.level.levelgen.structure.BoundingBox box = this.handle.getBoundingBox();
        return new BoundingBox(box.minX(), box.minY(), box.minZ(), box.maxX(), box.maxY(), box.maxZ());
    }

    @Override
    public Structure getStructure() {
        return CraftStructure.minecraftToBukkit(this.handle.getStructure());
    }

    @Override
    public Collection<org.bukkit.generator.structure.StructurePiece> getPieces() {
        if (this.pieces == null) {
            ImmutableList.Builder builder = ImmutableList.builderWithExpectedSize(this.handle.getPieces().size());
            for (StructurePiece piece : this.handle.getPieces()) {
                builder.add(new CraftStructurePiece(piece));
            }
            this.pieces = builder.build();
        }
        return this.pieces;
    }

    @Override
    public PersistentDataContainer getPersistentDataContainer() {
        return this.handle.persistentDataContainer;
    }
}

