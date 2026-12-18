/*
 * Decompiled with CFR 0.152.
 */
package io.papermc.paper.adventure.providers;

import io.papermc.paper.adventure.PaperAdventure;
import java.util.function.Consumer;
import net.kyori.adventure.text.serializer.legacy.LegacyComponentSerializer;
import org.jetbrains.annotations.NotNull;

public class LegacyComponentSerializerProviderImpl
implements LegacyComponentSerializer.Provider {
    private static transient /* synthetic */ String gJfVnsVHJt = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    @Override
    @NotNull
    public LegacyComponentSerializer legacyAmpersand() {
        return LegacyComponentSerializer.builder().flattener(PaperAdventure.FLATTENER).character('&').hexColors().useUnusualXRepeatedCharacterHexFormat().build();
    }

    @Override
    @NotNull
    public LegacyComponentSerializer legacySection() {
        return LegacyComponentSerializer.builder().flattener(PaperAdventure.FLATTENER).character('\u00a7').hexColors().useUnusualXRepeatedCharacterHexFormat().build();
    }

    @Override
    @NotNull
    public Consumer<LegacyComponentSerializer.Builder> legacy() {
        return builder -> builder.flattener(PaperAdventure.FLATTENER);
    }
}

