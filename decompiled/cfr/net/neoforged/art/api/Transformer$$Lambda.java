/*
 * Decompiled with CFR 0.152.
 */
package net.neoforged.art.api;

import net.neoforged.art.api.SignatureStripperConfig;
import net.neoforged.art.api.Transformer;

final class Transformer$$Lambda
implements Transformer.Factory {
    private final SignatureStripperConfig arg$1;
    private static transient /* synthetic */ String iEHyuFabYG = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private Transformer$$Lambda(SignatureStripperConfig signatureStripperConfig) {
        this.arg$1 = signatureStripperConfig;
    }

    @Override
    public Transformer create(Transformer.Context context) {
        return Transformer.lambda$signatureStripperFactory$7(this.arg$1, context);
    }
}

