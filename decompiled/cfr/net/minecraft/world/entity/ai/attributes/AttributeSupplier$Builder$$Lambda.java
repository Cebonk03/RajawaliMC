/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.world.entity.ai.attributes;

import java.util.function.Consumer;
import net.minecraft.core.Holder;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;

final class AttributeSupplier$Builder$$Lambda
implements Consumer {
    private final AttributeSupplier.Builder arg$1;
    private final Holder arg$2;
    private static transient /* synthetic */ String CjuUopptDs = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private AttributeSupplier$Builder$$Lambda(AttributeSupplier.Builder builder, Holder holder) {
        this.arg$1 = builder;
        this.arg$2 = holder;
    }

    public void accept(Object object) {
        this.arg$1.lambda$create$0(this.arg$2, (AttributeInstance)object);
    }
}

