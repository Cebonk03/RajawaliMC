// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.entity;

import net.minecraft.world.scores.PlayerTeam;

record ConversionParams(ConversionType type, boolean keepEquipment, boolean preserveCanPickUpLoot, PlayerTeam team) {
    public static ConversionParams single(final Mob mob, final boolean keepEquipment, final boolean preserveCanPickUpLoot) {
        return new ConversionParams(ConversionType.SINGLE, keepEquipment, preserveCanPickUpLoot, mob.getTeam());
    }
    
    @FunctionalInterface
    public interface CancellingAfterConversion<T extends Mob>
    {
        boolean finalizeConversionOrCancel(final T p0);
    }
    
    @FunctionalInterface
    public interface AfterConversion<T extends Mob>
    {
        void finalizeConversion(final T p0);
    }
}
