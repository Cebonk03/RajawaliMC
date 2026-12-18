// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.block;

import net.minecraft.world.entity.Relative;
import org.bukkit.event.player.PlayerTeleportEvent;
import java.util.Set;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.entity.projectile.throwableitemprojectile.ThrownEnderpearl;
import net.minecraft.world.level.portal.TeleportTransition;
import net.minecraft.server.level.ServerLevel;
import org.bukkit.event.entity.EntityPortalEnterEvent;
import org.bukkit.PortalType;
import net.minecraft.core.Vec3i;
import org.bukkit.craftbukkit.util.CraftLocation;
import org.bukkit.block.Block;
import io.papermc.paper.event.entity.EntityInsideBlockEvent;
import net.minecraft.world.level.LevelAccessor;
import org.bukkit.craftbukkit.block.CraftBlock;
import net.minecraft.world.entity.InsideBlockEffectApplier;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.LevelReader;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.TheEndGatewayBlockEntity;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.state.BlockBehaviour;
import com.mojang.serialization.MapCodec;

public class EndGatewayBlock extends BaseEntityBlock implements Portal
{
    public static final MapCodec<EndGatewayBlock> CODEC;
    
    public MapCodec<EndGatewayBlock> codec() {
        return EndGatewayBlock.CODEC;
    }
    
    protected EndGatewayBlock(final Properties properties) {
        super(properties);
    }
    
    @Override
    public BlockEntity newBlockEntity(final BlockPos pos, final BlockState state) {
        return new TheEndGatewayBlockEntity(pos, state);
    }
    
    @Override
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(final Level level, final BlockState state, final BlockEntityType<T> blockEntityType) {
        return BaseEntityBlock.createTickerHelper(blockEntityType, BlockEntityType.END_GATEWAY, level.isClientSide() ? TheEndGatewayBlockEntity::beamAnimationTick : TheEndGatewayBlockEntity::portalTick);
    }
    
    @Override
    public void animateTick(final BlockState state, final Level level, final BlockPos pos, final RandomSource random) {
        final BlockEntity blockEntity = level.getBlockEntity(pos);
        if (blockEntity instanceof final TheEndGatewayBlockEntity theEndGatewayBlockEntity) {
            for (int particleAmount = theEndGatewayBlockEntity.getParticleAmount(), i = 0; i < particleAmount; ++i) {
                double d = pos.getX() + random.nextDouble();
                final double d2 = pos.getY() + random.nextDouble();
                double d3 = pos.getZ() + random.nextDouble();
                double d4 = (random.nextDouble() - 0.5) * 0.5;
                final double d5 = (random.nextDouble() - 0.5) * 0.5;
                double d6 = (random.nextDouble() - 0.5) * 0.5;
                final int i2 = random.nextInt(2) * 2 - 1;
                if (random.nextBoolean()) {
                    d3 = pos.getZ() + 0.5 + 0.25 * i2;
                    d6 = random.nextFloat() * 2.0f * i2;
                }
                else {
                    d = pos.getX() + 0.5 + 0.25 * i2;
                    d4 = random.nextFloat() * 2.0f * i2;
                }
                level.addParticle(ParticleTypes.PORTAL, d, d2, d3, d4, d5, d6);
            }
        }
    }
    
    @Override
    protected ItemStack getCloneItemStack(final LevelReader level, final BlockPos pos, final BlockState state, final boolean includeData) {
        return ItemStack.EMPTY;
    }
    
    @Override
    protected boolean canBeReplaced(final BlockState state, final Fluid fluid) {
        return false;
    }
    
    @Override
    protected void entityInside(final BlockState state, final Level level, final BlockPos pos, final Entity entity, final InsideBlockEffectApplier effectApplier, final boolean pastEdges) {
        if (!new EntityInsideBlockEvent(entity.getBukkitEntity(), CraftBlock.at(level, pos)).callEvent()) {
            return;
        }
        if (entity.canUsePortal(false) && !level.isClientSide()) {
            final BlockEntity blockEntity = level.getBlockEntity(pos);
            if (blockEntity instanceof final TheEndGatewayBlockEntity theEndGatewayBlockEntity) {
                if (!theEndGatewayBlockEntity.isCoolingDown()) {
                    final EntityPortalEnterEvent event = new EntityPortalEnterEvent(entity.getBukkitEntity(), CraftLocation.toBukkit(pos, level), PortalType.END_GATEWAY);
                    if (!event.callEvent()) {
                        return;
                    }
                    entity.setAsInsidePortal(this, pos);
                    TheEndGatewayBlockEntity.triggerCooldown(level, pos, state, theEndGatewayBlockEntity);
                }
            }
        }
    }
    
    @Override
    public TeleportTransition getPortalDestination(final ServerLevel level, final Entity entity, final BlockPos pos) {
        final BlockEntity blockEntity = level.getBlockEntity(pos);
        if (!(blockEntity instanceof TheEndGatewayBlockEntity)) {
            return null;
        }
        final TheEndGatewayBlockEntity theEndGatewayBlockEntity = (TheEndGatewayBlockEntity)blockEntity;
        final Vec3 portalPosition = theEndGatewayBlockEntity.getPortalPosition(level, pos);
        if (portalPosition == null) {
            return null;
        }
        return (entity instanceof ThrownEnderpearl) ? new TeleportTransition(level, portalPosition, Vec3.ZERO, 0.0f, 0.0f, Set.of(), TeleportTransition.PLACE_PORTAL_TICKET, PlayerTeleportEvent.TeleportCause.END_GATEWAY) : new TeleportTransition(level, portalPosition, Vec3.ZERO, 0.0f, 0.0f, Relative.union(Relative.DELTA, Relative.ROTATION), TeleportTransition.PLACE_PORTAL_TICKET, PlayerTeleportEvent.TeleportCause.END_GATEWAY);
    }
    
    @Override
    protected RenderShape getRenderShape(final BlockState state) {
        return RenderShape.INVISIBLE;
    }
    
    static {
        CODEC = BlockBehaviour.simpleCodec(EndGatewayBlock::new);
    }
}
