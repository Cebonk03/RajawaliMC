// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.craftbukkit.block;

import org.bukkit.block.BlockState;
import net.minecraft.world.level.BaseCommandBlock;
import io.papermc.paper.adventure.PaperAdventure;
import net.kyori.adventure.text.Component;
import org.bukkit.craftbukkit.util.CraftChatMessage;
import org.bukkit.Location;
import org.bukkit.World;
import io.papermc.paper.commands.PaperCommandBlockHolder;
import org.bukkit.block.CommandBlock;
import net.minecraft.world.level.block.entity.CommandBlockEntity;

public class CraftCommandBlock extends CraftBlockEntityState<CommandBlockEntity> implements CommandBlock, PaperCommandBlockHolder
{
    public CraftCommandBlock(final World world, final CommandBlockEntity blockEntity) {
        super(world, blockEntity);
    }
    
    protected CraftCommandBlock(final CraftCommandBlock state, final Location location) {
        super(state, location);
    }
    
    @Override
    public String getCommand() {
        return this.getSnapshot().getCommandBlock().getCommand();
    }
    
    @Override
    public void setCommand(final String command) {
        this.getSnapshot().getCommandBlock().setCommand((command != null) ? command : "");
    }
    
    @Override
    public String getName() {
        return CraftChatMessage.fromComponent(this.getSnapshot().getCommandBlock().getName());
    }
    
    @Override
    public void setName(final String name) {
        this.getSnapshot().getCommandBlock().setCustomName(CraftChatMessage.fromStringOrNull((name != null) ? name : "@"));
    }
    
    @Override
    public CraftCommandBlock copy() {
        return new CraftCommandBlock(this, null);
    }
    
    @Override
    public CraftCommandBlock copy(final Location location) {
        return new CraftCommandBlock(this, location);
    }
    
    @Override
    public Component name() {
        return PaperAdventure.asAdventure(this.getSnapshot().getCommandBlock().getName());
    }
    
    @Override
    public void name(final Component name) {
        this.getSnapshot().getCommandBlock().setCustomName((name == null) ? net.minecraft.network.chat.Component.literal("@") : PaperAdventure.asVanilla(name));
    }
    
    @Override
    public BaseCommandBlock getCommandBlockHandle() {
        return this.getSnapshot().getCommandBlock();
    }
}
