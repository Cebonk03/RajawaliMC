// 
// Decompiled by Procyon v0.6.0
// 

package io.papermc.paper.command.brigadier;

import java.util.ServiceLoader;
import java.util.Optional;
import org.jetbrains.annotations.ApiStatus;
import com.mojang.brigadier.Message;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.serializer.ComponentSerializer;

@ApiStatus.NonExtendable
public interface MessageComponentSerializer extends ComponentSerializer<Component, Component, Message>
{
    default MessageComponentSerializer message() {
        final class Holder
        {
            static final Optional<MessageComponentSerializer> PROVIDER;
            
            static {
                PROVIDER = ServiceLoader.load(MessageComponentSerializer.class, MessageComponentSerializer.class.getClassLoader()).findFirst();
            }
        }
        
        return Holder.PROVIDER.orElseThrow();
    }
}
