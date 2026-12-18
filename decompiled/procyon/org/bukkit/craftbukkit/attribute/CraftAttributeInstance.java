// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.craftbukkit.attribute;

import org.bukkit.craftbukkit.CraftEquipmentSlot;
import org.bukkit.inventory.EquipmentSlotGroup;
import org.bukkit.craftbukkit.util.CraftNamespacedKey;
import java.util.UUID;
import io.papermc.paper.adventure.PaperAdventure;
import com.google.common.base.Preconditions;
import net.kyori.adventure.key.Key;
import java.util.Iterator;
import java.util.List;
import java.util.ArrayList;
import org.bukkit.attribute.AttributeModifier;
import java.util.Collection;
import org.bukkit.attribute.Attribute;
import org.bukkit.attribute.AttributeInstance;

public class CraftAttributeInstance implements AttributeInstance
{
    private final net.minecraft.world.entity.ai.attributes.AttributeInstance handle;
    private final Attribute attribute;
    
    public CraftAttributeInstance(final net.minecraft.world.entity.ai.attributes.AttributeInstance handle, final Attribute attribute) {
        this.handle = handle;
        this.attribute = attribute;
    }
    
    @Override
    public Attribute getAttribute() {
        return this.attribute;
    }
    
    @Override
    public double getBaseValue() {
        return this.handle.getBaseValue();
    }
    
    @Override
    public void setBaseValue(final double d) {
        this.handle.setBaseValue(d);
    }
    
    @Override
    public Collection<AttributeModifier> getModifiers() {
        final List<AttributeModifier> result = new ArrayList<AttributeModifier>();
        for (final net.minecraft.world.entity.ai.attributes.AttributeModifier nms : this.handle.getModifiers()) {
            result.add(convert(nms));
        }
        return result;
    }
    
    @Override
    public AttributeModifier getModifier(final Key key) {
        Preconditions.checkArgument(key != null, (Object)"Key cannot be null");
        final net.minecraft.world.entity.ai.attributes.AttributeModifier modifier = this.handle.getModifier(PaperAdventure.asVanilla(key));
        return (modifier == null) ? null : convert(modifier);
    }
    
    @Override
    public void removeModifier(final Key key) {
        Preconditions.checkArgument(key != null, (Object)"Key cannot be null");
        this.handle.removeModifier(PaperAdventure.asVanilla(key));
    }
    
    @Override
    public AttributeModifier getModifier(final UUID uuid) {
        Preconditions.checkArgument(uuid != null, (Object)"UUID cannot be null");
        return this.getModifier(AttributeMappings.uuidToKey(uuid));
    }
    
    @Override
    public void removeModifier(final UUID uuid) {
        Preconditions.checkArgument(uuid != null, (Object)"UUID cannot be null");
        this.removeModifier(AttributeMappings.uuidToKey(uuid));
    }
    
    @Override
    public void addModifier(final AttributeModifier modifier) {
        Preconditions.checkArgument(modifier != null, (Object)"modifier");
        this.handle.addPermanentModifier(convert(modifier));
    }
    
    @Override
    public void addTransientModifier(final AttributeModifier modifier) {
        Preconditions.checkArgument(modifier != null, (Object)"modifier");
        this.handle.addTransientModifier(convert(modifier));
    }
    
    @Override
    public void removeModifier(final AttributeModifier modifier) {
        Preconditions.checkArgument(modifier != null, (Object)"modifier");
        this.handle.removeModifier(convert(modifier));
    }
    
    @Override
    public double getValue() {
        return this.handle.getValue();
    }
    
    @Override
    public double getDefaultValue() {
        return this.handle.getAttribute().value().getDefaultValue();
    }
    
    public static net.minecraft.world.entity.ai.attributes.AttributeModifier convert(final AttributeModifier bukkit) {
        return new net.minecraft.world.entity.ai.attributes.AttributeModifier(CraftNamespacedKey.toMinecraft(bukkit.getKey()), bukkit.getAmount(), net.minecraft.world.entity.ai.attributes.AttributeModifier.Operation.values()[bukkit.getOperation().ordinal()]);
    }
    
    public static AttributeModifier convert(final net.minecraft.world.entity.ai.attributes.AttributeModifier nms) {
        return new AttributeModifier(CraftNamespacedKey.fromMinecraft(nms.id()), nms.amount(), AttributeModifier.Operation.values()[nms.operation().ordinal()], EquipmentSlotGroup.ANY);
    }
    
    public static AttributeModifier convert(final net.minecraft.world.entity.ai.attributes.AttributeModifier nms, final net.minecraft.world.entity.EquipmentSlotGroup slot) {
        return new AttributeModifier(CraftNamespacedKey.fromMinecraft(nms.id()), nms.amount(), AttributeModifier.Operation.values()[nms.operation().ordinal()], CraftEquipmentSlot.getSlotGroup(slot));
    }
}
