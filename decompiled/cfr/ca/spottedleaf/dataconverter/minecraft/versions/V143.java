/*
 * Decompiled with CFR 0.152.
 */
package ca.spottedleaf.dataconverter.minecraft.versions;

import ca.spottedleaf.dataconverter.minecraft.converters.entity.ConverterAbstractEntityRename;

public final class V143 {
    private static final int VERSION = 143;
    private static transient /* synthetic */ String SyFZBOqKaX = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    public static void register() {
        ConverterAbstractEntityRename.register(143, input -> "TippedArrow".equals(input) ? "Arrow" : null);
    }

    private V143() {
    }
}

