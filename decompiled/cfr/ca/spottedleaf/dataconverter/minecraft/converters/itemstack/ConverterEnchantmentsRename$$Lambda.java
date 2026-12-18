/*
 * Decompiled with CFR 0.152.
 */
package ca.spottedleaf.dataconverter.minecraft.converters.itemstack;

import ca.spottedleaf.dataconverter.minecraft.converters.itemstack.ConverterEnchantmentsRename;
import java.util.function.Function;

final class ConverterEnchantmentsRename$$Lambda
implements Function {
    private final Function arg$1;
    private static transient /* synthetic */ String GufiVUPrUL = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private ConverterEnchantmentsRename$$Lambda(Function function) {
        this.arg$1 = function;
    }

    public Object apply(Object object) {
        return ConverterEnchantmentsRename.lambda$new$0(this.arg$1, (String)object);
    }
}

