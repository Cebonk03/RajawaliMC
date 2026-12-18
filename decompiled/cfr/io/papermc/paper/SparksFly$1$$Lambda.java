/*
 * Decompiled with CFR 0.152.
 */
package io.papermc.paper;

import io.papermc.paper.SparksFly;

final class SparksFly$1$$Lambda
implements Runnable {
    private final SparksFly.1 arg$1;
    private final Runnable arg$2;
    private final String arg$3;
    private static transient /* synthetic */ String NRcTwZZBDj = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private SparksFly$1$$Lambda(SparksFly.1 var1_1, Runnable runnable, String string) {
        this.arg$1 = var1_1;
        this.arg$2 = runnable;
        this.arg$3 = string;
    }

    @Override
    public void run() {
        this.arg$1.lambda$catching$0(this.arg$2, this.arg$3);
    }
}

