/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.util;

import java.security.PrivateKey;
import java.util.function.Function;
import net.minecraft.util.Crypt;

final class Crypt$$Lambda
implements Function {
    private static transient /* synthetic */ String QOwYcjxRtg = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private Crypt$$Lambda() {
    }

    public Object apply(Object object) {
        return Crypt.pemRsaPrivateKeyToString((PrivateKey)object);
    }
}

