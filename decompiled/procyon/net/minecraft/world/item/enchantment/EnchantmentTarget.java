// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.item.enchantment;

import com.mojang.serialization.Codec;
import net.minecraft.util.StringRepresentable;

public enum EnchantmentTarget implements StringRepresentable
{
    ATTACKER("attacker"), 
    DAMAGING_ENTITY("damaging_entity"), 
    VICTIM("victim");
    
    public static final Codec<EnchantmentTarget> CODEC;
    private final String id;
    
    private EnchantmentTarget(final String id) {
        this.id = id;
    }
    
    @Override
    public String getSerializedName() {
        return this.id;
    }
    
    static {
        CODEC = StringRepresentable.fromEnum(EnchantmentTarget::values);
    }
}
