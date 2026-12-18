// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.block;

import net.minecraft.world.level.block.state.StateHolder;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import java.util.function.BiFunction;
import com.mojang.datafixers.kinds.Applicative;
import com.mojang.datafixers.kinds.App;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.world.level.block.state.StateDefinition;
import org.bukkit.event.Cancellable;
import java.util.Iterator;
import java.io.Serializable;
import org.bukkit.event.Event;
import org.bukkit.block.Block;
import org.bukkit.event.entity.EntityInteractEvent;
import net.minecraft.world.level.LevelAccessor;
import org.bukkit.craftbukkit.block.CraftBlock;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemStack;
import net.minecraft.core.Direction;
import org.bukkit.craftbukkit.event.CraftEventFactory;
import com.universeprojects.api.fenix.InteractSource;
import org.bukkit.event.block.Action;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Entity;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.properties.BlockSetType;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import com.mojang.serialization.MapCodec;

public class PressurePlateBlock extends BasePressurePlateBlock
{
    public static final MapCodec<PressurePlateBlock> CODEC;
    public static final BooleanProperty POWERED;
    
    public MapCodec<PressurePlateBlock> codec() {
        return PressurePlateBlock.CODEC;
    }
    
    protected PressurePlateBlock(final BlockSetType type, final Properties properties) {
        super(properties, type);
        this.registerDefaultState(((StateHolder<O, BlockState>)super.stateDefinition.any()).setValue((Property<Comparable>)PressurePlateBlock.POWERED, false));
    }
    
    @Override
    protected int getSignalForState(final BlockState state) {
        return state.getValue((Property<Boolean>)PressurePlateBlock.POWERED) ? 15 : 0;
    }
    
    @Override
    protected BlockState setSignalForState(final BlockState state, final int strength) {
        return ((StateHolder<O, BlockState>)state).setValue((Property<Comparable>)PressurePlateBlock.POWERED, strength > 0);
    }
    
    @Override
    protected int getSignalStrength(final Level level, final BlockPos pos) {
        final Class<? extends Entity> clazz = switch (super.type.pressurePlateSensitivity()) {
            default -> throw new MatchException(null, null);
            case EVERYTHING -> Entity.class;
            case MOBS -> LivingEntity.class;
        };
        for (final Entity entity : BasePressurePlateBlock.getEntities(level, BasePressurePlateBlock.TOUCH_AABB.move(pos), clazz)) {
            if (this.getSignalForState(level.getBlockState(pos)) == 0) {
                Cancellable cancellable;
                if (entity instanceof final Player player) {
                    cancellable = CraftEventFactory.callPlayerInteractEvent(player, Action.PHYSICAL, pos, null, null, null, InteractSource.PRESSURE_PLATE);
                }
                else {
                    cancellable = new EntityInteractEvent(entity.getBukkitEntity(), CraftBlock.at(level, pos));
                    level.getCraftServer().getPluginManager().callEvent((Event)cancellable);
                }
                if (cancellable.isCancelled()) {
                    continue;
                }
            }
            return 15;
        }
        return 0;
    }
    
    @Override
    protected void createBlockStateDefinition(final StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(PressurePlateBlock.POWERED);
    }
    
    static {
        CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(BlockSetType.CODEC.fieldOf("block_set_type").forGetter(pressurePlate -> pressurePlate.type), BlockBehaviour.propertiesCodec()).apply(instance, PressurePlateBlock::new));
        POWERED = BlockStateProperties.POWERED;
    }
}
