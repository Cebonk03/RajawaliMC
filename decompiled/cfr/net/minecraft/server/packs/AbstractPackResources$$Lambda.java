/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.server.packs;

import com.mojang.serialization.DataResult;
import java.util.function.Consumer;
import net.minecraft.server.packs.AbstractPackResources;
import net.minecraft.server.packs.PackLocationInfo;
import net.minecraft.server.packs.metadata.MetadataSectionType;

final class AbstractPackResources$$Lambda
implements Consumer {
    private final PackLocationInfo arg$1;
    private final MetadataSectionType arg$2;
    private static transient /* synthetic */ String lsBlRYmJZT = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private AbstractPackResources$$Lambda(PackLocationInfo packLocationInfo, MetadataSectionType metadataSectionType) {
        this.arg$1 = packLocationInfo;
        this.arg$2 = metadataSectionType;
    }

    public void accept(Object object) {
        AbstractPackResources.lambda$getMetadataFromStream$0(this.arg$1, this.arg$2, (DataResult.Error)object);
    }
}

