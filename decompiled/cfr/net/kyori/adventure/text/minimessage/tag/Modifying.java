/*
 * Decompiled with CFR 0.152.
 */
package net.kyori.adventure.text.minimessage.tag;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.minimessage.tag.Tag;
import net.kyori.adventure.text.minimessage.tree.Node;
import org.jetbrains.annotations.ApiStatus;
import org.jetbrains.annotations.NotNull;

@ApiStatus.OverrideOnly
public interface Modifying
extends Tag {
    default public void visit(@NotNull Node current, int depth) {
    }

    default public void postVisit() {
    }

    public Component apply(@NotNull Component var1, int var2);
}

