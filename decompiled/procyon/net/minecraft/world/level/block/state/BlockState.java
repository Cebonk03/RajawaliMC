// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.block.state;

import net.minecraft.core.registries.BuiltInRegistries;
import com.mojang.serialization.MapCodec;
import net.minecraft.world.level.block.state.properties.Property;
import it.unimi.dsi.fastutil.objects.Reference2ObjectArrayMap;
import net.minecraft.world.level.block.Block;
import org.bukkit.craftbukkit.block.CraftBlockType;
import org.bukkit.craftbukkit.block.data.CraftBlockData;
import java.util.function.Function;
import javax.annotation.Nullable;
import org.bukkit.Material;
import com.mojang.serialization.Codec;

public class BlockState extends BlockBehaviour.BlockStateBase
{
    public static final Codec<BlockState> CODEC;
    @Nullable
    Material cachedMaterial;
    public Function<BlockState, CraftBlockData> cachedCraftBlockData;
    
    public final Material getBukkitMaterial() {
        if (this.cachedMaterial == null) {
            this.cachedMaterial = CraftBlockType.minecraftToBukkit(this.getBlock());
        }
        return this.cachedMaterial;
    }
    
    public BlockState(final Block owner, final Reference2ObjectArrayMap<Property<?>, Comparable<?>> values, final MapCodec<BlockState> propertiesCodec) {
        super(owner, values, propertiesCodec);
    }
    
    @Override
    protected BlockState asState() {
        return this;
    }
    
    static {
        CODEC = StateHolder.codec(BuiltInRegistries.BLOCK.byNameCodec(), Block::defaultBlockState).stable();
    }
}
