// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.entity.vehicle.minecart;

import net.minecraft.world.level.block.state.StateHolder;
import net.minecraft.network.syncher.SyncedDataHolder;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.AbstractFurnaceBlock;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.Item;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.world.level.Level;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.phys.Vec3;
import net.minecraft.network.syncher.EntityDataAccessor;

public class MinecartFurnace extends AbstractMinecart
{
    public static final EntityDataAccessor<Boolean> DATA_ID_FUEL;
    private static final int FUEL_TICKS_PER_ITEM = 3600;
    private static final int MAX_FUEL_TICKS = 32000;
    private static final short DEFAULT_FUEL = 0;
    private static final Vec3 DEFAULT_PUSH;
    public int fuel;
    public Vec3 push;
    
    public MinecartFurnace(final EntityType<? extends MinecartFurnace> type, final Level level) {
        super(type, level);
        this.fuel = 0;
        this.push = MinecartFurnace.DEFAULT_PUSH;
    }
    
    @Override
    public boolean isFurnace() {
        return true;
    }
    
    @Override
    protected void defineSynchedData(final SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(MinecartFurnace.DATA_ID_FUEL, false);
    }
    
    @Override
    public void tick() {
        super.tick();
        if (!this.level().isClientSide()) {
            if (this.fuel > 0) {
                --this.fuel;
            }
            if (this.fuel <= 0) {
                this.push = Vec3.ZERO;
            }
            this.setHasFuel(this.fuel > 0);
        }
        if (this.hasFuel() && super.random.nextInt(4) == 0) {
            this.level().addParticle(ParticleTypes.LARGE_SMOKE, this.getX(), this.getY() + 0.8, this.getZ(), 0.0, 0.0, 0.0);
        }
    }
    
    @Override
    protected double getMaxSpeed(final ServerLevel level) {
        return this.isInWater() ? (super.getMaxSpeed(level) * 0.75) : (super.getMaxSpeed(level) * 0.5);
    }
    
    @Override
    public Item getDropItem() {
        return Items.FURNACE_MINECART;
    }
    
    @Override
    public ItemStack getPickResult() {
        return new ItemStack(Items.FURNACE_MINECART);
    }
    
    @Override
    protected Vec3 applyNaturalSlowdown(final Vec3 speed) {
        Vec3 vec3;
        if (this.push.lengthSqr() > 1.0E-7) {
            this.push = this.calculateNewPushAlong(speed);
            vec3 = speed.multiply(0.8, 0.0, 0.8).add(this.push);
            if (this.isInWater()) {
                vec3 = vec3.scale(0.1);
            }
        }
        else {
            vec3 = speed.multiply(0.98, 0.0, 0.98);
        }
        return super.applyNaturalSlowdown(vec3);
    }
    
    private Vec3 calculateNewPushAlong(final Vec3 speed) {
        final double d = 1.0E-4;
        final double d2 = 0.001;
        return (this.push.horizontalDistanceSqr() > 1.0E-4 && speed.horizontalDistanceSqr() > 0.001) ? this.push.projectedOn(speed).normalize().scale(this.push.length()) : this.push;
    }
    
    @Override
    public InteractionResult interact(final Player player, final InteractionHand hand) {
        final ItemStack itemInHand = player.getItemInHand(hand);
        if (this.addFuel(player.position(), itemInHand)) {
            itemInHand.consume(1, player);
        }
        return InteractionResult.SUCCESS;
    }
    
    public boolean addFuel(final Vec3 pos, final ItemStack stack) {
        if (stack.is(ItemTags.FURNACE_MINECART_FUEL) && this.fuel + 3600 <= 32000) {
            this.fuel += 3600;
            if (this.fuel > 0) {
                this.push = this.position().subtract(pos).horizontal();
            }
            return true;
        }
        return false;
    }
    
    @Override
    protected void addAdditionalSaveData(final ValueOutput output) {
        super.addAdditionalSaveData(output);
        output.putDouble("PushX", this.push.x);
        output.putDouble("PushZ", this.push.z);
        output.putShort("Fuel", (short)this.fuel);
    }
    
    @Override
    protected void readAdditionalSaveData(final ValueInput input) {
        super.readAdditionalSaveData(input);
        final double doubleOr = input.getDoubleOr("PushX", MinecartFurnace.DEFAULT_PUSH.x);
        final double doubleOr2 = input.getDoubleOr("PushZ", MinecartFurnace.DEFAULT_PUSH.z);
        this.push = new Vec3(doubleOr, 0.0, doubleOr2);
        this.fuel = input.getShortOr("Fuel", (short)0);
    }
    
    protected boolean hasFuel() {
        return super.entityData.get(MinecartFurnace.DATA_ID_FUEL);
    }
    
    protected void setHasFuel(final boolean hasFuel) {
        super.entityData.set(MinecartFurnace.DATA_ID_FUEL, hasFuel);
    }
    
    @Override
    public BlockState getDefaultDisplayBlockState() {
        return ((StateHolder<O, BlockState>)((StateHolder<O, BlockState>)Blocks.FURNACE.defaultBlockState()).setValue(AbstractFurnaceBlock.FACING, Direction.NORTH)).setValue((Property<Comparable>)AbstractFurnaceBlock.LIT, this.hasFuel());
    }
    
    static {
        DATA_ID_FUEL = SynchedEntityData.defineId(MinecartFurnace.class, EntityDataSerializers.BOOLEAN);
        DEFAULT_PUSH = Vec3.ZERO;
    }
}
