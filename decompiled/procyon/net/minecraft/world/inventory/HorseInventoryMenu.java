// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.inventory;

import net.minecraft.world.entity.animal.equine.Llama;
import net.minecraft.tags.EntityTypeTags;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.animal.equine.AbstractHorse;
import net.minecraft.world.Container;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.resources.Identifier;

public class HorseInventoryMenu extends AbstractMountInventoryMenu
{
    private static final Identifier SADDLE_SLOT_SPRITE;
    private static final Identifier LLAMA_ARMOR_SLOT_SPRITE;
    private static final Identifier ARMOR_SLOT_SPRITE;
    
    public HorseInventoryMenu(final int containerId, final Inventory inventory, final Container horseContainer, final AbstractHorse horse, final int columns) {
        super(containerId, inventory, horseContainer, horse);
        final Container container = horse.createEquipmentSlotContainer(EquipmentSlot.SADDLE);
        this.addSlot(new ArmorSlot(this, container, horse, EquipmentSlot.SADDLE, 0, 8, 18, HorseInventoryMenu.SADDLE_SLOT_SPRITE) {
            @Override
            public boolean isActive() {
                return horse.canUseSlot(EquipmentSlot.SADDLE) && horse.getType().is(EntityTypeTags.CAN_EQUIP_SADDLE);
            }
        });
        final boolean flag = horse instanceof Llama;
        final Identifier identifier = flag ? HorseInventoryMenu.LLAMA_ARMOR_SLOT_SPRITE : HorseInventoryMenu.ARMOR_SLOT_SPRITE;
        final Container container2 = horse.createEquipmentSlotContainer(EquipmentSlot.BODY);
        this.addSlot(new ArmorSlot(this, container2, horse, EquipmentSlot.BODY, 0, 8, 36, identifier) {
            @Override
            public boolean isActive() {
                return horse.canUseSlot(EquipmentSlot.BODY) && (horse.getType().is(EntityTypeTags.CAN_WEAR_HORSE_ARMOR) || flag);
            }
        });
        if (columns > 0) {
            for (int i = 0; i < 3; ++i) {
                for (int i2 = 0; i2 < columns; ++i2) {
                    this.addSlot(new Slot(horseContainer, i2 + i * columns, 80 + i2 * 18, 18 + i * 18));
                }
            }
        }
        this.addStandardInventorySlots(inventory, 8, 84);
    }
    
    @Override
    protected boolean hasInventoryChanged(final Container oldInventory) {
        return ((AbstractHorse)super.mount).hasInventoryChanged(oldInventory);
    }
    
    static {
        SADDLE_SLOT_SPRITE = Identifier.withDefaultNamespace("container/slot/saddle");
        LLAMA_ARMOR_SLOT_SPRITE = Identifier.withDefaultNamespace("container/slot/llama_armor");
        ARMOR_SLOT_SPRITE = Identifier.withDefaultNamespace("container/slot/horse_armor");
    }
}
