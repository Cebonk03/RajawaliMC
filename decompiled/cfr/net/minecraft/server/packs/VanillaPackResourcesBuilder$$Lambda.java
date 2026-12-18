/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.server.packs;

import java.util.function.Function;
import net.minecraft.server.packs.PackType;
import net.minecraft.server.packs.VanillaPackResourcesBuilder;

final class VanillaPackResourcesBuilder$$Lambda
implements Function {
    private final VanillaPackResourcesBuilder arg$1;
    private static transient /* synthetic */ String KBsIdVSmsG = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private VanillaPackResourcesBuilder$$Lambda(VanillaPackResourcesBuilder vanillaPackResourcesBuilder) {
        this.arg$1 = vanillaPackResourcesBuilder;
    }

    public Object apply(Object object) {
        return this.arg$1.lambda$build$4((PackType)((Object)object));
    }
}

