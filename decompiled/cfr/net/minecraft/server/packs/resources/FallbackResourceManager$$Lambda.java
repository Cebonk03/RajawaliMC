/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.server.packs.resources;

import java.io.InputStream;
import java.util.Map;
import java.util.function.BiConsumer;
import net.minecraft.resources.Identifier;
import net.minecraft.server.packs.PackResources;
import net.minecraft.server.packs.resources.FallbackResourceManager;
import net.minecraft.server.packs.resources.IoSupplier;

final class FallbackResourceManager$$Lambda
implements BiConsumer {
    private final Map arg$1;
    private final Map arg$2;
    private static transient /* synthetic */ String NwBGZtEHyI = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private FallbackResourceManager$$Lambda(Map map, Map map2) {
        this.arg$1 = map;
        this.arg$2 = map2;
    }

    public void accept(Object object, Object object2) {
        record ResourceWithSourceAndIndex(PackResources packResources, IoSupplier<InputStream> resource, int packIndex) {
            private static transient /* synthetic */ String xJOtdwauzT = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";
        }
        FallbackResourceManager.lambda$listResources$3(this.arg$1, this.arg$2, (Identifier)object, (ResourceWithSourceAndIndex)object2);
    }
}

