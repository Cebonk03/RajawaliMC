/*
 * Decompiled with CFR 0.152.
 */
package net.kyori.adventure.text.minimessage.tag;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.minimessage.tag.Tag;
import org.jetbrains.annotations.NotNull;

public interface Inserting
extends Tag {
    @NotNull
    public Component value();

    default public boolean allowsChildren() {
        return true;
    }
}

