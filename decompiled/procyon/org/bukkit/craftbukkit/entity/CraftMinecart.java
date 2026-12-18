// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.craftbukkit.entity;

import com.google.common.base.Preconditions;
import org.jetbrains.annotations.NotNull;
import net.kyori.adventure.util.TriState;
import org.bukkit.craftbukkit.block.data.CraftBlockData;
import org.bukkit.block.data.BlockData;
import net.minecraft.world.level.block.state.BlockState;
import java.util.function.Function;
import java.util.Optional;
import org.bukkit.material.MaterialData;
import org.bukkit.craftbukkit.util.CraftMagicNumbers;
import org.bukkit.Material;
import org.bukkit.util.Vector;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.vehicle.minecart.AbstractMinecart;
import org.bukkit.craftbukkit.CraftServer;
import org.bukkit.entity.Minecart;

public abstract class CraftMinecart extends CraftVehicle implements Minecart
{
    public CraftMinecart(final CraftServer server, final AbstractMinecart entity) {
        super(server, entity);
    }
    
    @Override
    public AbstractMinecart getHandle() {
        return (AbstractMinecart)super.entity;
    }
    
    @Override
    public void setDamage(final double damage) {
        this.getHandle().setDamage((float)damage);
    }
    
    @Override
    public double getDamage() {
        return this.getHandle().getDamage();
    }
    
    @Override
    public double getMaxSpeed() {
        return this.getHandle().getBehavior().getMaxSpeed((ServerLevel)this.getHandle().level());
    }
    
    @Override
    public void setMaxSpeed(final double speed) {
        if (speed >= 0.0) {
            this.getHandle().maxSpeed = speed;
        }
    }
    
    @Override
    public boolean isSlowWhenEmpty() {
        return this.getHandle().slowWhenEmpty;
    }
    
    @Override
    public void setSlowWhenEmpty(final boolean slow) {
        this.getHandle().slowWhenEmpty = slow;
    }
    
    @Override
    public Vector getFlyingVelocityMod() {
        return this.getHandle().getFlyingVelocityMod();
    }
    
    @Override
    public void setFlyingVelocityMod(final Vector flying) {
        this.getHandle().setFlyingVelocityMod(flying);
    }
    
    @Override
    public Vector getDerailedVelocityMod() {
        return this.getHandle().getDerailedVelocityMod();
    }
    
    @Override
    public void setDerailedVelocityMod(final Vector derailed) {
        this.getHandle().setDerailedVelocityMod(derailed);
    }
    
    @Override
    public Material getMinecartMaterial() {
        return CraftMagicNumbers.getMaterial(this.getHandle().getDropItem());
    }
    
    @Override
    public void setDisplayBlock(final MaterialData material) {
        this.getHandle().setCustomDisplayBlockState(Optional.ofNullable(material).map((Function<? super MaterialData, ? extends BlockState>)CraftMagicNumbers::getBlock));
    }
    
    @Override
    public void setDisplayBlockData(final BlockData blockData) {
        this.getHandle().setCustomDisplayBlockState(Optional.ofNullable(blockData).map(data -> ((CraftBlockData)data).getState()));
    }
    
    @Override
    public MaterialData getDisplayBlock() {
        final BlockState state = this.getHandle().getDisplayBlockState();
        return CraftMagicNumbers.getMaterial(state);
    }
    
    @Override
    public BlockData getDisplayBlockData() {
        final BlockState state = this.getHandle().getDisplayBlockState();
        return CraftBlockData.fromData(state);
    }
    
    @Override
    public void setDisplayBlockOffset(final int offset) {
        this.getHandle().setDisplayOffset(offset);
    }
    
    @Override
    public int getDisplayBlockOffset() {
        return this.getHandle().getDisplayOffset();
    }
    
    @NotNull
    @Override
    public TriState getFrictionState() {
        return this.getHandle().frictionState;
    }
    
    @Override
    public void setFrictionState(@NotNull final TriState state) {
        Preconditions.checkArgument(state != null, (Object)"state may not be null");
        this.getHandle().frictionState = state;
    }
}
