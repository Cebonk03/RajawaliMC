// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.inventory;

import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.animal.nautilus.AbstractNautilus;
import net.minecraft.world.Container;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.resources.Identifier;

public class NautilusInventoryMenu extends AbstractMountInventoryMenu
{
    private static final Identifier SADDLE_SLOT_SPRITE;
    private static final Identifier ARMOR_SLOT_SPRITE;
    
    public NautilusInventoryMenu(final int containerId, final Inventory playerInventory, final Container nautilusInventory, final AbstractNautilus nautilus, final int inventoryColumns) {
        super(containerId, playerInventory, nautilusInventory, nautilus);
        final Container container = nautilus.createEquipmentSlotContainer(EquipmentSlot.SADDLE);
        this.addSlot(new ArmorSlot(this, container, nautilus, EquipmentSlot.SADDLE, 0, 8, 18, NautilusInventoryMenu.SADDLE_SLOT_SPRITE) {
            @Override
            public boolean isActive() {
                return nautilus.canUseSlot(EquipmentSlot.SADDLE);
            }
        });
        final Container container2 = nautilus.createEquipmentSlotContainer(EquipmentSlot.BODY);
        this.addSlot(new ArmorSlot(this, container2, nautilus, EquipmentSlot.BODY, 0, 8, 36, NautilusInventoryMenu.ARMOR_SLOT_SPRITE) {
            @Override
            public boolean isActive() {
                return nautilus.canUseSlot(EquipmentSlot.BODY);
            }
        });
        this.addStandardInventorySlots(playerInventory, 8, 84);
    }
    
    @Override
    protected boolean hasInventoryChanged(final Container oldInventory) {
        return ((AbstractNautilus)super.mount).hasInventoryChanged(oldInventory);
    }
    
    static {
        SADDLE_SLOT_SPRITE = Identifier.withDefaultNamespace("container/slot/saddle");
        ARMOR_SLOT_SPRITE = Identifier.withDefaultNamespace("container/slot/nautilus_armor_inventory");
    }
}
