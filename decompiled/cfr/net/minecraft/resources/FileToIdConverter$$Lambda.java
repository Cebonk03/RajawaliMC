/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.resources;

import java.util.function.Predicate;
import net.minecraft.resources.FileToIdConverter;
import net.minecraft.resources.Identifier;

final class FileToIdConverter$$Lambda
implements Predicate {
    private final FileToIdConverter arg$1;
    private static transient /* synthetic */ String mpklRQePrn = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private FileToIdConverter$$Lambda(FileToIdConverter fileToIdConverter) {
        this.arg$1 = fileToIdConverter;
    }

    public boolean test(Object object) {
        return this.arg$1.lambda$listMatchingResources$0((Identifier)object);
    }
}

