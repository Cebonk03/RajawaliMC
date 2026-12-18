// 
// Decompiled by Procyon v0.6.0
// 

package io.papermc.paper.commands;

import org.bukkit.command.CommandSender;
import io.papermc.paper.adventure.PaperAdventure;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.permissions.PermissionSet;
import net.minecraft.commands.CommandSource;
import net.minecraft.server.permissions.LevelBasedPermissionSet;
import net.minecraft.world.phys.Vec2;
import net.minecraft.core.Vec3i;
import net.minecraft.world.phys.Vec3;
import net.minecraft.commands.CommandSourceStack;
import net.kyori.adventure.audience.MessageType;
import net.kyori.adventure.identity.Identity;
import net.kyori.adventure.text.serializer.legacy.LegacyComponentSerializer;
import org.bukkit.craftbukkit.CraftServer;
import net.kyori.adventure.text.Component;
import java.util.function.Consumer;
import org.checkerframework.checker.nullness.qual.NonNull;
import org.checkerframework.framework.qual.DefaultQualifier;
import org.bukkit.craftbukkit.command.ServerCommandSender;

@DefaultQualifier(NonNull.class)
public final class FeedbackForwardingSender extends ServerCommandSender
{
    private final Consumer<? super Component> feedback;
    private final CraftServer server;
    
    public FeedbackForwardingSender(final Consumer<? super Component> feedback, final CraftServer server) {
        super(((ServerCommandSender)server.getConsoleSender()).perm);
        this.server = server;
        this.feedback = feedback;
    }
    
    @Override
    public void sendMessage(final String message) {
        this.sendMessage(LegacyComponentSerializer.legacySection().deserialize(message));
    }
    
    @Override
    public void sendMessage(final String... messages) {
        for (final String message : messages) {
            this.sendMessage(message);
        }
    }
    
    @Override
    public void sendMessage(final Identity identity, final Component message, final MessageType type) {
        this.feedback.accept(message);
    }
    
    @Override
    public String getName() {
        return "FeedbackForwardingSender";
    }
    
    @Override
    public Component name() {
        return Component.text(this.getName());
    }
    
    @Override
    public boolean isOp() {
        return true;
    }
    
    @Override
    public void setOp(final boolean value) {
        throw new UnsupportedOperationException("Cannot change operator status of " + this.getClass().getName());
    }
    
    public CommandSourceStack asVanilla() {
        final ServerLevel respawnDimension = this.server.getServer().findRespawnDimension();
        return new CommandSourceStack(new Source(this), (respawnDimension == null) ? Vec3.ZERO : Vec3.atLowerCornerOf(respawnDimension.getRespawnData().pos()), Vec2.ZERO, respawnDimension, LevelBasedPermissionSet.OWNER, this.getName(), net.minecraft.network.chat.Component.literal(this.getName()), this.server.getServer(), null);
    }
    
    record Source(FeedbackForwardingSender sender) implements CommandSource {
        @Override
        public void sendSystemMessage(final net.minecraft.network.chat.Component message) {
            this.sender.sendMessage(Identity.nil(), PaperAdventure.asAdventure(message));
        }
        
        @Override
        public boolean acceptsSuccess() {
            return true;
        }
        
        @Override
        public boolean acceptsFailure() {
            return true;
        }
        
        @Override
        public boolean shouldInformAdmins() {
            return false;
        }
        
        @Override
        public CommandSender getBukkitSender(final CommandSourceStack stack) {
            return this.sender;
        }
    }
}
