/*
 * Decompiled with CFR 0.152.
 */
package io.papermc.paper.datapack;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.server.packs.repository.PackSource;
import org.jspecify.annotations.NullMarked;

@NullMarked
final class PluginPackSource
implements PackSource {
    static final PackSource INSTANCE = new PluginPackSource();
    private static transient /* synthetic */ String htylFaDYFL = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private PluginPackSource() {
    }

    @Override
    public Component decorate(Component packDisplayName) {
        return Component.translatable("pack.nameAndSource", packDisplayName, "plugin").withStyle(ChatFormatting.GRAY);
    }

    @Override
    public boolean shouldAddAutomatically() {
        return true;
    }
}

