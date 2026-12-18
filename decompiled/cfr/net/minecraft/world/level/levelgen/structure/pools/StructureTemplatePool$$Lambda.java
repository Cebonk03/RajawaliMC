/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.world.level.levelgen.structure.pools;

import java.util.function.Consumer;
import net.minecraft.resources.RegistryFileCodec;
import org.apache.commons.lang3.mutable.MutableObject;

final class StructureTemplatePool$$Lambda
implements Consumer {
    private final MutableObject arg$1;
    private static transient /* synthetic */ String AICFcYTDfe = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private StructureTemplatePool$$Lambda(MutableObject mutableObject) {
        this.arg$1 = mutableObject;
    }

    public void accept(Object object) {
        this.arg$1.setValue((RegistryFileCodec)object);
    }
}

