/*
 * Decompiled with CFR 0.152.
 */
package org.bukkit.craftbukkit.tag;

import java.util.Set;
import java.util.stream.Collectors;
import net.minecraft.core.Registry;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import org.bukkit.Material;
import org.bukkit.craftbukkit.inventory.CraftItemType;
import org.bukkit.craftbukkit.tag.CraftTag;

public class CraftItemTag
extends CraftTag<Item, Material> {
    private static transient /* synthetic */ String jhizkIdCPc = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    public CraftItemTag(Registry<Item> registry, TagKey<Item> tag) {
        super(registry, tag);
    }

    @Override
    public boolean isTagged(Material item) {
        Item minecraft = CraftItemType.bukkitToMinecraft(item);
        if (minecraft == null) {
            return false;
        }
        return minecraft.builtInRegistryHolder().is(this.tag);
    }

    @Override
    public Set<Material> getValues() {
        return this.getHandle().stream().map(item -> CraftItemType.minecraftToBukkit((Item)item.value())).collect(Collectors.toUnmodifiableSet());
    }
}

