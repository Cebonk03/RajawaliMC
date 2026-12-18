/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.world.level.storage;

import it.unimi.dsi.fastutil.io.FastByteArrayOutputStream;
import java.nio.file.Path;
import net.minecraft.world.level.storage.LevelStorageSource;

final class LevelStorageSource$LevelStorageAccess$$Lambda
implements Runnable {
    private final LevelStorageSource.LevelStorageAccess arg$1;
    private final Path arg$2;
    private final FastByteArrayOutputStream arg$3;
    private static transient /* synthetic */ String TahtytOwkM = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private LevelStorageSource$LevelStorageAccess$$Lambda(LevelStorageSource.LevelStorageAccess levelStorageAccess, Path path, FastByteArrayOutputStream fastByteArrayOutputStream) {
        this.arg$1 = levelStorageAccess;
        this.arg$2 = path;
        this.arg$3 = fastByteArrayOutputStream;
    }

    @Override
    public void run() {
        this.arg$1.lambda$saveLevelData$0(this.arg$2, this.arg$3);
    }
}

