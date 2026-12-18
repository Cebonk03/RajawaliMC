// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.entity;

import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.util.ByIdMap;
import net.minecraft.world.item.ItemStack;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.StreamCodec;
import java.util.function.IntFunction;
import net.minecraft.util.StringRepresentable;

public enum EquipmentSlot implements StringRepresentable
{
    MAINHAND(Type.HAND, 0, 0, "mainhand"), 
    OFFHAND(Type.HAND, 1, 5, "offhand"), 
    FEET(Type.HUMANOID_ARMOR, 0, 1, 1, "feet"), 
    LEGS(Type.HUMANOID_ARMOR, 1, 1, 2, "legs"), 
    CHEST(Type.HUMANOID_ARMOR, 2, 1, 3, "chest"), 
    HEAD(Type.HUMANOID_ARMOR, 3, 1, 4, "head"), 
    BODY(Type.ANIMAL_ARMOR, 0, 1, 6, "body"), 
    SADDLE(Type.SADDLE, 0, 1, 7, "saddle");
    
    public static final int NO_COUNT_LIMIT = 0;
    public static final EquipmentSlot[] VALUES;
    public static final IntFunction<EquipmentSlot> BY_ID;
    public static final EnumCodec<EquipmentSlot> CODEC;
    public static final StreamCodec<ByteBuf, EquipmentSlot> STREAM_CODEC;
    private final Type type;
    private final int index;
    private final int countLimit;
    private final int id;
    private final String name;
    
    private EquipmentSlot(final Type type, final int index, final int countLimit, final int id, final String name) {
        this.type = type;
        this.index = index;
        this.countLimit = countLimit;
        this.id = id;
        this.name = name;
    }
    
    private EquipmentSlot(final Type type, final int index, final int id, final String name) {
        this(type, index, 0, id, name);
    }
    
    public Type getType() {
        return this.type;
    }
    
    public int getIndex() {
        return this.index;
    }
    
    public int getIndex(final int baseIndex) {
        return baseIndex + this.index;
    }
    
    public ItemStack limit(final ItemStack stack) {
        return (this.countLimit > 0) ? stack.split(this.countLimit) : stack;
    }
    
    public int getId() {
        return this.id;
    }
    
    public int getFilterBit(final int offset) {
        return this.id + offset;
    }
    
    public String getName() {
        return this.name;
    }
    
    public boolean isArmor() {
        return this.type == Type.HUMANOID_ARMOR || this.type == Type.ANIMAL_ARMOR;
    }
    
    @Override
    public String getSerializedName() {
        return this.name;
    }
    
    public boolean canIncreaseExperience() {
        return this.type != Type.SADDLE;
    }
    
    public static EquipmentSlot byName(final String name) {
        final EquipmentSlot equipmentSlot = EquipmentSlot.CODEC.byName(name);
        if (equipmentSlot != null) {
            return equipmentSlot;
        }
        throw new IllegalArgumentException("Invalid slot '" + name);
    }
    
    static {
        VALUES = values();
        BY_ID = ByIdMap.continuous(equipmentSlot -> equipmentSlot.id, values(), ByIdMap.OutOfBoundsStrategy.ZERO);
        CODEC = StringRepresentable.fromEnum(EquipmentSlot::values);
        STREAM_CODEC = ByteBufCodecs.idMapper(EquipmentSlot.BY_ID, equipmentSlot -> equipmentSlot.id);
    }
    
    public enum Type
    {
        HAND, 
        HUMANOID_ARMOR, 
        ANIMAL_ARMOR, 
        SADDLE;
    }
}
