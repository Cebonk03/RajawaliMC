/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.server.packs.metadata.pack;

import java.util.function.BiFunction;
import net.minecraft.network.chat.Component;
import net.minecraft.server.packs.metadata.pack.PackMetadataSection;
import net.minecraft.util.InclusiveRange;

final class PackMetadataSection$$Lambda
implements BiFunction {
    private static transient /* synthetic */ String CFJNqShfUf = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private PackMetadataSection$$Lambda() {
    }

    public Object apply(Object object, Object object2) {
        return new PackMetadataSection((Component)object, (InclusiveRange)object2);
    }
}

