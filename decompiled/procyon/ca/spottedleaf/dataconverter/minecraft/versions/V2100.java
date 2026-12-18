// 
// Decompiled by Procyon v0.6.0
// 

package ca.spottedleaf.dataconverter.minecraft.versions;

import java.util.HashMap;
import com.google.common.collect.ImmutableMap;
import ca.spottedleaf.dataconverter.types.MapType;
import ca.spottedleaf.dataconverter.types.ListType;
import ca.spottedleaf.dataconverter.minecraft.datatypes.MCDataType;
import ca.spottedleaf.dataconverter.minecraft.walkers.generic.WalkerUtils;
import ca.spottedleaf.dataconverter.types.ObjectType;
import ca.spottedleaf.dataconverter.minecraft.datatypes.MCTypeRegistry;
import ca.spottedleaf.dataconverter.minecraft.converters.advancements.ConverterAbstractAdvancementsRename;
import java.util.function.Function;
import ca.spottedleaf.dataconverter.minecraft.converters.recipe.ConverterAbstractRecipeRename;
import java.util.Objects;
import java.util.Map;

public final class V2100
{
    private static final int VERSION = 2100;
    private static final Map<String, String> RECIPE_RENAMES;
    private static final Map<String, String> ADVANCEMENT_RENAMES;
    
    public static void register() {
        final int version = 2100;
        final Map<String, String> recipe_RENAMES = V2100.RECIPE_RENAMES;
        Objects.requireNonNull(recipe_RENAMES);
        ConverterAbstractRecipeRename.register(version, (Function<String, String>)recipe_RENAMES::get);
        final int version2 = 2100;
        final Map<String, String> advancement_RENAMES = V2100.ADVANCEMENT_RENAMES;
        Objects.requireNonNull(advancement_RENAMES);
        ConverterAbstractAdvancementsRename.register(version2, (Function<String, String>)advancement_RENAMES::get);
        MCTypeRegistry.TILE_ENTITY.addWalker(2100, "minecraft:beehive", (data, fromVersion, toVersion) -> {
            final ListType bees = data.getList("Bees", ObjectType.MAP);
            if (bees != null) {
                for (int i = 0, len = bees.size(); i < len; ++i) {
                    WalkerUtils.convert(MCTypeRegistry.ENTITY, bees.getMap(i), "EntityData", fromVersion, toVersion);
                }
            }
            return null;
        });
    }
    
    private V2100() {
    }
    
    static {
        RECIPE_RENAMES = new HashMap<String, String>(ImmutableMap.of("minecraft:sugar", "minecraft:sugar_from_sugar_cane"));
        ADVANCEMENT_RENAMES = new HashMap<String, String>(ImmutableMap.of("minecraft:recipes/misc/sugar", "minecraft:recipes/misc/sugar_from_sugar_cane"));
    }
}
