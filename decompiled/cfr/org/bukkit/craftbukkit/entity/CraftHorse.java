/*
 * Decompiled with CFR 0.152.
 */
package org.bukkit.craftbukkit.entity;

import com.google.common.base.Preconditions;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.animal.equine.Horse;
import net.minecraft.world.entity.animal.equine.Markings;
import net.minecraft.world.entity.animal.equine.Variant;
import org.bukkit.craftbukkit.CraftServer;
import org.bukkit.craftbukkit.entity.CraftAbstractHorse;
import org.bukkit.craftbukkit.inventory.CraftInventoryHorse;
import org.bukkit.entity.Horse;
import org.bukkit.inventory.HorseInventory;

public class CraftHorse
extends CraftAbstractHorse
implements org.bukkit.entity.Horse {
    private static transient /* synthetic */ String bditCsGZNL = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    public CraftHorse(CraftServer server, Horse entity) {
        super(server, entity);
    }

    @Override
    public Horse getHandle() {
        return (Horse)this.entity;
    }

    @Override
    public Horse.Variant getVariant() {
        return Horse.Variant.HORSE;
    }

    @Override
    public Horse.Color getColor() {
        return Horse.Color.values()[this.getHandle().getVariant().getId()];
    }

    @Override
    public void setColor(Horse.Color color) {
        Preconditions.checkArgument(color != null, "Color cannot be null");
        this.getHandle().setVariantAndMarkings(Variant.byId(color.ordinal()), this.getHandle().getMarkings());
    }

    @Override
    public Horse.Style getStyle() {
        return Horse.Style.values()[this.getHandle().getMarkings().getId()];
    }

    @Override
    public void setStyle(Horse.Style style) {
        Preconditions.checkArgument(style != null, "Style cannot be null");
        this.getHandle().setVariantAndMarkings(this.getHandle().getVariant(), Markings.byId(style.ordinal()));
    }

    @Override
    public boolean isCarryingChest() {
        return false;
    }

    @Override
    public void setCarryingChest(boolean chest) {
        throw new UnsupportedOperationException("Not supported.");
    }

    @Override
    public HorseInventory getInventory() {
        return new CraftInventoryHorse(this.getHandle().inventory, this.getHandle().createEquipmentSlotContainer(EquipmentSlot.BODY), this.getHandle().createEquipmentSlotContainer(EquipmentSlot.SADDLE));
    }
}

