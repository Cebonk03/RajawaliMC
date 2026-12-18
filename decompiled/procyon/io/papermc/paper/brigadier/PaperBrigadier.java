// 
// Decompiled by Procyon v0.6.0
// 

package io.papermc.paper.brigadier;

import net.kyori.adventure.text.serializer.ComponentSerializer;
import net.kyori.adventure.text.Component;
import io.papermc.paper.command.brigadier.MessageComponentSerializer;
import com.mojang.brigadier.Message;
import net.kyori.adventure.text.ComponentLike;

@Deprecated(forRemoval = true, since = "1.20.6")
public final class PaperBrigadier
{
    private PaperBrigadier() {
        throw new RuntimeException("PaperBrigadier is not to be instantiated!");
    }
    
    public static Message message(final ComponentLike componentLike) {
        return ((ComponentSerializer<Component, O, Message>)MessageComponentSerializer.message()).serialize(componentLike.asComponent());
    }
    
    public static Component componentFromMessage(final Message message) {
        return ((ComponentSerializer<I, Component, Message>)MessageComponentSerializer.message()).deserialize(message);
    }
}
