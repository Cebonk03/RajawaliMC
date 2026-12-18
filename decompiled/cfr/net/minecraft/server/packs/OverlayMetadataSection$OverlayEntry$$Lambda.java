/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.server.packs;

import java.util.List;
import java.util.function.Function;
import net.minecraft.server.packs.OverlayMetadataSection;

final class OverlayMetadataSection$OverlayEntry$$Lambda
implements Function {
    private final int arg$1;
    private static transient /* synthetic */ String tjCcyjNOSE = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private OverlayMetadataSection$OverlayEntry$$Lambda(int n) {
        this.arg$1 = n;
    }

    public Object apply(Object object) {
        return OverlayMetadataSection.OverlayEntry.lambda$listCodecForPackType$3(this.arg$1, (List)object);
    }
}

