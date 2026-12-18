/*
 * Decompiled with CFR 0.152.
 */
package net.kyori.adventure.text;

import java.util.stream.Stream;
import net.kyori.adventure.text.BuildableComponent;
import net.kyori.adventure.text.ComponentBuilder;
import net.kyori.adventure.text.ScopedComponent;
import net.kyori.adventure.text.object.ObjectContents;
import net.kyori.examination.ExaminableProperty;
import org.jetbrains.annotations.NotNull;

public interface ObjectComponent
extends BuildableComponent<ObjectComponent, Builder>,
ScopedComponent<ObjectComponent> {
    @NotNull
    public ObjectContents contents();

    @NotNull
    public ObjectComponent contents(@NotNull ObjectContents var1);

    @Override
    @NotNull
    default public Stream<? extends ExaminableProperty> examinableProperties() {
        return Stream.concat(Stream.of(ExaminableProperty.of("contents", this.contents())), BuildableComponent.super.examinableProperties());
    }

    public static interface Builder
    extends ComponentBuilder<ObjectComponent, Builder> {
        @NotNull
        public Builder contents(@NotNull ObjectContents var1);
    }
}

