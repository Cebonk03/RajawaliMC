/*
 * Decompiled with CFR 0.152.
 */
package io.papermc.paper;

import java.util.function.Consumer;
import org.slf4j.Logger;

final class PaperBootstrap$$Lambda
implements Consumer {
    private final Logger arg$1;
    private static transient /* synthetic */ String NZEGUdEnzR = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private PaperBootstrap$$Lambda(Logger logger) {
        this.arg$1 = logger;
    }

    public void accept(Object object) {
        this.arg$1.info((String)object);
    }
}

