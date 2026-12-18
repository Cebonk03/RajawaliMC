/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.server.packs.repository;

import java.util.function.UnaryOperator;
import net.minecraft.network.chat.Component;
import net.minecraft.server.packs.repository.PackSource;

final class PackSource$$Lambda
implements UnaryOperator {
    private final Component arg$1;
    private static transient /* synthetic */ String tzrmvNipVN = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private PackSource$$Lambda(Component component) {
        this.arg$1 = component;
    }

    @Override
    public Object apply(Object object) {
        return PackSource.lambda$decorateWithSource$0(this.arg$1, (Component)object);
    }
}

