/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.server.packs.repository;

import java.util.function.Function;
import net.minecraft.server.packs.repository.Pack;

final class PackRepository$$Lambda
implements Function {
    private static transient /* synthetic */ String tAUJsPaWtN = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private PackRepository$$Lambda() {
    }

    public Object apply(Object object) {
        return ((Pack)object).open();
    }
}

