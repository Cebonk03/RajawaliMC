/*
 * Decompiled with CFR 0.152.
 */
package io.papermc.paper.adventure.providers;

import io.papermc.paper.adventure.PaperAdventure;
import java.util.function.Consumer;
import net.kyori.adventure.text.serializer.plain.PlainTextComponentSerializer;
import org.jetbrains.annotations.NotNull;

public class PlainTextComponentSerializerProviderImpl
implements PlainTextComponentSerializer.Provider {
    private static transient /* synthetic */ String KwGsNcQiPX = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    @Override
    @NotNull
    public PlainTextComponentSerializer plainTextSimple() {
        return (PlainTextComponentSerializer)PlainTextComponentSerializer.builder().flattener(PaperAdventure.FLATTENER).build();
    }

    @Override
    @NotNull
    public Consumer<PlainTextComponentSerializer.Builder> plainText() {
        return builder -> builder.flattener(PaperAdventure.FLATTENER);
    }
}

