// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.entity;

import java.util.function.Function;
import net.minecraft.util.ExtraCodecs;
import net.minecraft.util.Util;
import java.util.HashMap;
import com.mojang.serialization.Codec;
import java.util.Map;

record DropChances(Map<EquipmentSlot, Float> byEquipment) {
    public static final float DEFAULT_EQUIPMENT_DROP_CHANCE = 0.085f;
    public static final float PRESERVE_ITEM_DROP_CHANCE_THRESHOLD = 1.0f;
    public static final int PRESERVE_ITEM_DROP_CHANCE = 2;
    public static final DropChances DEFAULT;
    public static final Codec<DropChances> CODEC;
    
    private static Map<EquipmentSlot, Float> filterDefaultValues(final Map<EquipmentSlot, Float> chances) {
        final Map<EquipmentSlot, Float> map = new HashMap<EquipmentSlot, Float>(chances);
        map.values().removeIf(chance -> chance == 0.085f);
        return map;
    }
    
    private static Map<EquipmentSlot, Float> toEnumMap(final Map<EquipmentSlot, Float> chances) {
        return Util.makeEnumMap(EquipmentSlot.class, equipmentSlot -> chances.getOrDefault(equipmentSlot, 0.085f));
    }
    
    public DropChances withGuaranteedDrop(final EquipmentSlot slot) {
        return this.withEquipmentChance(slot, 2.0f);
    }
    
    public DropChances withEquipmentChance(final EquipmentSlot slot, final float chance) {
        if (chance < 0.0f) {
            throw new IllegalArgumentException("Tried to set invalid equipment chance " + chance + " for " + String.valueOf(slot));
        }
        return (this.byEquipment(slot) == chance) ? this : new DropChances(Util.makeEnumMap(EquipmentSlot.class, equipmentSlot -> (equipmentSlot == slot) ? chance : this.byEquipment(equipmentSlot)));
    }
    
    public float byEquipment(final EquipmentSlot slot) {
        return this.byEquipment.getOrDefault(slot, 0.085f);
    }
    
    public boolean isPreserved(final EquipmentSlot slot) {
        return this.byEquipment(slot) > 1.0f;
    }
    
    static {
        DEFAULT = new DropChances(Util.makeEnumMap(EquipmentSlot.class, equipmentSlot -> 0.085f));
        CODEC = Codec.unboundedMap(EquipmentSlot.CODEC, ExtraCodecs.NON_NEGATIVE_FLOAT).xmap((Function<? super Object, ?>)DropChances::toEnumMap, (Function<? super Object, ?>)DropChances::filterDefaultValues).xmap((Function<? super Object, ? extends DropChances>)DropChances::new, (Function<? super DropChances, ?>)DropChances::byEquipment);
    }
}
