/*
 * Decompiled with CFR 0.152.
 */
package io.papermc.paper.command.brigadier;

import com.mojang.brigadier.Message;
import io.papermc.paper.adventure.PaperAdventure;
import io.papermc.paper.command.brigadier.MessageComponentSerializer;
import net.kyori.adventure.text.Component;
import net.minecraft.network.chat.ComponentUtils;
import org.jetbrains.annotations.NotNull;

public final class MessageComponentSerializerImpl
implements MessageComponentSerializer {
    private static transient /* synthetic */ String YeHTpnjDYB = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    @Override
    @NotNull
    public Component deserialize(@NotNull Message input) {
        return PaperAdventure.asAdventure(ComponentUtils.fromMessage(input));
    }

    @Override
    @NotNull
    public Message serialize(@NotNull Component component) {
        return PaperAdventure.asVanilla(component);
    }
}

