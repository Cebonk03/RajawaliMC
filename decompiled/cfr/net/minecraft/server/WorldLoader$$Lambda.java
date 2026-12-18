/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.server;

import java.util.function.Function;
import net.minecraft.core.LayeredRegistryAccess;
import net.minecraft.server.ReloadableServerResources;
import net.minecraft.server.WorldLoader;
import net.minecraft.server.packs.resources.CloseableResourceManager;

final class WorldLoader$$Lambda
implements Function {
    private final WorldLoader.ResultFactory arg$1;
    private final CloseableResourceManager arg$2;
    private final LayeredRegistryAccess arg$3;
    private final WorldLoader.DataLoadOutput arg$4;
    private static transient /* synthetic */ String XpNGwRZhHX = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private WorldLoader$$Lambda(WorldLoader.ResultFactory resultFactory, CloseableResourceManager closeableResourceManager, LayeredRegistryAccess layeredRegistryAccess, WorldLoader.DataLoadOutput dataLoadOutput) {
        this.arg$1 = resultFactory;
        this.arg$2 = closeableResourceManager;
        this.arg$3 = layeredRegistryAccess;
        this.arg$4 = dataLoadOutput;
    }

    public Object apply(Object object) {
        return WorldLoader.lambda$load$1(this.arg$1, this.arg$2, this.arg$3, this.arg$4, (ReloadableServerResources)object);
    }
}

