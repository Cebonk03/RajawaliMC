/*
 * Decompiled with CFR 0.152.
 */
package me.lucko.spark.paper.common.ws;

import java.util.function.Supplier;
import me.lucko.spark.paper.common.ws.CryptoAlgorithm;

final class TrustedKeyStore$$Lambda
implements Supplier {
    private final CryptoAlgorithm arg$1;
    private static transient /* synthetic */ String NdSGJdWcOD = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private TrustedKeyStore$$Lambda(CryptoAlgorithm cryptoAlgorithm) {
        this.arg$1 = cryptoAlgorithm;
    }

    public Object get() {
        return this.arg$1.generateKeyPair();
    }
}

