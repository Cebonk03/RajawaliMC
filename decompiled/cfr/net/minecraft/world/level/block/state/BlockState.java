/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.world.level.block.state;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import it.unimi.dsi.fastutil.objects.Reference2ObjectArrayMap;
import java.util.function.Function;
import javax.annotation.Nullable;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.properties.Property;
import org.bukkit.Material;
import org.bukkit.craftbukkit.block.CraftBlockType;
import org.bukkit.craftbukkit.block.data.CraftBlockData;

public class BlockState
extends BlockBehaviour.BlockStateBase {
    public static final Codec<BlockState> CODEC = BlockState.codec(BuiltInRegistries.BLOCK.byNameCodec(), Block::defaultBlockState).stable();
    @Nullable
    Material cachedMaterial;
    public Function<BlockState, CraftBlockData> cachedCraftBlockData;
    private static transient /* synthetic */ String sRpIuRgiPR = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    public final Material getBukkitMaterial() {
        if (this.cachedMaterial == null) {
            this.cachedMaterial = CraftBlockType.minecraftToBukkit(this.getBlock());
        }
        return this.cachedMaterial;
    }

    public BlockState(Block owner, Reference2ObjectArrayMap<Property<?>, Comparable<?>> values, MapCodec<BlockState> propertiesCodec) {
        super(owner, values, propertiesCodec);
    }

    @Override
    protected BlockState asState() {
        return this;
    }
}

