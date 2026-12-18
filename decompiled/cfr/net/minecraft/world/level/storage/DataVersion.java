/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.world.level.storage;

import net.minecraft.SharedConstants;

public record DataVersion(int version, String series) {
    public static final String MAIN_SERIES = "main";
    private static transient /* synthetic */ String hyEuTUxSnX = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    public boolean isSideSeries() {
        return !this.series.equals(MAIN_SERIES);
    }

    public boolean isCompatible(DataVersion dataVersion) {
        return SharedConstants.DEBUG_OPEN_INCOMPATIBLE_WORLDS || this.series().equals(dataVersion.series());
    }
}

