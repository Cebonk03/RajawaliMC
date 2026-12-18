/*
 * Decompiled with CFR 0.152.
 */
package ca.spottedleaf.dataconverter.minecraft.versions;

import ca.spottedleaf.dataconverter.minecraft.converters.advancements.ConverterAbstractAdvancementsRename;
import ca.spottedleaf.dataconverter.minecraft.converters.recipe.ConverterAbstractRecipeRename;
import ca.spottedleaf.dataconverter.minecraft.datatypes.MCTypeRegistry;
import ca.spottedleaf.dataconverter.minecraft.walkers.generic.WalkerUtils;
import ca.spottedleaf.dataconverter.types.ListType;
import ca.spottedleaf.dataconverter.types.ObjectType;
import com.google.common.collect.ImmutableMap;
import java.util.HashMap;
import java.util.Map;

public final class V2100 {
    private static final int VERSION = 2100;
    private static final Map<String, String> RECIPE_RENAMES = new HashMap<String, String>(ImmutableMap.of("minecraft:sugar", "minecraft:sugar_from_sugar_cane"));
    private static final Map<String, String> ADVANCEMENT_RENAMES = new HashMap<String, String>(ImmutableMap.of("minecraft:recipes/misc/sugar", "minecraft:recipes/misc/sugar_from_sugar_cane"));
    private static transient /* synthetic */ String MkqIKYlCRs = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    public static void register() {
        ConverterAbstractRecipeRename.register(2100, RECIPE_RENAMES::get);
        ConverterAbstractAdvancementsRename.register(2100, ADVANCEMENT_RENAMES::get);
        MCTypeRegistry.TILE_ENTITY.addWalker(2100, "minecraft:beehive", (data, fromVersion, toVersion) -> {
            ListType bees = data.getList("Bees", ObjectType.MAP);
            if (bees != null) {
                int len = bees.size();
                for (int i = 0; i < len; ++i) {
                    WalkerUtils.convert(MCTypeRegistry.ENTITY, bees.getMap(i), "EntityData", fromVersion, toVersion);
                }
            }
            return null;
        });
    }

    private V2100() {
    }
}

