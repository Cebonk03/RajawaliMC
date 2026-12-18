package org.bukkit.craftbukkit.block;

import io.papermc.paper.adventure.PaperAdventure;
import io.papermc.paper.commands.PaperCommandBlockHolder;
import net.kyori.adventure.text.Component;
import net.minecraft.world.level.BaseCommandBlock;
import net.minecraft.world.level.block.entity.CommandBlockEntity;
import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.block.CommandBlock;
import org.bukkit.craftbukkit.util.CraftChatMessage;

public class CraftCommandBlock extends CraftBlockEntityState<CommandBlockEntity> implements CommandBlock, PaperCommandBlockHolder {
   public CraftCommandBlock(World world, CommandBlockEntity blockEntity) {
      super(world, blockEntity);
   }

   protected CraftCommandBlock(CraftCommandBlock state, Location location) {
      super(state, location);
   }

   @Override
   public String getCommand() {
      return this.getSnapshot().getCommandBlock().getCommand();
   }

   @Override
   public void setCommand(String command) {
      this.getSnapshot().getCommandBlock().setCommand(command != null ? command : "");
   }

   @Override
   public String getName() {
      return CraftChatMessage.fromComponent(this.getSnapshot().getCommandBlock().getName());
   }

   @Override
   public void setName(String name) {
      this.getSnapshot().getCommandBlock().setCustomName(CraftChatMessage.fromStringOrNull(name != null ? name : "@"));
   }

   public CraftCommandBlock copy() {
      return new CraftCommandBlock(this, null);
   }

   public CraftCommandBlock copy(Location location) {
      return new CraftCommandBlock(this, location);
   }

   @Override
   public Component name() {
      return PaperAdventure.asAdventure(this.getSnapshot().getCommandBlock().getName());
   }

   @Override
   public void name(Component name) {
      this.getSnapshot().getCommandBlock().setCustomName(name == null ? net.minecraft.network.chat.Component.literal("@") : PaperAdventure.asVanilla(name));
   }

   @Override
   public BaseCommandBlock getCommandBlockHandle() {
      return this.getSnapshot().getCommandBlock();
   }
}
