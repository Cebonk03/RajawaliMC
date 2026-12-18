// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.entity;

import java.util.function.Function;
import com.mojang.datafixers.util.Either;
import java.util.function.BiFunction;
import com.mojang.datafixers.kinds.Applicative;
import com.mojang.datafixers.kinds.App;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.Iterator;
import com.google.common.collect.Maps;
import java.util.List;
import com.mojang.serialization.Codec;
import java.util.Map;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.resources.ResourceKey;

record EquipmentTable(ResourceKey<LootTable> lootTable, Map<EquipmentSlot, Float> slotDropChances) {
    public static final Codec<Map<EquipmentSlot, Float>> DROP_CHANCES_CODEC;
    public static final Codec<EquipmentTable> CODEC;
    
    public EquipmentTable(final ResourceKey<LootTable> lootTable, final float dropChance) {
        this(lootTable, createForAllSlots(dropChance));
    }
    
    private static Map<EquipmentSlot, Float> createForAllSlots(final float dropChance) {
        return createForAllSlots(List.of(EquipmentSlot.values()), dropChance);
    }
    
    private static Map<EquipmentSlot, Float> createForAllSlots(final List<EquipmentSlot> equipmentSlots, final float dropChance) {
        final Map<EquipmentSlot, Float> map = (Map<EquipmentSlot, Float>)Maps.newHashMap();
        for (final EquipmentSlot equipmentSlot : equipmentSlots) {
            map.put(equipmentSlot, dropChance);
        }
        return map;
    }
    
    static {
        DROP_CHANCES_CODEC = Codec.either(Codec.FLOAT, (Codec<Object>)Codec.unboundedMap(EquipmentSlot.CODEC, Codec.FLOAT)).xmap(either -> either.map(EquipmentTable::createForAllSlots, Function.identity()), map -> {
            final boolean flag = map.values().stream().distinct().count() == 1L;
            boolean flag2 = true;
            final EquipmentSlot[] values = EquipmentSlot.VALUES;
            final int length = values.length;
            int i = 0;
            while (i < length) {
                final EquipmentSlot slot = values[i];
                if (!map.containsKey(slot)) {
                    flag2 = false;
                    break;
                }
                else {
                    ++i;
                }
            }
            return (flag && flag2) ? Either.left((Object)map.values().stream().findFirst().orElse((L)0.0f)) : Either.right(map);
        });
        CODEC = RecordCodecBuilder.create(instance -> instance.group(LootTable.KEY_CODEC.fieldOf("loot_table").forGetter(EquipmentTable::lootTable), EquipmentTable.DROP_CHANCES_CODEC.optionalFieldOf("slot_drop_chances", Map.of()).forGetter(EquipmentTable::slotDropChances)).apply(instance, EquipmentTable::new));
    }
}
