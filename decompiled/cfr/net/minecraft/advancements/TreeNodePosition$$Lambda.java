/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.advancements;

import java.util.function.Consumer;
import net.minecraft.advancements.DisplayInfo;
import net.minecraft.advancements.TreeNodePosition;

final class TreeNodePosition$$Lambda
implements Consumer {
    private final TreeNodePosition arg$1;
    private static transient /* synthetic */ String PRKnVqybnK = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private TreeNodePosition$$Lambda(TreeNodePosition treeNodePosition) {
        this.arg$1 = treeNodePosition;
    }

    public void accept(Object object) {
        this.arg$1.lambda$finalizePosition$0((DisplayInfo)object);
    }
}

