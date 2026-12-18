/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.world.level.storage;

import java.util.Map;
import net.minecraft.world.level.storage.DimensionDataStorage;

final class DimensionDataStorage$$Lambda
implements Runnable {
    private final DimensionDataStorage arg$1;
    private final Map.Entry arg$2;
    private static transient /* synthetic */ String ehmRqxZNHV = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private DimensionDataStorage$$Lambda(DimensionDataStorage dimensionDataStorage, Map.Entry entry) {
        this.arg$1 = dimensionDataStorage;
        this.arg$2 = entry;
    }

    @Override
    public void run() {
        this.arg$1.lambda$scheduleSave$7(this.arg$2);
    }
}

