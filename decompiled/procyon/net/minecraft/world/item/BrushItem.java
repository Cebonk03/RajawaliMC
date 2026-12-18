// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.item;

import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.entity.projectile.ProjectileUtil;
import net.minecraft.world.entity.EntitySelector;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.level.block.entity.BrushableBlockEntity;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.sounds.SoundSource;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.level.block.BrushableBlock;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.level.Level;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.context.UseOnContext;

public class BrushItem extends Item
{
    public static final int ANIMATION_DURATION = 10;
    private static final int USE_DURATION = 200;
    
    public BrushItem(final Properties properties) {
        super(properties);
    }
    
    @Override
    public InteractionResult useOn(final UseOnContext context) {
        final Player player = context.getPlayer();
        if (player != null && this.calculateHitResult(player).getType() == HitResult.Type.BLOCK) {
            player.startUsingItem(context.getHand());
        }
        return InteractionResult.CONSUME;
    }
    
    @Override
    public ItemUseAnimation getUseAnimation(final ItemStack stack) {
        return ItemUseAnimation.BRUSH;
    }
    
    @Override
    public int getUseDuration(final ItemStack stack, final LivingEntity entity) {
        return 200;
    }
    
    @Override
    public void onUseTick(final Level level, final LivingEntity livingEntity, final ItemStack stack, final int remainingUseDuration) {
        if (remainingUseDuration >= 0 && livingEntity instanceof Player) {
            final Player player = (Player)livingEntity;
            final HitResult hitResult = this.calculateHitResult(player);
            if (hitResult instanceof final BlockHitResult blockHitResult) {
                if (hitResult.getType() == HitResult.Type.BLOCK) {
                    final int i = this.getUseDuration(stack, livingEntity) - remainingUseDuration + 1;
                    final boolean flag = i % 10 == 5;
                    if (flag) {
                        final BlockPos blockPos = blockHitResult.getBlockPos();
                        final BlockState blockState = level.getBlockState(blockPos);
                        final HumanoidArm humanoidArm = (livingEntity.getUsedItemHand() == InteractionHand.MAIN_HAND) ? player.getMainArm() : player.getMainArm().getOpposite();
                        if (blockState.shouldSpawnTerrainParticles() && blockState.getRenderShape() != RenderShape.INVISIBLE) {
                            this.spawnDustParticles(level, blockHitResult, blockState, livingEntity.getViewVector(0.0f), humanoidArm);
                        }
                        final Block block = blockState.getBlock();
                        SoundEvent brushSound;
                        if (block instanceof final BrushableBlock brushableBlock) {
                            brushSound = brushableBlock.getBrushSound();
                        }
                        else {
                            brushSound = SoundEvents.BRUSH_GENERIC;
                        }
                        level.playSound(player, blockPos, brushSound, SoundSource.BLOCKS);
                        if (level instanceof final ServerLevel serverLevel) {
                            final BlockEntity blockEntity = level.getBlockEntity(blockPos);
                            if (blockEntity instanceof final BrushableBlockEntity brushableBlockEntity) {
                                final boolean flag2 = brushableBlockEntity.brush(level.getGameTime(), serverLevel, player, blockHitResult.getDirection(), stack);
                                if (flag2) {
                                    final EquipmentSlot equipmentSlot = stack.equals(player.getItemBySlot(EquipmentSlot.OFFHAND)) ? EquipmentSlot.OFFHAND : EquipmentSlot.MAINHAND;
                                    stack.hurtAndBreak(1, player, equipmentSlot);
                                }
                            }
                        }
                    }
                    return;
                }
            }
            livingEntity.releaseUsingItem();
        }
        else {
            livingEntity.releaseUsingItem();
        }
    }
    
    private HitResult calculateHitResult(final Player player) {
        return ProjectileUtil.getHitResultOnViewVector(player, EntitySelector.CAN_BE_PICKED, player.blockInteractionRange());
    }
    
    private void spawnDustParticles(final Level level, final BlockHitResult hitResult, final BlockState state, final Vec3 pos, final HumanoidArm arm) {
        final double d = 3.0;
        final int i = (arm == HumanoidArm.RIGHT) ? 1 : -1;
        final int randomInt = level.getRandom().nextInt(7, 12);
        final BlockParticleOption blockParticleOption = new BlockParticleOption(ParticleTypes.BLOCK, state);
        final Direction direction = hitResult.getDirection();
        final DustParticlesDelta dustParticlesDelta = DustParticlesDelta.fromDirection(pos, direction);
        final Vec3 location = hitResult.getLocation();
        for (int i2 = 0; i2 < randomInt; ++i2) {
            level.addParticle(blockParticleOption, location.x - ((direction == Direction.WEST) ? 1.0E-6f : 0.0f), location.y, location.z - ((direction == Direction.NORTH) ? 1.0E-6f : 0.0f), dustParticlesDelta.xd() * i * 3.0 * level.getRandom().nextDouble(), 0.0, dustParticlesDelta.zd() * i * 3.0 * level.getRandom().nextDouble());
        }
    }
    
    record DustParticlesDelta(double xd, double yd, double zd) {
        private static final double ALONG_SIDE_DELTA = 1.0;
        private static final double OUT_FROM_SIDE_DELTA = 0.1;
        
        public static DustParticlesDelta fromDirection(final Vec3 pos, final Direction direction) {
            final double d = 0.0;
            return switch (direction) {
                default -> throw new MatchException(null, null);
                case DOWN,  UP -> new DustParticlesDelta(pos.z(), 0.0, -pos.x());
                case NORTH -> new DustParticlesDelta(1.0, 0.0, -0.1);
                case SOUTH -> new DustParticlesDelta(-1.0, 0.0, 0.1);
                case WEST -> new DustParticlesDelta(-0.1, 0.0, -1.0);
                case EAST -> new DustParticlesDelta(0.1, 0.0, 1.0);
            };
        }
    }
}
