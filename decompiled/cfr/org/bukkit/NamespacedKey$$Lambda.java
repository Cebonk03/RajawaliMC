/*
 * Decompiled with CFR 0.152.
 */
package org.bukkit;

import java.util.function.IntConsumer;
import org.bukkit.NamespacedKey;

final class NamespacedKey$$Lambda
implements IntConsumer {
    private final String arg$1;
    private final String arg$2;
    private final String arg$3;
    private static transient /* synthetic */ String SMkGbXmdHC = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private NamespacedKey$$Lambda(String string, String string2, String string3) {
        this.arg$1 = string;
        this.arg$2 = string2;
        this.arg$3 = string3;
    }

    @Override
    public void accept(int n) {
        NamespacedKey.lambda$checkError$0(this.arg$1, this.arg$2, this.arg$3, n);
    }
}

