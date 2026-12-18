/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.world.level.biome;

import net.minecraft.world.level.biome.Climate;

final class Climate$ParameterList$$Lambda
implements Climate.DistanceMetric {
    private static transient /* synthetic */ String qYlRRUSogn = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private Climate$ParameterList$$Lambda() {
    }

    public long distance(Climate.RTree.Node node, long[] lArray) {
        return node.distance(lArray);
    }
}

