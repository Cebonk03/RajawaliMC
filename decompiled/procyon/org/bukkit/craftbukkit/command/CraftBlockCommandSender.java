// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.craftbukkit.command;

import org.bukkit.permissions.ServerOperator;
import io.papermc.paper.adventure.PaperAdventure;
import net.kyori.adventure.audience.MessageType;
import net.kyori.adventure.identity.Identity;
import net.minecraft.network.chat.Component;
import org.bukkit.craftbukkit.util.CraftChatMessage;
import net.minecraft.world.level.LevelAccessor;
import org.bukkit.craftbukkit.block.CraftBlock;
import org.bukkit.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.commands.CommandSourceStack;
import org.bukkit.permissions.PermissibleBase;
import org.bukkit.command.BlockCommandSender;

public class CraftBlockCommandSender extends ServerCommandSender implements BlockCommandSender
{
    private static final PermissibleBase SHARED_PERM;
    private final CommandSourceStack block;
    private final BlockEntity blockEntity;
    
    public CraftBlockCommandSender(final CommandSourceStack commandBlockListenerAbstract, final BlockEntity blockEntity) {
        super(CraftBlockCommandSender.SHARED_PERM);
        this.block = commandBlockListenerAbstract;
        this.blockEntity = blockEntity;
    }
    
    @Override
    public Block getBlock() {
        return CraftBlock.at(this.blockEntity.getLevel(), this.blockEntity.getBlockPos());
    }
    
    @Override
    public void sendMessage(final String message) {
        for (final Component component : CraftChatMessage.fromString(message)) {
            this.block.source.sendSystemMessage(component);
        }
    }
    
    @Override
    public void sendMessage(final String... messages) {
        for (final String message : messages) {
            this.sendMessage(message);
        }
    }
    
    @Override
    public String getName() {
        return this.block.getTextName();
    }
    
    @Override
    public void sendMessage(final Identity identity, final net.kyori.adventure.text.Component message, final MessageType type) {
        this.block.source.sendSystemMessage(PaperAdventure.asVanilla(message));
    }
    
    @Override
    public net.kyori.adventure.text.Component name() {
        return PaperAdventure.asAdventure(this.block.getDisplayName());
    }
    
    @Override
    public boolean isOp() {
        return CraftBlockCommandSender.SHARED_PERM.isOp();
    }
    
    @Override
    public void setOp(final boolean value) {
        CraftBlockCommandSender.SHARED_PERM.setOp(value);
    }
    
    public CommandSourceStack getWrapper() {
        return this.block;
    }
    
    static {
        SHARED_PERM = new PermissibleBase(new ServerOperator() {
            @Override
            public boolean isOp() {
                return true;
            }
            
            @Override
            public void setOp(final boolean value) {
                throw new UnsupportedOperationException("Cannot change operator status of a block");
            }
        });
    }
}
