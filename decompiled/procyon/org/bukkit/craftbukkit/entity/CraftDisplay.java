// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.craftbukkit.entity;

import net.minecraft.util.Brightness;
import org.bukkit.Color;
import org.joml.Matrix4fc;
import org.joml.Matrix4f;
import org.joml.Quaternionfc;
import org.joml.Vector3fc;
import com.google.common.base.Preconditions;
import org.joml.Quaternionf;
import org.joml.Vector3f;
import org.bukkit.util.Transformation;
import net.minecraft.world.entity.Entity;
import org.bukkit.craftbukkit.CraftServer;
import org.bukkit.entity.Display;

public class CraftDisplay extends CraftEntity implements Display
{
    public CraftDisplay(final CraftServer server, final net.minecraft.world.entity.Display entity) {
        super(server, entity);
    }
    
    @Override
    public net.minecraft.world.entity.Display getHandle() {
        return (net.minecraft.world.entity.Display)super.entity;
    }
    
    @Override
    public Transformation getTransformation() {
        final com.mojang.math.Transformation nms = net.minecraft.world.entity.Display.createTransformation(this.getHandle().getEntityData());
        return new Transformation(new Vector3f(nms.getTranslation()), new Quaternionf(nms.getLeftRotation()), new Vector3f(nms.getScale()), new Quaternionf(nms.getRightRotation()));
    }
    
    @Override
    public void setTransformation(final Transformation transformation) {
        Preconditions.checkArgument(transformation != null, (Object)"Transformation cannot be null");
        this.getHandle().setTransformation(new com.mojang.math.Transformation(transformation.getTranslation(), transformation.getLeftRotation(), transformation.getScale(), transformation.getRightRotation()));
    }
    
    @Override
    public void setTransformationMatrix(final Matrix4f transformationMatrix) {
        Preconditions.checkArgument(transformationMatrix != null, (Object)"Transformation matrix cannot be null");
        this.getHandle().setTransformation(new com.mojang.math.Transformation(transformationMatrix));
    }
    
    @Override
    public int getInterpolationDuration() {
        return this.getHandle().getTransformationInterpolationDuration();
    }
    
    @Override
    public void setInterpolationDuration(final int duration) {
        this.getHandle().setTransformationInterpolationDuration(duration);
    }
    
    @Override
    public int getTeleportDuration() {
        return this.getHandle().getEntityData().get(net.minecraft.world.entity.Display.DATA_POS_ROT_INTERPOLATION_DURATION_ID);
    }
    
    @Override
    public void setTeleportDuration(final int duration) {
        Preconditions.checkArgument(duration >= 0 && duration <= 59, "duration (%s) cannot be lower than 0 or higher than 59", duration);
        this.getHandle().getEntityData().set(net.minecraft.world.entity.Display.DATA_POS_ROT_INTERPOLATION_DURATION_ID, duration);
    }
    
    @Override
    public float getViewRange() {
        return this.getHandle().getViewRange();
    }
    
    @Override
    public void setViewRange(final float range) {
        this.getHandle().setViewRange(range);
    }
    
    @Override
    public float getShadowRadius() {
        return this.getHandle().getShadowRadius();
    }
    
    @Override
    public void setShadowRadius(final float radius) {
        this.getHandle().setShadowRadius(radius);
    }
    
    @Override
    public float getShadowStrength() {
        return this.getHandle().getShadowStrength();
    }
    
    @Override
    public void setShadowStrength(final float strength) {
        this.getHandle().setShadowStrength(strength);
    }
    
    @Override
    public float getDisplayWidth() {
        return this.getHandle().getWidth();
    }
    
    @Override
    public void setDisplayWidth(final float width) {
        this.getHandle().setWidth(width);
    }
    
    @Override
    public float getDisplayHeight() {
        return this.getHandle().getHeight();
    }
    
    @Override
    public void setDisplayHeight(final float height) {
        this.getHandle().setHeight(height);
    }
    
    @Override
    public int getInterpolationDelay() {
        return this.getHandle().getTransformationInterpolationDelay();
    }
    
    @Override
    public void setInterpolationDelay(final int ticks) {
        this.getHandle().setTransformationInterpolationDelay(ticks);
    }
    
    @Override
    public Billboard getBillboard() {
        return Billboard.valueOf(this.getHandle().getBillboardConstraints().name());
    }
    
    @Override
    public void setBillboard(final Billboard billboard) {
        Preconditions.checkArgument(billboard != null, (Object)"Billboard cannot be null");
        this.getHandle().setBillboardConstraints(net.minecraft.world.entity.Display.BillboardConstraints.valueOf(billboard.name()));
    }
    
    @Override
    public Color getGlowColorOverride() {
        final int color = this.getHandle().getGlowColorOverride();
        return (color == -1) ? null : Color.fromRGB(color & 0xFFFFFF);
    }
    
    @Override
    public void setGlowColorOverride(final Color color) {
        if (color == null) {
            this.getHandle().setGlowColorOverride(-1);
        }
        else {
            this.getHandle().setGlowColorOverride(color.asRGB());
        }
    }
    
    @Override
    public Brightness getBrightness() {
        final net.minecraft.util.Brightness nms = this.getHandle().getBrightnessOverride();
        return (nms != null) ? new Brightness(nms.block(), nms.sky()) : null;
    }
    
    @Override
    public void setBrightness(final Brightness brightness) {
        if (brightness != null) {
            this.getHandle().setBrightnessOverride(new net.minecraft.util.Brightness(brightness.getBlockLight(), brightness.getSkyLight()));
        }
        else {
            this.getHandle().setBrightnessOverride(null);
        }
    }
}
