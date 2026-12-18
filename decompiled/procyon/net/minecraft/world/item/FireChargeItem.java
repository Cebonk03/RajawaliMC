// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.item;

import net.minecraft.world.level.block.state.StateHolder;
import net.minecraft.core.dispenser.BlockSource;
import net.minecraft.world.level.block.DispenserBlock;
import net.minecraft.world.entity.projectile.hurtingprojectile.SmallFireball;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.core.Direction;
import net.minecraft.core.Position;
import net.minecraft.util.RandomSource;
import net.minecraft.sounds.SoundSource;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.core.Holder;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.entity.Entity;
import org.bukkit.craftbukkit.event.CraftEventFactory;
import org.bukkit.event.block.BlockIgniteEvent;
import net.minecraft.world.level.block.BaseFireBlock;
import net.minecraft.world.level.block.CandleCakeBlock;
import net.minecraft.world.level.block.CandleBlock;
import net.minecraft.world.level.block.CampfireBlock;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.context.UseOnContext;

public class FireChargeItem extends Item implements ProjectileItem
{
    public FireChargeItem(final Properties properties) {
        super(properties);
    }
    
    @Override
    public InteractionResult useOn(final UseOnContext context) {
        final Level level = context.getLevel();
        BlockPos clickedPos = context.getClickedPos();
        final BlockState blockState = level.getBlockState(clickedPos);
        boolean flag = false;
        if (!CampfireBlock.canLight(blockState) && !CandleBlock.canLight(blockState) && !CandleCakeBlock.canLight(blockState)) {
            clickedPos = clickedPos.relative(context.getClickedFace());
            if (BaseFireBlock.canBePlacedAt(level, clickedPos, context.getHorizontalDirection())) {
                if (CraftEventFactory.callBlockIgniteEvent(level, clickedPos, BlockIgniteEvent.IgniteCause.FIREBALL, context.getPlayer()).isCancelled()) {
                    if (!context.getPlayer().getAbilities().instabuild) {
                        context.getItemInHand().shrink(1);
                    }
                    return InteractionResult.PASS;
                }
                this.playSound(level, clickedPos);
                level.setBlockAndUpdate(clickedPos, BaseFireBlock.getState(level, clickedPos));
                level.gameEvent(context.getPlayer(), GameEvent.BLOCK_PLACE, clickedPos);
                flag = true;
            }
        }
        else {
            if (CraftEventFactory.callBlockIgniteEvent(level, clickedPos, BlockIgniteEvent.IgniteCause.FIREBALL, context.getPlayer()).isCancelled()) {
                if (!context.getPlayer().getAbilities().instabuild) {
                    context.getItemInHand().shrink(1);
                }
                return InteractionResult.PASS;
            }
            this.playSound(level, clickedPos);
            level.setBlockAndUpdate(clickedPos, ((StateHolder<O, BlockState>)blockState).setValue((Property<Comparable>)BlockStateProperties.LIT, true));
            level.gameEvent(context.getPlayer(), GameEvent.BLOCK_CHANGE, clickedPos);
            flag = true;
        }
        if (flag) {
            context.getItemInHand().shrink(1);
            return InteractionResult.SUCCESS;
        }
        return InteractionResult.FAIL;
    }
    
    private void playSound(final Level level, final BlockPos pos) {
        final RandomSource random = level.getRandom();
        level.playSound(null, pos, SoundEvents.FIRECHARGE_USE, SoundSource.BLOCKS, 1.0f, (random.nextFloat() - random.nextFloat()) * 0.2f + 1.0f);
    }
    
    @Override
    public Projectile asProjectile(final Level level, final Position pos, final ItemStack stack, final Direction direction) {
        final RandomSource random = level.getRandom();
        final double d = random.triangle(direction.getStepX(), 0.11485000000000001);
        final double d2 = random.triangle(direction.getStepY(), 0.11485000000000001);
        final double d3 = random.triangle(direction.getStepZ(), 0.11485000000000001);
        final Vec3 vec3 = new Vec3(d, d2, d3);
        final SmallFireball smallFireball = new SmallFireball(level, pos.x(), pos.y(), pos.z(), vec3.normalize());
        smallFireball.setItem(stack);
        return smallFireball;
    }
    
    @Override
    public void shoot(final Projectile projectile, final double x, final double y, final double z, final float velocity, final float inaccuracy) {
    }
    
    @Override
    public DispenseConfig createDispenseConfig() {
        return DispenseConfig.builder().positionFunction((source, direction) -> DispenserBlock.getDispensePosition(source, 1.0, Vec3.ZERO)).uncertainty(6.6666665f).power(1.0f).overrideDispenseEvent(1018).build();
    }
}
