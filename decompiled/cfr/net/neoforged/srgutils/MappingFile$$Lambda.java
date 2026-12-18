/*
 * Decompiled with CFR 0.152.
 */
package net.neoforged.srgutils;

import java.util.function.Consumer;
import net.neoforged.srgutils.MappingFile;
import net.neoforged.srgutils.NamedMappingFile;

final class MappingFile$$Lambda
implements Consumer {
    private final MappingFile.Cls.Method arg$1;
    private final int arg$2;
    private final int arg$3;
    private static transient /* synthetic */ String ivbRKZhaqE = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private MappingFile$$Lambda(MappingFile.Cls.Method method, int n, int n2) {
        this.arg$1 = method;
        this.arg$2 = n;
        this.arg$3 = n2;
    }

    public void accept(Object object) {
        MappingFile.lambda$null$2(this.arg$1, this.arg$2, this.arg$3, (NamedMappingFile.Cls.Method.Parameter)object);
    }
}

