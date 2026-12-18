/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.world.level;

import java.util.function.Consumer;
import org.slf4j.Logger;

final class LevelSettings$$Lambda
implements Consumer {
    private final Logger arg$1;
    private static transient /* synthetic */ String HtrIjVEnOT = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private LevelSettings$$Lambda(Logger logger) {
        this.arg$1 = logger;
    }

    public void accept(Object object) {
        this.arg$1.warn((String)object);
    }
}

