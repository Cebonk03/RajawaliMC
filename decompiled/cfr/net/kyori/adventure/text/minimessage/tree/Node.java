/*
 * Decompiled with CFR 0.152.
 */
package net.kyori.adventure.text.minimessage.tree;

import java.util.List;
import org.jetbrains.annotations.ApiStatus;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

@ApiStatus.NonExtendable
public interface Node {
    @NotNull
    public String toString();

    @NotNull
    public List<? extends Node> children();

    @Nullable
    public Node parent();

    @ApiStatus.NonExtendable
    public static interface Root
    extends Node {
        @NotNull
        public String input();
    }
}

