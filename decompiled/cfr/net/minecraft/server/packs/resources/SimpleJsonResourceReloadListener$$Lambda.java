/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.server.packs.resources;

import com.mojang.serialization.DataResult;
import java.util.function.Consumer;
import net.minecraft.resources.Identifier;
import net.minecraft.server.packs.resources.SimpleJsonResourceReloadListener;

final class SimpleJsonResourceReloadListener$$Lambda
implements Consumer {
    private final Identifier arg$1;
    private final Identifier arg$2;
    private static transient /* synthetic */ String OUGqjrSEjF = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private SimpleJsonResourceReloadListener$$Lambda(Identifier identifier, Identifier identifier2) {
        this.arg$1 = identifier;
        this.arg$2 = identifier2;
    }

    public void accept(Object object) {
        SimpleJsonResourceReloadListener.lambda$scanDirectory$1(this.arg$1, this.arg$2, (DataResult.Error)object);
    }
}

