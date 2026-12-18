/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.server.packs.repository;

import java.nio.file.Path;
import java.util.function.BiConsumer;
import java.util.function.Consumer;
import net.minecraft.server.packs.repository.FolderRepositorySource;
import net.minecraft.server.packs.repository.Pack;

final class FolderRepositorySource$$Lambda
implements BiConsumer {
    private final FolderRepositorySource arg$1;
    private final Consumer arg$2;
    private static transient /* synthetic */ String GWBZOQMCqg = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private FolderRepositorySource$$Lambda(FolderRepositorySource folderRepositorySource, Consumer consumer) {
        this.arg$1 = folderRepositorySource;
        this.arg$2 = consumer;
    }

    public void accept(Object object, Object object2) {
        this.arg$1.lambda$loadPacks$0(this.arg$2, (Path)object, (Pack.ResourcesSupplier)object2);
    }
}

