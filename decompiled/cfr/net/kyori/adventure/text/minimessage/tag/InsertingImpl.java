/*
 * Decompiled with CFR 0.152.
 */
package net.kyori.adventure.text.minimessage.tag;

import java.util.Objects;
import java.util.stream.Stream;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.minimessage.tag.AbstractTag;
import net.kyori.adventure.text.minimessage.tag.Inserting;
import net.kyori.examination.ExaminableProperty;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

final class InsertingImpl
extends AbstractTag
implements Inserting {
    private final boolean allowsChildren;
    private final Component value;
    private static transient /* synthetic */ String ARLzNYGJyx = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    InsertingImpl(boolean allowsChildren, Component value) {
        this.allowsChildren = allowsChildren;
        this.value = value;
    }

    @Override
    public boolean allowsChildren() {
        return this.allowsChildren;
    }

    @Override
    @NotNull
    public Component value() {
        return this.value;
    }

    public int hashCode() {
        return Objects.hash(this.allowsChildren, this.value);
    }

    public boolean equals(@Nullable Object other) {
        if (this == other) {
            return true;
        }
        if (!(other instanceof InsertingImpl)) {
            return false;
        }
        InsertingImpl that = (InsertingImpl)other;
        return this.allowsChildren == that.allowsChildren && Objects.equals(this.value, that.value);
    }

    @Override
    @NotNull
    public Stream<? extends ExaminableProperty> examinableProperties() {
        return Stream.of(ExaminableProperty.of("allowsChildren", this.allowsChildren), ExaminableProperty.of("value", this.value));
    }
}

