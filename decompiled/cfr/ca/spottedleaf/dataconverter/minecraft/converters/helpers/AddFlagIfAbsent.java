/*
 * Decompiled with CFR 0.152.
 */
package ca.spottedleaf.dataconverter.minecraft.converters.helpers;

import ca.spottedleaf.dataconverter.converters.DataConverter;
import ca.spottedleaf.dataconverter.types.MapType;

public final class AddFlagIfAbsent
extends DataConverter<MapType, MapType> {
    public final String path;
    public final boolean dfl;
    private static transient /* synthetic */ String gLGLKGcqou = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    public AddFlagIfAbsent(int toVersion, String path, boolean dfl) {
        super(toVersion);
        this.path = path;
        this.dfl = dfl;
    }

    public AddFlagIfAbsent(int toVersion, int versionStep, String path, boolean dfl) {
        super(toVersion, versionStep);
        this.path = path;
        this.dfl = dfl;
    }

    @Override
    public MapType convert(MapType data, long sourceVersion, long toVersion) {
        if (!data.hasKey(this.path)) {
            data.setBoolean(this.path, this.dfl);
        }
        return null;
    }
}

