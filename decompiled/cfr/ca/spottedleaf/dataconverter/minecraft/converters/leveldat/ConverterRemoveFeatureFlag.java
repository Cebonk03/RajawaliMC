/*
 * Decompiled with CFR 0.152.
 */
package ca.spottedleaf.dataconverter.minecraft.converters.leveldat;

import ca.spottedleaf.dataconverter.converters.DataConverter;
import ca.spottedleaf.dataconverter.types.ListType;
import ca.spottedleaf.dataconverter.types.MapType;
import ca.spottedleaf.dataconverter.types.ObjectType;
import java.util.Set;

public final class ConverterRemoveFeatureFlag
extends DataConverter<MapType, MapType> {
    private final Set<String> flags;
    private static transient /* synthetic */ String PgeeisaHIR = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    public ConverterRemoveFeatureFlag(int toVersion, Set<String> flags) {
        this(toVersion, 0, flags);
    }

    public ConverterRemoveFeatureFlag(int toVersion, int versionStep, Set<String> flags) {
        super(toVersion, versionStep);
        this.flags = flags;
    }

    @Override
    public MapType convert(MapType data, long sourceVersion, long toVersion) {
        ListType enabledFeatures = data.getList("enabled_features", ObjectType.STRING);
        if (enabledFeatures == null) {
            return null;
        }
        ListType removedFeatures = null;
        for (int i = 0; i < enabledFeatures.size(); ++i) {
            String flag = enabledFeatures.getString(i);
            if (!this.flags.contains(flag)) continue;
            enabledFeatures.remove(i--);
            if (removedFeatures == null) {
                removedFeatures = data.getOrCreateList("removed_features", ObjectType.STRING);
            }
            removedFeatures.addString(flag);
        }
        return null;
    }
}

