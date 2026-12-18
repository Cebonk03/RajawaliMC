// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.commands;

import java.util.Map;
import net.minecraft.network.chat.PlayerChatMessage;

public interface CommandSigningContext
{
    public static final CommandSigningContext ANONYMOUS = new CommandSigningContext() {
        @Override
        public PlayerChatMessage getArgument(final String name) {
            return null;
        }
    };
    
    PlayerChatMessage getArgument(final String p0);
    
    record SignedArguments(Map<String, PlayerChatMessage> arguments) implements CommandSigningContext {
        @Override
        public PlayerChatMessage getArgument(final String name) {
            return this.arguments.get(name);
        }
    }
}
