/*
 * Decompiled with CFR 0.152.
 */
package org.bukkit.craftbukkit.entity;

import com.destroystokyo.paper.entity.CraftRangedEntity;
import com.google.common.base.Preconditions;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.animal.equine.Llama;
import org.bukkit.craftbukkit.CraftServer;
import org.bukkit.craftbukkit.entity.CraftChestedHorse;
import org.bukkit.craftbukkit.inventory.CraftInventoryLlama;
import org.bukkit.entity.Horse;
import org.bukkit.entity.Llama;
import org.bukkit.inventory.LlamaInventory;
import org.jetbrains.annotations.NotNull;

public class CraftLlama
extends CraftChestedHorse
implements org.bukkit.entity.Llama,
CraftRangedEntity<Llama> {
    private static transient /* synthetic */ String YJqkxkIWyc = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    public CraftLlama(CraftServer server, Llama entity) {
        super(server, entity);
    }

    @Override
    public Llama getHandle() {
        return (Llama)this.entity;
    }

    @Override
    public Llama.Color getColor() {
        return Llama.Color.values()[this.getHandle().getVariant().ordinal()];
    }

    @Override
    public void setColor(Llama.Color color) {
        Preconditions.checkArgument(color != null, "color");
        this.getHandle().setVariant(Llama.Variant.byId(color.ordinal()));
    }

    @Override
    public LlamaInventory getInventory() {
        return new CraftInventoryLlama(this.getHandle().inventory, this.getHandle().createEquipmentSlotContainer(EquipmentSlot.BODY), this.getHandle().createEquipmentSlotContainer(EquipmentSlot.SADDLE));
    }

    @Override
    public int getStrength() {
        return this.getHandle().getStrength();
    }

    @Override
    public void setStrength(int strength) {
        Preconditions.checkArgument(1 <= strength && strength <= 5, "strength must be [1,5]");
        if (strength == this.getStrength()) {
            return;
        }
        this.getHandle().setStrength(strength);
        this.getHandle().createInventory();
    }

    @Override
    public Horse.Variant getVariant() {
        return Horse.Variant.LLAMA;
    }

    @Override
    public boolean inCaravan() {
        return this.getHandle().inCaravan();
    }

    @Override
    public void joinCaravan(@NotNull org.bukkit.entity.Llama llama) {
        this.getHandle().joinCaravan(((CraftLlama)llama).getHandle());
    }

    @Override
    public void leaveCaravan() {
        this.getHandle().leaveCaravan();
    }

    @Override
    public boolean hasCaravanTail() {
        return this.getHandle().hasCaravanTail();
    }

    @Override
    public org.bukkit.entity.Llama getCaravanHead() {
        return this.getHandle().getCaravanHead() == null ? null : (org.bukkit.entity.Llama)((Object)this.getHandle().getCaravanHead().getBukkitEntity());
    }

    @Override
    public org.bukkit.entity.Llama getCaravanTail() {
        return this.getHandle().caravanTail == null ? null : (org.bukkit.entity.Llama)((Object)this.getHandle().caravanTail.getBukkitEntity());
    }
}

