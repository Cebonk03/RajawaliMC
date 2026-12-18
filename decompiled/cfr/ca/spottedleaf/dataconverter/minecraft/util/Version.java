/*
 * Decompiled with CFR 0.152.
 */
package ca.spottedleaf.dataconverter.minecraft.util;

import net.minecraft.SharedConstants;

public final class Version {
    private static transient /* synthetic */ String WhdeqvRFhy = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    public static int getCurrentVersion() {
        return SharedConstants.getCurrentVersion().dataVersion().version();
    }

    private Version() {
    }
}

