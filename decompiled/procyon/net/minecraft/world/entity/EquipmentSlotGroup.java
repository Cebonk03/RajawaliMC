// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.entity;

import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.util.ByIdMap;
import java.util.Iterator;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Predicate;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.StreamCodec;
import com.mojang.serialization.Codec;
import java.util.function.IntFunction;
import net.minecraft.util.StringRepresentable;

public enum EquipmentSlotGroup implements StringRepresentable, Iterable<EquipmentSlot>
{
    ANY(0, "any", equipmentSlot -> true), 
    MAINHAND(1, "mainhand", EquipmentSlot.MAINHAND), 
    OFFHAND(2, "offhand", EquipmentSlot.OFFHAND), 
    HAND(3, "hand", equipmentSlot -> equipmentSlot.getType() == EquipmentSlot.Type.HAND), 
    FEET(4, "feet", EquipmentSlot.FEET), 
    LEGS(5, "legs", EquipmentSlot.LEGS), 
    CHEST(6, "chest", EquipmentSlot.CHEST), 
    HEAD(7, "head", EquipmentSlot.HEAD), 
    ARMOR(8, "armor", EquipmentSlot::isArmor), 
    BODY(9, "body", EquipmentSlot.BODY), 
    SADDLE(10, "saddle", EquipmentSlot.SADDLE);
    
    public static final IntFunction<EquipmentSlotGroup> BY_ID;
    public static final Codec<EquipmentSlotGroup> CODEC;
    public static final StreamCodec<ByteBuf, EquipmentSlotGroup> STREAM_CODEC;
    private final int id;
    private final String key;
    private final Predicate<EquipmentSlot> predicate;
    private final List<EquipmentSlot> slots;
    
    private EquipmentSlotGroup(final int id, final String key, final Predicate<EquipmentSlot> predicate) {
        this.id = id;
        this.key = key;
        this.predicate = predicate;
        final List<EquipmentSlot> filtered = new ArrayList<EquipmentSlot>();
        for (final EquipmentSlot slot : EquipmentSlot.VALUES) {
            if (predicate.test(slot)) {
                filtered.add(slot);
            }
        }
        this.slots = filtered;
    }
    
    private EquipmentSlotGroup(final int id, final String key, final EquipmentSlot slot) {
        this(id, key, equipmentSlot -> equipmentSlot == slot);
    }
    
    public static EquipmentSlotGroup bySlot(final EquipmentSlot slot) {
        return switch (slot) {
            default -> throw new MatchException(null, null);
            case MAINHAND -> EquipmentSlotGroup.MAINHAND;
            case OFFHAND -> EquipmentSlotGroup.OFFHAND;
            case FEET -> EquipmentSlotGroup.FEET;
            case LEGS -> EquipmentSlotGroup.LEGS;
            case CHEST -> EquipmentSlotGroup.CHEST;
            case HEAD -> EquipmentSlotGroup.HEAD;
            case BODY -> EquipmentSlotGroup.BODY;
            case SADDLE -> EquipmentSlotGroup.SADDLE;
        };
    }
    
    @Override
    public String getSerializedName() {
        return this.key;
    }
    
    public boolean test(final EquipmentSlot slot) {
        return this.predicate.test(slot);
    }
    
    public List<EquipmentSlot> slots() {
        return this.slots;
    }
    
    @Override
    public Iterator<EquipmentSlot> iterator() {
        return this.slots.iterator();
    }
    
    static {
        BY_ID = ByIdMap.continuous(equipmentSlotGroup -> equipmentSlotGroup.id, values(), ByIdMap.OutOfBoundsStrategy.ZERO);
        CODEC = StringRepresentable.fromEnum(EquipmentSlotGroup::values);
        STREAM_CODEC = ByteBufCodecs.idMapper(EquipmentSlotGroup.BY_ID, equipmentSlotGroup -> equipmentSlotGroup.id);
    }
}
