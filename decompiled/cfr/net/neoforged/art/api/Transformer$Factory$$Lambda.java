/*
 * Decompiled with CFR 0.152.
 */
package net.neoforged.art.api;

import net.neoforged.art.api.Transformer;

final class Transformer$Factory$$Lambda
implements Transformer.Factory {
    private final Transformer arg$1;
    private static transient /* synthetic */ String gdIOxyxoPl = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private Transformer$Factory$$Lambda(Transformer transformer) {
        this.arg$1 = transformer;
    }

    @Override
    public Transformer create(Transformer.Context context) {
        return Transformer.Factory.lambda$always$0(this.arg$1, context);
    }
}

