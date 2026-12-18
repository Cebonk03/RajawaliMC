/*
 * Decompiled with CFR 0.152.
 */
package io.papermc.paper.adventure.providers;

import java.util.function.Consumer;
import net.kyori.adventure.text.minimessage.MiniMessage;
import org.jetbrains.annotations.NotNull;

public class MiniMessageProviderImpl
implements MiniMessage.Provider {
    private static transient /* synthetic */ String QHOnFhpedX = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    @Override
    @NotNull
    public MiniMessage miniMessage() {
        return MiniMessage.builder().emitVirtuals(false).build();
    }

    @Override
    @NotNull
    public Consumer<MiniMessage.Builder> builder() {
        return builder -> {};
    }
}

