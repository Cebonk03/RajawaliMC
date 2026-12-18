// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.entity;

import net.minecraft.world.item.ItemStack;

public class Crackiness
{
    public static final Crackiness GOLEM;
    public static final Crackiness WOLF_ARMOR;
    private final float fractionLow;
    private final float fractionMedium;
    private final float fractionHigh;
    
    private Crackiness(final float fractionLow, final float fractionMedium, final float fractionHigh) {
        this.fractionLow = fractionLow;
        this.fractionMedium = fractionMedium;
        this.fractionHigh = fractionHigh;
    }
    
    public Level byFraction(final float fraction) {
        if (fraction < this.fractionHigh) {
            return Level.HIGH;
        }
        if (fraction < this.fractionMedium) {
            return Level.MEDIUM;
        }
        return (fraction < this.fractionLow) ? Level.LOW : Level.NONE;
    }
    
    public Level byDamage(final ItemStack stack) {
        return stack.isDamageableItem() ? this.byDamage(stack.getDamageValue(), stack.getMaxDamage()) : Level.NONE;
    }
    
    public Level byDamage(final int damage, final int durability) {
        return this.byFraction((durability - damage) / (float)durability);
    }
    
    static {
        GOLEM = new Crackiness(0.75f, 0.5f, 0.25f);
        WOLF_ARMOR = new Crackiness(0.95f, 0.69f, 0.32f);
    }
    
    public enum Level
    {
        NONE, 
        LOW, 
        MEDIUM, 
        HIGH;
    }
}
