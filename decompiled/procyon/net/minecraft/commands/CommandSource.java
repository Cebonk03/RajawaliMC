// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.commands;

import io.papermc.paper.brigadier.NullCommandSender;
import org.bukkit.command.CommandSender;
import net.minecraft.network.chat.Component;

public interface CommandSource
{
    public static final CommandSource NULL = new CommandSource() {
        @Override
        public void sendSystemMessage(final Component message) {
        }
        
        @Override
        public boolean acceptsSuccess() {
            return false;
        }
        
        @Override
        public boolean acceptsFailure() {
            return false;
        }
        
        @Override
        public boolean shouldInformAdmins() {
            return false;
        }
        
        @Override
        public CommandSender getBukkitSender(final CommandSourceStack stack) {
            return NullCommandSender.INSTANCE;
        }
    };
    
    void sendSystemMessage(final Component p0);
    
    boolean acceptsSuccess();
    
    boolean acceptsFailure();
    
    boolean shouldInformAdmins();
    
    default boolean alwaysAccepts() {
        return false;
    }
    
    CommandSender getBukkitSender(final CommandSourceStack p0);
}
