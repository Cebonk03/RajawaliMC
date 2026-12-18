/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.server.packs;

import java.nio.file.Path;
import java.util.function.Consumer;
import net.minecraft.server.packs.PackResources;
import net.minecraft.server.packs.PathPackResources;

final class PathPackResources$$Lambda
implements Consumer {
    private final Path arg$1;
    private final String arg$2;
    private final PackResources.ResourceOutput arg$3;
    private static transient /* synthetic */ String eFabhnpCOE = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private PathPackResources$$Lambda(Path path, String string, PackResources.ResourceOutput resourceOutput) {
        this.arg$1 = path;
        this.arg$2 = string;
        this.arg$3 = resourceOutput;
    }

    public void accept(Object object) {
        PathPackResources.lambda$listPath$4(this.arg$1, this.arg$2, this.arg$3, (Path)object);
    }
}

