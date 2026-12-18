/*
 * Decompiled with CFR 0.152.
 */
package org.bukkit.craftbukkit.block;

import io.papermc.paper.adventure.PaperAdventure;
import io.papermc.paper.commands.PaperCommandBlockHolder;
import net.minecraft.network.chat.Component;
import net.minecraft.world.level.BaseCommandBlock;
import net.minecraft.world.level.block.entity.CommandBlockEntity;
import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.block.CommandBlock;
import org.bukkit.craftbukkit.block.CraftBlockEntityState;
import org.bukkit.craftbukkit.util.CraftChatMessage;

public class CraftCommandBlock
extends CraftBlockEntityState<CommandBlockEntity>
implements CommandBlock,
PaperCommandBlockHolder {
    private static transient /* synthetic */ String ArSxrsKLlE = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    public CraftCommandBlock(World world, CommandBlockEntity blockEntity) {
        super(world, blockEntity);
    }

    protected CraftCommandBlock(CraftCommandBlock state, Location location) {
        super(state, location);
    }

    @Override
    public String getCommand() {
        return ((CommandBlockEntity)this.getSnapshot()).getCommandBlock().getCommand();
    }

    @Override
    public void setCommand(String command) {
        ((CommandBlockEntity)this.getSnapshot()).getCommandBlock().setCommand(command != null ? command : "");
    }

    @Override
    public String getName() {
        return CraftChatMessage.fromComponent(((CommandBlockEntity)this.getSnapshot()).getCommandBlock().getName());
    }

    @Override
    public void setName(String name) {
        ((CommandBlockEntity)this.getSnapshot()).getCommandBlock().setCustomName(CraftChatMessage.fromStringOrNull(name != null ? name : "@"));
    }

    @Override
    public CraftCommandBlock copy() {
        return new CraftCommandBlock(this, null);
    }

    @Override
    public CraftCommandBlock copy(Location location) {
        return new CraftCommandBlock(this, location);
    }

    @Override
    public net.kyori.adventure.text.Component name() {
        return PaperAdventure.asAdventure(((CommandBlockEntity)this.getSnapshot()).getCommandBlock().getName());
    }

    @Override
    public void name(net.kyori.adventure.text.Component name) {
        ((CommandBlockEntity)this.getSnapshot()).getCommandBlock().setCustomName(name == null ? Component.literal("@") : PaperAdventure.asVanilla(name));
    }

    @Override
    public BaseCommandBlock getCommandBlockHandle() {
        return ((CommandBlockEntity)this.getSnapshot()).getCommandBlock();
    }
}

