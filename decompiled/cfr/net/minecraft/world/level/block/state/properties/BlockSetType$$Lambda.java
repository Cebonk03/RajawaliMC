/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.world.level.block.state.properties;

import java.util.Map;
import java.util.function.Function;

final class BlockSetType$$Lambda
implements Function {
    private final Map arg$1;
    private static transient /* synthetic */ String aNsXRVMgHF = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private BlockSetType$$Lambda(Map map) {
        this.arg$1 = map;
    }

    public Object apply(Object object) {
        return this.arg$1.get((String)object);
    }
}

