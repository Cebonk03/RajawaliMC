// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.block;

import net.minecraft.world.level.redstone.Orientation;
import net.minecraft.world.level.LevelAccessor;
import org.bukkit.craftbukkit.event.CraftEventFactory;
import net.minecraft.world.level.LightLayer;
import net.minecraft.util.RandomSource;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.attribute.EnvironmentAttributes;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.tags.EnchantmentTags;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.BlockBehaviour;
import com.mojang.serialization.MapCodec;

public class IceBlock extends HalfTransparentBlock
{
    public static final MapCodec<IceBlock> CODEC;
    
    public MapCodec<? extends IceBlock> codec() {
        return IceBlock.CODEC;
    }
    
    public IceBlock(final Properties properties) {
        super(properties);
    }
    
    public static BlockState meltsInto() {
        return Blocks.WATER.defaultBlockState();
    }
    
    @Override
    public void playerDestroy(final Level level, final Player player, final BlockPos pos, final BlockState state, final BlockEntity blockEntity, final ItemStack stack, final boolean includeDrops, final boolean dropExp) {
        super.playerDestroy(level, player, pos, state, blockEntity, stack, includeDrops, dropExp);
        this.afterDestroy(level, pos, stack);
    }
    
    public void afterDestroy(final Level level, final BlockPos pos, final ItemStack stack) {
        if (!EnchantmentHelper.hasTag(stack, EnchantmentTags.PREVENTS_ICE_MELTING)) {
            if (level.environmentAttributes().getValue(EnvironmentAttributes.WATER_EVAPORATES, pos)) {
                level.removeBlock(pos, false);
                return;
            }
            final BlockState blockState = level.getBlockState(pos.below());
            if (blockState.blocksMotion() || blockState.liquid()) {
                level.setBlockAndUpdate(pos, meltsInto());
            }
        }
    }
    
    @Override
    protected void randomTick(final BlockState state, final ServerLevel level, final BlockPos pos, final RandomSource random) {
        if (level.getBrightness(LightLayer.BLOCK, pos) > 11 - state.getLightBlock()) {
            this.melt(state, level, pos);
        }
    }
    
    protected void melt(final BlockState state, final Level level, final BlockPos pos) {
        final boolean waterEvaporates = level.environmentAttributes().getValue(EnvironmentAttributes.WATER_EVAPORATES, pos);
        if (CraftEventFactory.callBlockFadeEvent(level, pos, waterEvaporates ? Blocks.AIR.defaultBlockState() : Blocks.WATER.defaultBlockState()).isCancelled()) {
            return;
        }
        if (waterEvaporates) {
            level.removeBlock(pos, false);
        }
        else {
            level.setBlockAndUpdate(pos, meltsInto());
            level.neighborChanged(pos, meltsInto().getBlock(), null);
        }
    }
    
    static {
        CODEC = BlockBehaviour.simpleCodec(IceBlock::new);
    }
}
