// 
// Decompiled by Procyon v0.6.0
// 

package io.papermc.paper.event.player;

import org.jetbrains.annotations.ApiStatus;
import org.bukkit.event.player.PlayerAnimationType;
import org.bukkit.entity.Player;
import org.bukkit.inventory.EquipmentSlot;
import org.jspecify.annotations.NullMarked;
import org.bukkit.event.player.PlayerAnimationEvent;

@NullMarked
public class PlayerArmSwingEvent extends PlayerAnimationEvent
{
    private final EquipmentSlot equipmentSlot;
    
    @ApiStatus.Internal
    public PlayerArmSwingEvent(final Player player, final EquipmentSlot equipmentSlot) {
        super(player, (equipmentSlot == EquipmentSlot.HAND) ? PlayerAnimationType.ARM_SWING : PlayerAnimationType.OFF_ARM_SWING);
        this.equipmentSlot = equipmentSlot;
    }
    
    public EquipmentSlot getHand() {
        return this.equipmentSlot;
    }
}
