/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.world.level.chunk;

import java.util.List;
import net.minecraft.world.level.chunk.HashMapPalette;
import net.minecraft.world.level.chunk.Palette;

final class Strategy$$Lambda
implements Palette.Factory {
    private static transient /* synthetic */ String TzpwHfCnCV = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private Strategy$$Lambda() {
    }

    public Palette create(int n, List list) {
        return HashMapPalette.create(n, list);
    }
}

