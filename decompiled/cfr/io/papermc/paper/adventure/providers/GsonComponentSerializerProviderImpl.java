/*
 * Decompiled with CFR 0.152.
 */
package io.papermc.paper.adventure.providers;

import io.papermc.paper.adventure.providers.NBTLegacyHoverEventSerializer;
import java.util.function.Consumer;
import net.kyori.adventure.text.serializer.gson.GsonComponentSerializer;
import org.jetbrains.annotations.NotNull;

public class GsonComponentSerializerProviderImpl
implements GsonComponentSerializer.Provider {
    private static transient /* synthetic */ String ySBzavzmfJ = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    @Override
    @NotNull
    public GsonComponentSerializer gson() {
        return GsonComponentSerializer.builder().legacyHoverEventSerializer(NBTLegacyHoverEventSerializer.INSTANCE).build();
    }

    @Override
    @NotNull
    public GsonComponentSerializer gsonLegacy() {
        return GsonComponentSerializer.builder().legacyHoverEventSerializer(NBTLegacyHoverEventSerializer.INSTANCE).downsampleColors().build();
    }

    @Override
    @NotNull
    public Consumer<GsonComponentSerializer.Builder> builder() {
        return builder -> builder.legacyHoverEventSerializer(NBTLegacyHoverEventSerializer.INSTANCE);
    }
}

