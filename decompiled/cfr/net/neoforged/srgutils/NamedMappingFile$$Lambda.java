/*
 * Decompiled with CFR 0.152.
 */
package net.neoforged.srgutils;

import java.util.function.Function;
import net.neoforged.srgutils.NamedMappingFile;

final class NamedMappingFile$$Lambda
implements Function {
    private final NamedMappingFile arg$1;
    private final String arg$2;
    private final String arg$3;
    private static transient /* synthetic */ String GDOYWkYTZW = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private NamedMappingFile$$Lambda(NamedMappingFile namedMappingFile, String string, String string2) {
        this.arg$1 = namedMappingFile;
        this.arg$2 = string;
        this.arg$3 = string2;
    }

    public Object apply(Object object) {
        return this.arg$1.lambda$getMap$0(this.arg$2, this.arg$3, (String)object);
    }
}

