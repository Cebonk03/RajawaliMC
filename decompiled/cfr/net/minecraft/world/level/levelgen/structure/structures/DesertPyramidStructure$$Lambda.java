/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.world.level.levelgen.structure.structures;

import net.minecraft.world.level.levelgen.WorldgenRandom;
import net.minecraft.world.level.levelgen.structure.SinglePieceStructure;
import net.minecraft.world.level.levelgen.structure.StructurePiece;
import net.minecraft.world.level.levelgen.structure.structures.DesertPyramidPiece;

final class DesertPyramidStructure$$Lambda
implements SinglePieceStructure.PieceConstructor {
    private static transient /* synthetic */ String ARWdGncIGi = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private DesertPyramidStructure$$Lambda() {
    }

    @Override
    public StructurePiece construct(WorldgenRandom worldgenRandom, int n, int n2) {
        return new DesertPyramidPiece(worldgenRandom, n, n2);
    }
}

