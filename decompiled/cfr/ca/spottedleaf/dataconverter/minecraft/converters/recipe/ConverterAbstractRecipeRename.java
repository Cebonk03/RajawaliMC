/*
 * Decompiled with CFR 0.152.
 */
package ca.spottedleaf.dataconverter.minecraft.converters.recipe;

import ca.spottedleaf.dataconverter.minecraft.converters.helpers.ConverterAbstractStringValueTypeRename;
import ca.spottedleaf.dataconverter.minecraft.datatypes.MCTypeRegistry;
import java.util.function.Function;

public final class ConverterAbstractRecipeRename {
    private static transient /* synthetic */ String diRnYPZFnI = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private ConverterAbstractRecipeRename() {
    }

    public static void register(int version, Function<String, String> renamer) {
        ConverterAbstractRecipeRename.register(version, 0, renamer);
    }

    public static void register(int version, int subVersion, Function<String, String> renamer) {
        ConverterAbstractStringValueTypeRename.register(version, subVersion, MCTypeRegistry.RECIPE, renamer);
    }
}

