// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.inventory;

import org.jetbrains.annotations.ApiStatus;
import org.jetbrains.annotations.NotNull;
import java.util.function.Supplier;

public enum EquipmentSlot
{
    HAND(() -> EquipmentSlotGroup.MAINHAND), 
    OFF_HAND(() -> EquipmentSlotGroup.OFFHAND), 
    FEET(() -> EquipmentSlotGroup.FEET), 
    LEGS(() -> EquipmentSlotGroup.LEGS), 
    CHEST(() -> EquipmentSlotGroup.CHEST), 
    HEAD(() -> EquipmentSlotGroup.HEAD), 
    BODY(() -> EquipmentSlotGroup.BODY), 
    SADDLE(() -> EquipmentSlotGroup.SADDLE);
    
    private final Supplier<EquipmentSlotGroup> group;
    
    private EquipmentSlot(final Supplier<EquipmentSlotGroup> group) {
        this.group = group;
    }
    
    @NotNull
    @ApiStatus.Internal
    public EquipmentSlotGroup getGroup() {
        return this.group.get();
    }
    
    public boolean isHand() {
        return this == EquipmentSlot.HAND || this == EquipmentSlot.OFF_HAND;
    }
    
    @NotNull
    public EquipmentSlot getOppositeHand() {
        return switch (this.ordinal()) {
            case 0 -> EquipmentSlot.OFF_HAND;
            case 1 -> EquipmentSlot.HAND;
            default -> throw new IllegalArgumentException("Unable to determine an opposite hand for equipment slot: " + this.name());
        };
    }
    
    public boolean isArmor() {
        return this == EquipmentSlot.HEAD || this == EquipmentSlot.CHEST || this == EquipmentSlot.LEGS || this == EquipmentSlot.FEET || this == EquipmentSlot.BODY;
    }
}
