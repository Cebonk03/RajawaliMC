/*
 * Decompiled with CFR 0.152.
 */
package io.papermc.paper.datacomponent.item;

import io.papermc.paper.datacomponent.item.BlockItemDataProperties;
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

public record PaperBlockItemDataProperties(BlockItemStateProperties impl) implements BlockItemDataProperties,
Handleable<BlockItemStateProperties>
{
    private static transient /* synthetic */ String nJKKehOjtE = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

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

    @Override
    public BlockItemStateProperties getHandle() {
        return this.impl;
    }

    static final class BuilderImpl
    implements BlockItemDataProperties.Builder {
        private final Map<String, String> properties = new Object2ObjectOpenHashMap<String, String>();
        private static transient /* synthetic */ String qrhrfCmHmS = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

        BuilderImpl() {
        }

        @Override
        public BlockItemDataProperties build() {
            if (this.properties.isEmpty()) {
                return new PaperBlockItemDataProperties(BlockItemStateProperties.EMPTY);
            }
            return new PaperBlockItemDataProperties(new BlockItemStateProperties(new Object2ObjectOpenHashMap<String, String>(this.properties)));
        }
    }
}

