/*
 * Decompiled with CFR 0.152.
 */
package org.bukkit.craftbukkit.tag;

import java.util.Set;
import java.util.stream.Collectors;
import net.minecraft.core.Registry;
import net.minecraft.tags.TagKey;
import net.minecraft.world.damagesource.DamageType;
import org.bukkit.craftbukkit.damage.CraftDamageType;
import org.bukkit.craftbukkit.tag.CraftTag;

public class CraftDamageTag
extends CraftTag<DamageType, org.bukkit.damage.DamageType> {
    private static transient /* synthetic */ String jflmwMboeg = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    public CraftDamageTag(Registry<DamageType> registry, TagKey<DamageType> tag) {
        super(registry, tag);
    }

    @Override
    public boolean isTagged(org.bukkit.damage.DamageType type) {
        return CraftDamageType.bukkitToMinecraftHolder(type).is(this.tag);
    }

    @Override
    public Set<org.bukkit.damage.DamageType> getValues() {
        return this.getHandle().stream().map(CraftDamageType::minecraftHolderToBukkit).collect(Collectors.toUnmodifiableSet());
    }
}

