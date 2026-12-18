/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.world.level.levelgen.feature.treedecorators;

import java.util.function.Function;
import net.minecraft.world.level.levelgen.feature.treedecorators.TreeDecoratorType;

final class TreeDecorator$$Lambda
implements Function {
    private static transient /* synthetic */ String TBJAZiLKtn = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private TreeDecorator$$Lambda() {
    }

    public Object apply(Object object) {
        return ((TreeDecoratorType)object).codec();
    }
}

