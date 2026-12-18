// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.craftbukkit.entity;

import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Leashable;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.animal.fish.WaterAnimal;
import net.minecraft.world.entity.animal.Bucketable;
import net.minecraft.world.entity.animal.fish.AbstractFish;
import org.bukkit.DyeColor;
import net.minecraft.world.entity.animal.fish.AbstractSchoolingFish;
import org.bukkit.craftbukkit.CraftServer;
import org.bukkit.entity.TropicalFish;
import io.papermc.paper.entity.PaperSchoolableFish;

public class CraftTropicalFish extends PaperSchoolableFish implements TropicalFish
{
    public CraftTropicalFish(final CraftServer server, final net.minecraft.world.entity.animal.fish.TropicalFish entity) {
        super(server, entity);
    }
    
    @Override
    public net.minecraft.world.entity.animal.fish.TropicalFish getHandle() {
        return (net.minecraft.world.entity.animal.fish.TropicalFish)super.entity;
    }
    
    @Override
    public DyeColor getPatternColor() {
        return getPatternColor(this.getHandle().getPackedVariant());
    }
    
    @Override
    public void setPatternColor(final DyeColor color) {
        this.getHandle().setPackedVariant(getData(color, this.getBodyColor(), this.getPattern()));
    }
    
    @Override
    public DyeColor getBodyColor() {
        return getBodyColor(this.getHandle().getPackedVariant());
    }
    
    @Override
    public void setBodyColor(final DyeColor color) {
        this.getHandle().setPackedVariant(getData(this.getPatternColor(), color, this.getPattern()));
    }
    
    @Override
    public Pattern getPattern() {
        return getPattern(this.getHandle().getPackedVariant());
    }
    
    @Override
    public void setPattern(final Pattern pattern) {
        this.getHandle().setPackedVariant(getData(this.getPatternColor(), this.getBodyColor(), pattern));
    }
    
    public static int getData(final DyeColor patternColor, final DyeColor bodyColor, final Pattern type) {
        final net.minecraft.world.entity.animal.fish.TropicalFish.Pattern pattern = net.minecraft.world.entity.animal.fish.TropicalFish.Pattern.valueOf(type.name());
        return patternColor.getWoolData() << 24 | bodyColor.getWoolData() << 16 | pattern.getPackedId();
    }
    
    public static DyeColor getPatternColor(final int data) {
        return DyeColor.getByWoolData((byte)(data >> 24 & 0xFF));
    }
    
    public static DyeColor getBodyColor(final int data) {
        return DyeColor.getByWoolData((byte)(data >> 16 & 0xFF));
    }
    
    public static Pattern getPattern(final int data) {
        return Pattern.valueOf(net.minecraft.world.entity.animal.fish.TropicalFish.getPattern(data).name());
    }
}
