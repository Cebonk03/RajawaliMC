// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.block;

import java.util.function.BiFunction;
import com.mojang.datafixers.kinds.Applicative;
import net.minecraft.core.registries.BuiltInRegistries;
import com.mojang.datafixers.kinds.App;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.ScheduledTickAccess;
import net.minecraft.world.level.LevelReader;
import net.minecraft.tags.FluidTags;
import net.minecraft.core.Vec3i;
import net.minecraft.core.Direction;
import org.bukkit.craftbukkit.block.CraftBlockState;
import org.bukkit.event.Event;
import org.bukkit.event.block.BlockFormEvent;
import net.minecraft.world.level.LevelAccessor;
import org.bukkit.craftbukkit.block.CraftBlockStates;
import net.minecraft.world.item.context.BlockPlaceContext;
import org.bukkit.craftbukkit.event.CraftEventFactory;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.entity.item.FallingBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockBehaviour;
import com.mojang.serialization.MapCodec;

public class ConcretePowderBlock extends FallingBlock
{
    public static final MapCodec<ConcretePowderBlock> CODEC;
    private final Block concrete;
    
    public MapCodec<ConcretePowderBlock> codec() {
        return ConcretePowderBlock.CODEC;
    }
    
    public ConcretePowderBlock(final Block concrete, final Properties properties) {
        super(properties);
        this.concrete = concrete;
    }
    
    @Override
    public void onLand(final Level level, final BlockPos pos, final BlockState state, final BlockState replaceableState, final FallingBlockEntity fallingBlock) {
        if (shouldSolidify(level, pos, replaceableState)) {
            CraftEventFactory.handleBlockFormEvent(level, pos, this.concrete.defaultBlockState(), 3);
        }
    }
    
    @Override
    public BlockState getStateForPlacement(final BlockPlaceContext context) {
        final Level level = context.getLevel();
        final BlockPos clickedPos = context.getClickedPos();
        final BlockState blockState = level.getBlockState(clickedPos);
        if (!shouldSolidify(level, clickedPos, blockState)) {
            return super.getStateForPlacement(context);
        }
        final CraftBlockState craftBlockState = CraftBlockStates.getBlockState(level, clickedPos);
        craftBlockState.setData(this.concrete.defaultBlockState());
        final BlockFormEvent event = new BlockFormEvent(craftBlockState.getBlock(), craftBlockState);
        level.getServer().server.getPluginManager().callEvent(event);
        if (!event.isCancelled()) {
            return craftBlockState.getHandle();
        }
        return super.getStateForPlacement(context);
    }
    
    private static boolean shouldSolidify(final BlockGetter level, final BlockPos pos, final BlockState state) {
        return canSolidify(state) || touchesLiquid(level, pos);
    }
    
    private static boolean touchesLiquid(final BlockGetter level, final BlockPos pos) {
        boolean flag = false;
        final BlockPos.MutableBlockPos mutableBlockPos = pos.mutable();
        for (final Direction direction : Direction.VALUES) {
            BlockState blockState = level.getBlockState(mutableBlockPos);
            if (direction != Direction.DOWN || canSolidify(blockState)) {
                mutableBlockPos.setWithOffset(pos, direction);
                blockState = level.getBlockState(mutableBlockPos);
                if (canSolidify(blockState) && !blockState.isFaceSturdy(level, pos, direction.getOpposite())) {
                    flag = true;
                    break;
                }
            }
        }
        return flag;
    }
    
    private static boolean canSolidify(final BlockState state) {
        return state.getFluidState().is(FluidTags.WATER);
    }
    
    @Override
    protected BlockState updateShape(final BlockState state, final LevelReader level, final ScheduledTickAccess scheduledTickAccess, final BlockPos pos, final Direction direction, final BlockPos neighborPos, final BlockState neighborState, final RandomSource random) {
        if (touchesLiquid(level, pos)) {
            if (!(level instanceof Level)) {
                return this.concrete.defaultBlockState();
            }
            final Level world1 = (Level)level;
            final CraftBlockState blockState = CraftBlockStates.getBlockState(world1, pos);
            blockState.setData(this.concrete.defaultBlockState());
            final BlockFormEvent event = new BlockFormEvent(blockState.getBlock(), blockState);
            world1.getCraftServer().getPluginManager().callEvent(event);
            if (!event.isCancelled()) {
                return blockState.getHandle();
            }
        }
        return super.updateShape(state, level, scheduledTickAccess, pos, direction, neighborPos, neighborState, random);
    }
    
    @Override
    public int getDustColor(final BlockState state, final BlockGetter level, final BlockPos pos) {
        return state.getMapColor(level, pos).col;
    }
    
    static {
        CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(BuiltInRegistries.BLOCK.byNameCodec().fieldOf("concrete").forGetter(concretePowderBlock -> concretePowderBlock.concrete), BlockBehaviour.propertiesCodec()).apply(instance, ConcretePowderBlock::new));
    }
}
