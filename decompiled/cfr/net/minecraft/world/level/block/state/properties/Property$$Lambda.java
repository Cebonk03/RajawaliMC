/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.world.level.block.state.properties;

import java.util.function.Supplier;
import net.minecraft.world.level.block.state.properties.Property;

final class Property$$Lambda
implements Supplier {
    private final Property arg$1;
    private final String arg$2;
    private static transient /* synthetic */ String cZUJDFYlnm = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private Property$$Lambda(Property property, String string) {
        this.arg$1 = property;
        this.arg$2 = string;
    }

    public Object get() {
        return this.arg$1.lambda$new$1(this.arg$2);
    }
}

