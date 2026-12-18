/*
 * Decompiled with CFR 0.152.
 */
package org.bukkit.generator.structure;

import java.util.Collection;
import org.bukkit.generator.structure.Structure;
import org.bukkit.generator.structure.StructurePiece;
import org.bukkit.persistence.PersistentDataHolder;
import org.bukkit.util.BoundingBox;
import org.jetbrains.annotations.NotNull;

public interface GeneratedStructure
extends PersistentDataHolder {
    @NotNull
    public BoundingBox getBoundingBox();

    @NotNull
    public Structure getStructure();

    @NotNull
    public Collection<StructurePiece> getPieces();
}

