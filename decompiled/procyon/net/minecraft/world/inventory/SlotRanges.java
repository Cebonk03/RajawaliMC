// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.inventory;

import net.minecraft.util.Util;
import net.minecraft.world.entity.EquipmentSlot;
import java.util.ArrayList;
import net.minecraft.util.StringRepresentable;
import java.util.stream.Stream;
import it.unimi.dsi.fastutil.ints.IntArrayList;
import it.unimi.dsi.fastutil.ints.IntList;
import it.unimi.dsi.fastutil.ints.IntLists;
import java.util.function.Function;
import com.mojang.serialization.Codec;
import java.util.List;

public class SlotRanges
{
    private static final List<SlotRange> SLOTS;
    public static final Codec<SlotRange> CODEC;
    private static final Function<String, SlotRange> NAME_LOOKUP;
    
    private static SlotRange create(final String name, final int value) {
        return SlotRange.of(name, IntLists.singleton(value));
    }
    
    private static SlotRange create(final String name, final IntList values) {
        return SlotRange.of(name, IntLists.unmodifiable(values));
    }
    
    private static SlotRange create(final String name, final int... values) {
        return SlotRange.of(name, IntList.of(values));
    }
    
    private static void addSingleSlot(final List<SlotRange> list, final String name, final int value) {
        list.add(create(name, value));
    }
    
    private static void addSlotRange(final List<SlotRange> list, final String prefix, final int startValue, final int size) {
        final IntList list2 = new IntArrayList(size);
        for (int i = 0; i < size; ++i) {
            final int i2 = startValue + i;
            list.add(create(prefix + i, i2));
            list2.add(i2);
        }
        list.add(create(prefix, list2));
    }
    
    private static void addSlots(final List<SlotRange> list, final String name, final int... values) {
        list.add(create(name, values));
    }
    
    public static SlotRange nameToIds(final String name) {
        return SlotRanges.NAME_LOOKUP.apply(name);
    }
    
    public static Stream<String> allNames() {
        return SlotRanges.SLOTS.stream().map((Function<? super Object, ? extends String>)StringRepresentable::getSerializedName);
    }
    
    public static Stream<String> singleSlotNames() {
        return SlotRanges.SLOTS.stream().filter(slotRange -> slotRange.size() == 1).map((Function<? super Object, ? extends String>)StringRepresentable::getSerializedName);
    }
    
    static {
        SLOTS = Util.make(new ArrayList(), list -> {
            addSingleSlot(list, "contents", 0);
            addSlotRange(list, "container.", 0, 54);
            addSlotRange(list, "hotbar.", 0, 9);
            addSlotRange(list, "inventory.", 9, 27);
            addSlotRange(list, "enderchest.", 200, 27);
            addSlotRange(list, "villager.", 300, 8);
            addSlotRange(list, "horse.", 500, 15);
            final int index = EquipmentSlot.MAINHAND.getIndex(98);
            final int index2 = EquipmentSlot.OFFHAND.getIndex(98);
            addSingleSlot(list, "weapon", index);
            addSingleSlot(list, "weapon.mainhand", index);
            addSingleSlot(list, "weapon.offhand", index2);
            addSlots(list, "weapon.*", index, index2);
            final int index3 = EquipmentSlot.HEAD.getIndex(100);
            final int index4 = EquipmentSlot.CHEST.getIndex(100);
            final int index5 = EquipmentSlot.LEGS.getIndex(100);
            final int index6 = EquipmentSlot.FEET.getIndex(100);
            final int index7 = EquipmentSlot.BODY.getIndex(105);
            addSingleSlot(list, "armor.head", index3);
            addSingleSlot(list, "armor.chest", index4);
            addSingleSlot(list, "armor.legs", index5);
            addSingleSlot(list, "armor.feet", index6);
            addSingleSlot(list, "armor.body", index7);
            addSlots(list, "armor.*", index3, index4, index5, index6, index7);
            addSingleSlot(list, "saddle", EquipmentSlot.SADDLE.getIndex(106));
            addSingleSlot(list, "horse.chest", 499);
            addSingleSlot(list, "player.cursor", 499);
            addSlotRange(list, "player.crafting.", 500, 4);
            return;
        });
        CODEC = StringRepresentable.fromValues(() -> SlotRanges.SLOTS.toArray(SlotRange[]::new));
        NAME_LOOKUP = StringRepresentable.createNameLookup((SlotRange[])SlotRanges.SLOTS.toArray(SlotRange[]::new));
    }
}
