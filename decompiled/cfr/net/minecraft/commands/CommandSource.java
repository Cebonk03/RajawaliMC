/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.commands;

import io.papermc.paper.brigadier.NullCommandSender;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.network.chat.Component;
import org.bukkit.command.CommandSender;

public interface CommandSource {
    public static final CommandSource NULL = new CommandSource(){
        private static transient /* synthetic */ String BzVJmbrBoI = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

        @Override
        public void sendSystemMessage(Component message) {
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
        public CommandSender getBukkitSender(CommandSourceStack stack) {
            return NullCommandSender.INSTANCE;
        }
    };

    public void sendSystemMessage(Component var1);

    public boolean acceptsSuccess();

    public boolean acceptsFailure();

    public boolean shouldInformAdmins();

    default public boolean alwaysAccepts() {
        return false;
    }

    public CommandSender getBukkitSender(CommandSourceStack var1);
}

