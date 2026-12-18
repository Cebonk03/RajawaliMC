// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.block;

import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.core.Direction;
import net.minecraft.world.entity.InsideBlockEffectType;
import org.bukkit.block.Block;
import io.papermc.paper.event.entity.EntityInsideBlockEvent;
import net.minecraft.world.level.LevelAccessor;
import org.bukkit.craftbukkit.block.CraftBlock;
import net.minecraft.world.entity.InsideBlockEffectApplier;
import net.minecraft.world.level.Level;
import net.minecraft.world.entity.Entity;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.core.cauldron.CauldronInteraction;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.phys.shapes.VoxelShape;
import com.mojang.serialization.MapCodec;

public class LavaCauldronBlock extends AbstractCauldronBlock
{
    public static final MapCodec<LavaCauldronBlock> CODEC;
    private static final VoxelShape SHAPE_INSIDE;
    private static final VoxelShape FILLED_SHAPE;
    
    public MapCodec<LavaCauldronBlock> codec() {
        return LavaCauldronBlock.CODEC;
    }
    
    public LavaCauldronBlock(final Properties properties) {
        super(properties, CauldronInteraction.LAVA);
    }
    
    @Override
    protected double getContentHeight(final BlockState state) {
        return 0.9375;
    }
    
    @Override
    public boolean isFull(final BlockState state) {
        return true;
    }
    
    @Override
    protected VoxelShape getEntityInsideCollisionShape(final BlockState state, final BlockGetter level, final BlockPos pos, final Entity entity) {
        return LavaCauldronBlock.FILLED_SHAPE;
    }
    
    @Override
    protected void entityInside(final BlockState state, final Level level, final BlockPos pos, final Entity entity, final InsideBlockEffectApplier effectApplier, final boolean pastEdges) {
        if (!new EntityInsideBlockEvent(entity.getBukkitEntity(), CraftBlock.at(level, pos)).callEvent()) {
            return;
        }
        final BlockPos savedPos = pos.immutable();
        effectApplier.apply(InsideBlockEffectType.CLEAR_FREEZE);
        effectApplier.apply(InsideBlockEffectType.LAVA_IGNITE);
        effectApplier.runAfter(InsideBlockEffectType.LAVA_IGNITE, ignitedEntity -> ignitedEntity.lavaHurt(savedPos));
    }
    
    @Override
    protected int getAnalogOutputSignal(final BlockState state, final Level level, final BlockPos pos, final Direction direction) {
        return 3;
    }
    
    static {
        CODEC = BlockBehaviour.simpleCodec(LavaCauldronBlock::new);
        SHAPE_INSIDE = Block.column(12.0, 4.0, 15.0);
        FILLED_SHAPE = Shapes.or(AbstractCauldronBlock.SHAPE, LavaCauldronBlock.SHAPE_INSIDE);
    }
}
