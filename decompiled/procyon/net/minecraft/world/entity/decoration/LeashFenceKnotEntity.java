// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.entity.decoration;

import net.minecraft.world.level.ItemLike;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;
import net.minecraft.network.protocol.game.ClientboundAddEntityPacket;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.Packet;
import net.minecraft.server.level.ServerEntity;
import org.apache.commons.lang3.mutable.MutableBoolean;
import net.minecraft.tags.BlockTags;
import org.bukkit.event.entity.EntityRemoveEvent;
import java.util.Iterator;
import net.minecraft.core.Holder;
import net.minecraft.world.level.gameevent.GameEvent;
import org.bukkit.craftbukkit.event.CraftEventFactory;
import net.minecraft.world.entity.Leashable;
import net.minecraft.world.item.Items;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.Entity;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.phys.AABB;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.entity.EntityType;

public class LeashFenceKnotEntity extends BlockAttachedEntity
{
    public static final double OFFSET_Y = 0.375;
    
    public LeashFenceKnotEntity(final EntityType<? extends LeashFenceKnotEntity> type, final Level level) {
        super(type, level);
    }
    
    public LeashFenceKnotEntity(final Level level, final BlockPos pos) {
        super(EntityType.LEASH_KNOT, level, pos);
        this.setPos(pos.getX(), pos.getY(), pos.getZ());
    }
    
    @Override
    protected void defineSynchedData(final SynchedEntityData.Builder builder) {
    }
    
    @Override
    protected void recalculateBoundingBox() {
        this.setPosRaw(super.pos.getX() + 0.5, super.pos.getY() + 0.375, super.pos.getZ() + 0.5);
        final double d = this.getType().getWidth() / 2.0;
        final double d2 = this.getType().getHeight();
        this.setBoundingBox(new AABB(this.getX() - d, this.getY(), this.getZ() - d, this.getX() + d, this.getY() + d2, this.getZ() + d));
    }
    
    @Override
    public boolean shouldRenderAtSqrDistance(final double distance) {
        return distance < 1024.0;
    }
    
    @Override
    public void dropItem(final ServerLevel level, final Entity entity) {
        this.playSound(SoundEvents.LEAD_UNTIED, 1.0f, 1.0f);
    }
    
    @Override
    protected void addAdditionalSaveData(final ValueOutput output) {
    }
    
    @Override
    protected void readAdditionalSaveData(final ValueInput input) {
    }
    
    @Override
    public InteractionResult interact(final Player player, final InteractionHand hand) {
        if (this.level().isClientSide()) {
            return InteractionResult.SUCCESS;
        }
        if (player.getItemInHand(hand).is(Items.SHEARS)) {
            final InteractionResult interactionResult = super.interact(player, hand);
            if (interactionResult instanceof final InteractionResult.Success success) {
                if (success.wasItemInteraction()) {
                    return interactionResult;
                }
            }
        }
        boolean flag = false;
        for (final Leashable leashable : Leashable.leashableLeashedTo(player)) {
            if (leashable.canHaveALeashAttachedTo(this) && CraftEventFactory.handlePlayerLeashEntityEvent(leashable, this, player, hand)) {
                leashable.setLeashedTo(this, true);
                flag = true;
            }
        }
        boolean flag2 = false;
        if (!flag && !player.isSecondaryUseActive()) {
            for (final Leashable leashable2 : Leashable.leashableLeashedTo(this)) {
                if (leashable2.canHaveALeashAttachedTo(player) && CraftEventFactory.handlePlayerLeashEntityEvent(leashable2, player, player, hand)) {
                    leashable2.setLeashedTo(player, true);
                    flag2 = true;
                }
            }
        }
        if (!flag && !flag2) {
            return super.interact(player, hand);
        }
        this.gameEvent(GameEvent.BLOCK_ATTACH, player);
        this.playSound(SoundEvents.LEAD_TIED);
        return InteractionResult.SUCCESS;
    }
    
    @Override
    public void notifyLeasheeRemoved(final Leashable leashHolder) {
        if (Leashable.leashableLeashedTo(this).isEmpty()) {
            this.discard(EntityRemoveEvent.Cause.DROP);
        }
    }
    
    @Override
    public boolean survives() {
        return this.level().getBlockState(super.pos).is(BlockTags.FENCES);
    }
    
    public static LeashFenceKnotEntity getOrCreateKnot(final Level level, final BlockPos pos) {
        return getOrCreateKnot(level, pos, null);
    }
    
    public static LeashFenceKnotEntity getOrCreateKnot(final Level level, final BlockPos pos, final MutableBoolean created) {
        final int x = pos.getX();
        final int y = pos.getY();
        final int z = pos.getZ();
        for (final LeashFenceKnotEntity leashFenceKnotEntity : level.getEntitiesOfClass(LeashFenceKnotEntity.class, new AABB(x - 1.0, y - 1.0, z - 1.0, x + 1.0, y + 1.0, z + 1.0))) {
            if (leashFenceKnotEntity.getPos().equals(pos)) {
                return leashFenceKnotEntity;
            }
        }
        final LeashFenceKnotEntity leashFenceKnotEntity2 = new LeashFenceKnotEntity(level, pos);
        if (level.addFreshEntity(leashFenceKnotEntity2) && created != null) {
            created.setTrue();
        }
        return leashFenceKnotEntity2;
    }
    
    public void playPlacementSound() {
        this.playSound(SoundEvents.LEAD_TIED, 1.0f, 1.0f);
    }
    
    @Override
    public Packet<ClientGamePacketListener> getAddEntityPacket(final ServerEntity entity) {
        return new ClientboundAddEntityPacket(this, 0, this.getPos());
    }
    
    @Override
    public Vec3 getRopeHoldPosition(final float partialTick) {
        return this.getPosition(partialTick).add(0.0, 0.2, 0.0);
    }
    
    @Override
    public ItemStack getPickResult() {
        return new ItemStack(Items.LEAD);
    }
}
