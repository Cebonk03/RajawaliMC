// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.inventory;

import java.util.HashMap;
import org.jetbrains.annotations.Nullable;
import java.util.Locale;
import com.google.common.base.Preconditions;
import org.jetbrains.annotations.ApiStatus;
import org.jetbrains.annotations.NotNull;
import java.util.Map;
import java.util.function.Predicate;

public final class EquipmentSlotGroup implements Predicate<EquipmentSlot>
{
    private static final Map<String, EquipmentSlotGroup> BY_NAME;
    public static final EquipmentSlotGroup ANY;
    public static final EquipmentSlotGroup MAINHAND;
    public static final EquipmentSlotGroup OFFHAND;
    public static final EquipmentSlotGroup HAND;
    public static final EquipmentSlotGroup FEET;
    public static final EquipmentSlotGroup LEGS;
    public static final EquipmentSlotGroup CHEST;
    public static final EquipmentSlotGroup HEAD;
    public static final EquipmentSlotGroup ARMOR;
    public static final EquipmentSlotGroup BODY;
    public static final EquipmentSlotGroup SADDLE;
    private final String key;
    private final Predicate<EquipmentSlot> predicate;
    private final EquipmentSlot example;
    
    private EquipmentSlotGroup(@NotNull final String key, @NotNull final Predicate<EquipmentSlot> predicate, @NotNull final EquipmentSlot example) {
        this.key = key;
        this.predicate = predicate;
        this.example = example;
        EquipmentSlotGroup.BY_NAME.put(key, this);
    }
    
    @Override
    public boolean test(@NotNull final EquipmentSlot test) {
        return this.predicate.test(test);
    }
    
    @Override
    public String toString() {
        return this.key;
    }
    
    @Deprecated(since = "1.20.5")
    @NotNull
    @ApiStatus.Internal
    public EquipmentSlot getExample() {
        return this.example;
    }
    
    @Nullable
    @ApiStatus.Internal
    public static EquipmentSlotGroup getByName(@NotNull final String name) {
        Preconditions.checkArgument(name != null, (Object)"Name cannot be null");
        return EquipmentSlotGroup.BY_NAME.get(name.toLowerCase(Locale.ROOT));
    }
    
    private static EquipmentSlotGroup get(@NotNull final String key, @NotNull final EquipmentSlot slot) {
        return get(key, test -> test == slot, slot);
    }
    
    private static EquipmentSlotGroup get(@NotNull final String key, @NotNull final Predicate<EquipmentSlot> predicate, @NotNull final EquipmentSlot example) {
        return new EquipmentSlotGroup(key, predicate, example);
    }
    
    static {
        BY_NAME = new HashMap<String, EquipmentSlotGroup>();
        ANY = get("any", test -> true, EquipmentSlot.HAND);
        MAINHAND = get("mainhand", EquipmentSlot.HAND);
        OFFHAND = get("offhand", EquipmentSlot.OFF_HAND);
        HAND = get("hand", test -> test == EquipmentSlot.HAND || test == EquipmentSlot.OFF_HAND, EquipmentSlot.HAND);
        FEET = get("feet", EquipmentSlot.FEET);
        LEGS = get("legs", EquipmentSlot.LEGS);
        CHEST = get("chest", EquipmentSlot.CHEST);
        HEAD = get("head", EquipmentSlot.HEAD);
        ARMOR = get("armor", test -> test == EquipmentSlot.FEET || test == EquipmentSlot.LEGS || test == EquipmentSlot.CHEST || test == EquipmentSlot.HEAD || test == EquipmentSlot.BODY, EquipmentSlot.CHEST);
        BODY = get("body", EquipmentSlot.BODY);
        SADDLE = get("saddle", EquipmentSlot.SADDLE);
    }
}
