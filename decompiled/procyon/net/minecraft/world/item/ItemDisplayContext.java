// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.item;

import net.minecraft.util.ByIdMap;
import java.util.function.IntFunction;
import com.mojang.serialization.Codec;
import net.minecraft.util.StringRepresentable;

public enum ItemDisplayContext implements StringRepresentable
{
    NONE(0, "none"), 
    THIRD_PERSON_LEFT_HAND(1, "thirdperson_lefthand"), 
    THIRD_PERSON_RIGHT_HAND(2, "thirdperson_righthand"), 
    FIRST_PERSON_LEFT_HAND(3, "firstperson_lefthand"), 
    FIRST_PERSON_RIGHT_HAND(4, "firstperson_righthand"), 
    HEAD(5, "head"), 
    GUI(6, "gui"), 
    GROUND(7, "ground"), 
    FIXED(8, "fixed"), 
    ON_SHELF(9, "on_shelf");
    
    public static final Codec<ItemDisplayContext> CODEC;
    public static final IntFunction<ItemDisplayContext> BY_ID;
    private final byte id;
    private final String name;
    
    private ItemDisplayContext(final int id, final String name) {
        this.name = name;
        this.id = (byte)id;
    }
    
    @Override
    public String getSerializedName() {
        return this.name;
    }
    
    public byte getId() {
        return this.id;
    }
    
    public boolean firstPerson() {
        return this == ItemDisplayContext.FIRST_PERSON_LEFT_HAND || this == ItemDisplayContext.FIRST_PERSON_RIGHT_HAND;
    }
    
    public boolean leftHand() {
        return this == ItemDisplayContext.FIRST_PERSON_LEFT_HAND || this == ItemDisplayContext.THIRD_PERSON_LEFT_HAND;
    }
    
    static {
        CODEC = StringRepresentable.fromEnum(ItemDisplayContext::values);
        BY_ID = ByIdMap.continuous(ItemDisplayContext::getId, values(), ByIdMap.OutOfBoundsStrategy.ZERO);
    }
}
