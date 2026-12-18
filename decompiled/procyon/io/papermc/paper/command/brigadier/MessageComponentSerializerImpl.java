// 
// Decompiled by Procyon v0.6.0
// 

package io.papermc.paper.command.brigadier;

import io.papermc.paper.adventure.PaperAdventure;
import net.minecraft.network.chat.ComponentUtils;
import net.kyori.adventure.text.Component;
import org.jetbrains.annotations.NotNull;
import com.mojang.brigadier.Message;

public final class MessageComponentSerializerImpl implements MessageComponentSerializer
{
    @NotNull
    @Override
    public Component deserialize(@NotNull final Message input) {
        return PaperAdventure.asAdventure(ComponentUtils.fromMessage(input));
    }
    
    @NotNull
    @Override
    public Message serialize(@NotNull final Component component) {
        return PaperAdventure.asVanilla(component);
    }
}
