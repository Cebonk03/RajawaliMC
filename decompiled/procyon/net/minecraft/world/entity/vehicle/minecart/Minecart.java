// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.entity.vehicle.minecart;

import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.Item;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.entity.EntityType;

public class Minecart extends AbstractMinecart
{
    private float rotationOffset;
    private float playerRotationOffset;
    
    public Minecart(final EntityType<?> type, final Level level) {
        super(type, level);
    }
    
    @Override
    public InteractionResult interact(final Player player, final InteractionHand hand) {
        if (player.isSecondaryUseActive() || this.isVehicle() || (!this.level().isClientSide() && !player.startRiding(this))) {
            return InteractionResult.PASS;
        }
        this.playerRotationOffset = this.rotationOffset;
        if (!this.level().isClientSide()) {
            return player.startRiding(this) ? InteractionResult.CONSUME : InteractionResult.PASS;
        }
        return InteractionResult.SUCCESS;
    }
    
    @Override
    public Item getDropItem() {
        return Items.MINECART;
    }
    
    @Override
    public ItemStack getPickResult() {
        return new ItemStack(Items.MINECART);
    }
    
    @Override
    public void activateMinecart(final ServerLevel level, final int x, final int y, final int z, final boolean receivingPower) {
        if (receivingPower) {
            if (this.isVehicle()) {
                this.ejectPassengers();
            }
            if (this.getHurtTime() == 0) {
                this.setHurtDir(-this.getHurtDir());
                this.setHurtTime(10);
                this.setDamage(50.0f);
                this.markHurt();
            }
        }
    }
    
    @Override
    public boolean isRideable() {
        return true;
    }
    
    @Override
    public void tick() {
        final double d = this.getYRot();
        final Vec3 vec3 = this.position();
        super.tick();
        final double d2 = (this.getYRot() - d) % 360.0;
        if (this.level().isClientSide() && vec3.distanceTo(this.position()) > 0.01) {
            this.rotationOffset += (float)d2;
            this.rotationOffset %= 360.0f;
        }
    }
    
    @Override
    protected void positionRider(final Entity passenger, final MoveFunction callback) {
        super.positionRider(passenger, callback);
        if (this.level().isClientSide() && passenger instanceof Player) {
            final Player player = (Player)passenger;
            if (player.shouldRotateWithMinecart() && AbstractMinecart.useExperimentalMovement(this.level())) {
                final float f = (float)Mth.rotLerp(0.5, this.playerRotationOffset, this.rotationOffset);
                player.setYRot(player.getYRot() - (f - this.playerRotationOffset));
                this.playerRotationOffset = f;
            }
        }
    }
}
