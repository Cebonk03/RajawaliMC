/*
 * Decompiled with CFR 0.152.
 */
package net.kyori.adventure.text.minimessage.internal.parser.node;

import net.kyori.adventure.text.minimessage.internal.parser.node.ElementNode;
import net.kyori.adventure.text.minimessage.tree.Node;
import org.jetbrains.annotations.NotNull;

public final class RootNode
extends ElementNode
implements Node.Root {
    private final String beforePreprocessing;
    private static transient /* synthetic */ String sgQMYEYsui = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    public RootNode(@NotNull String sourceMessage, @NotNull String beforePreprocessing) {
        super(null, null, sourceMessage);
        this.beforePreprocessing = beforePreprocessing;
    }

    @Override
    @NotNull
    public String input() {
        return this.beforePreprocessing;
    }
}

