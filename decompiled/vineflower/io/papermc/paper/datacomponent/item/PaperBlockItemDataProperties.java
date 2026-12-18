package io.papermc.paper.datacomponent.item;

import it.unimi.dsi.fastutil.objects.Object2ObjectOpenHashMap;
import java.util.Map;
import net.minecraft.world.item.component.BlockItemStateProperties;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import org.bukkit.block.BlockType;
import org.bukkit.block.data.BlockData;
import org.bukkit.craftbukkit.block.CraftBlockType;
import org.bukkit.craftbukkit.block.data.CraftBlockData;
import org.bukkit.craftbukkit.util.Handleable;

public record PaperBlockItemDataProperties(BlockItemStateProperties impl) implements BlockItemDataProperties, Handleable<BlockItemStateProperties> {
   @Override
   public BlockData createBlockData(BlockType blockType) {
      Block block = CraftBlockType.bukkitToMinecraftNew(blockType);
      BlockState defaultState = block.defaultBlockState();
      return this.impl.apply(defaultState).createCraftBlockData();
   }

   @Override
   public BlockData applyTo(BlockData blockData) {
      BlockState state = ((CraftBlockData)blockData).getState();
      return this.impl.apply(state).createCraftBlockData();
   }

   public BlockItemStateProperties getHandle() {
      return this.impl;
   }

   static final class BuilderImpl implements BlockItemDataProperties.Builder {
      private final Map<String, String> properties = new Object2ObjectOpenHashMap<>();

      public BlockItemDataProperties build() {
         return this.properties.isEmpty()
            ? new PaperBlockItemDataProperties(BlockItemStateProperties.EMPTY)
            : new PaperBlockItemDataProperties(new BlockItemStateProperties(new Object2ObjectOpenHashMap<>(this.properties)));
      }
   }
}
