/*
 * Decompiled with CFR 0.152.
 */
package ca.spottedleaf.dataconverter.minecraft.converters.advancements;

import ca.spottedleaf.dataconverter.converters.DataConverter;
import ca.spottedleaf.dataconverter.minecraft.converters.helpers.RenameHelper;
import ca.spottedleaf.dataconverter.types.MapType;
import java.util.function.Function;

public final class ConverterCriteriaRename
extends DataConverter<MapType, MapType> {
    public final String path;
    public final Function<String, String> conversion;
    private static transient /* synthetic */ String boiAJyOxxP = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    public ConverterCriteriaRename(int toVersion, String path, Function<String, String> conversion) {
        super(toVersion);
        this.path = path;
        this.conversion = conversion;
    }

    public ConverterCriteriaRename(int toVersion, int versionStep, String path, Function<String, String> conversion) {
        super(toVersion, versionStep);
        this.path = path;
        this.conversion = conversion;
    }

    @Override
    public MapType convert(MapType data, long sourceVersion, long toVersion) {
        MapType advancement = data.getMap(this.path);
        if (advancement == null) {
            return null;
        }
        MapType criteria = advancement.getMap("criteria");
        if (criteria == null) {
            return null;
        }
        RenameHelper.renameKeys(criteria, this.conversion);
        return null;
    }
}

