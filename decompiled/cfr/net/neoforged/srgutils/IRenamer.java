/*
 * Decompiled with CFR 0.152.
 */
package net.neoforged.srgutils;

import net.neoforged.srgutils.IMappingFile;

public interface IRenamer {
    default public String rename(IMappingFile.IPackage value) {
        return value.getMapped();
    }

    default public String rename(IMappingFile.IClass value) {
        return value.getMapped();
    }

    default public String rename(IMappingFile.IField value) {
        return value.getMapped();
    }

    default public String rename(IMappingFile.IMethod value) {
        return value.getMapped();
    }

    default public String rename(IMappingFile.IParameter value) {
        return value.getMapped();
    }
}

