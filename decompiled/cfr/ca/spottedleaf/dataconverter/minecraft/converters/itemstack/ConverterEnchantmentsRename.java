/*
 * Decompiled with CFR 0.152.
 */
package ca.spottedleaf.dataconverter.minecraft.converters.itemstack;

import ca.spottedleaf.dataconverter.converters.DataConverter;
import ca.spottedleaf.dataconverter.minecraft.converters.helpers.RenameHelper;
import ca.spottedleaf.dataconverter.types.MapType;
import ca.spottedleaf.dataconverter.util.NamespaceUtil;
import java.util.function.Function;

public final class ConverterEnchantmentsRename
extends DataConverter<MapType, MapType> {
    private final Function<String, String> renamer = input -> (String)renamer.apply(NamespaceUtil.correctNamespace(input));
    private static transient /* synthetic */ String dPQSJIRVDM = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    public ConverterEnchantmentsRename(int toVersion, Function<String, String> renamer) {
        this(toVersion, 0, renamer);
    }

    public ConverterEnchantmentsRename(int toVersion, int versionStep, Function<String, String> renamer) {
        super(toVersion, versionStep);
    }

    @Override
    public MapType convert(MapType data, long sourceVersion, long toVersion) {
        MapType tag = data.getMap("tag");
        if (tag == null) {
            return null;
        }
        RenameHelper.renameListMapItems(tag, "Enchantments", "id", this.renamer);
        RenameHelper.renameListMapItems(tag, "StoredEnchantments", "id", this.renamer);
        return null;
    }
}

