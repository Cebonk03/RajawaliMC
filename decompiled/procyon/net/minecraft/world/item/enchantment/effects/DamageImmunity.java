// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.item.enchantment.effects;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.Codec;

record DamageImmunity() {
    public static final DamageImmunity INSTANCE;
    public static final Codec<DamageImmunity> CODEC;
    
    static {
        INSTANCE = new DamageImmunity();
        CODEC = MapCodec.unitCodec(DamageImmunity.INSTANCE);
    }
}
