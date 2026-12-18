// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.block;

import net.minecraft.world.level.block.state.StateHolder;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import com.mojang.datafixers.util.Function3;
import com.mojang.datafixers.kinds.Applicative;
import com.mojang.serialization.Codec;
import com.mojang.datafixers.kinds.App;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.world.level.block.state.StateDefinition;
import org.bukkit.event.Cancellable;
import java.util.Iterator;
import net.minecraft.util.Mth;
import org.bukkit.event.Event;
import org.bukkit.block.Block;
import org.bukkit.event.entity.EntityInteractEvent;
import net.minecraft.world.level.LevelAccessor;
import org.bukkit.craftbukkit.block.CraftBlock;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemStack;
import net.minecraft.core.Direction;
import org.bukkit.craftbukkit.event.CraftEventFactory;
import org.bukkit.event.block.Action;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.Entity;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.properties.BlockSetType;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import com.mojang.serialization.MapCodec;

public class WeightedPressurePlateBlock extends BasePressurePlateBlock
{
    public static final MapCodec<WeightedPressurePlateBlock> CODEC;
    public static final IntegerProperty POWER;
    private final int maxWeight;
    
    public MapCodec<WeightedPressurePlateBlock> codec() {
        return WeightedPressurePlateBlock.CODEC;
    }
    
    protected WeightedPressurePlateBlock(final int maxWeight, final BlockSetType type, final Properties properties) {
        super(properties, type);
        this.registerDefaultState(((StateHolder<O, BlockState>)super.stateDefinition.any()).setValue((Property<Comparable>)WeightedPressurePlateBlock.POWER, 0));
        this.maxWeight = maxWeight;
    }
    
    @Override
    protected int getSignalStrength(final Level level, final BlockPos pos) {
        int min = 0;
        for (final Entity entity : BasePressurePlateBlock.getEntities(level, BasePressurePlateBlock.TOUCH_AABB.move(pos), Entity.class)) {
            Cancellable cancellable;
            if (entity instanceof final Player player) {
                cancellable = CraftEventFactory.callPlayerInteractEvent(player, Action.PHYSICAL, pos, null, null, null);
            }
            else {
                cancellable = new EntityInteractEvent(entity.getBukkitEntity(), CraftBlock.at(level, pos));
                level.getCraftServer().getPluginManager().callEvent((Event)cancellable);
            }
            if (!cancellable.isCancelled()) {
                ++min;
            }
        }
        if (min > 0) {
            final float f = Math.min(this.maxWeight, min) / (float)this.maxWeight;
            return Mth.ceil(f * 15.0f);
        }
        return 0;
    }
    
    @Override
    protected int getSignalForState(final BlockState state) {
        return state.getValue((Property<Integer>)WeightedPressurePlateBlock.POWER);
    }
    
    @Override
    protected BlockState setSignalForState(final BlockState state, final int strength) {
        return ((StateHolder<O, BlockState>)state).setValue((Property<Comparable>)WeightedPressurePlateBlock.POWER, strength);
    }
    
    @Override
    protected int getPressedTime() {
        return 10;
    }
    
    @Override
    protected void createBlockStateDefinition(final StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(WeightedPressurePlateBlock.POWER);
    }
    
    static {
        CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(Codec.intRange(1, 1024).fieldOf("max_weight").forGetter(weightedPressurePlateBlock -> weightedPressurePlateBlock.maxWeight), BlockSetType.CODEC.fieldOf("block_set_type").forGetter(weightedPressurePlateBlock -> weightedPressurePlateBlock.type), BlockBehaviour.propertiesCodec()).apply(instance, WeightedPressurePlateBlock::new));
        POWER = BlockStateProperties.POWER;
    }
}
