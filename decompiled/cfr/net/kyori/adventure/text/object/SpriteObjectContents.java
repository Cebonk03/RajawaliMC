/*
 * Decompiled with CFR 0.152.
 */
package net.kyori.adventure.text.object;

import java.util.stream.Stream;
import net.kyori.adventure.key.Key;
import net.kyori.adventure.text.object.ObjectContents;
import net.kyori.examination.ExaminableProperty;
import org.jetbrains.annotations.ApiStatus;
import org.jetbrains.annotations.NotNull;

@ApiStatus.NonExtendable
public interface SpriteObjectContents
extends ObjectContents {
    public static final Key DEFAULT_ATLAS = Key.key("minecraft:blocks");

    @NotNull
    public Key atlas();

    @NotNull
    public Key sprite();

    @Override
    @NotNull
    default public Stream<? extends ExaminableProperty> examinableProperties() {
        return Stream.of(ExaminableProperty.of("atlas", this.atlas()), ExaminableProperty.of("sprite", this.sprite()));
    }
}

