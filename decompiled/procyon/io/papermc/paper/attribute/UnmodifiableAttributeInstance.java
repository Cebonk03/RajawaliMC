// 
// Decompiled by Procyon v0.6.0
// 

package io.papermc.paper.attribute;

import org.bukkit.attribute.AttributeModifier;
import java.util.UUID;
import org.bukkit.attribute.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import org.bukkit.craftbukkit.attribute.CraftAttributeInstance;

public class UnmodifiableAttributeInstance extends CraftAttributeInstance
{
    public UnmodifiableAttributeInstance(final net.minecraft.world.entity.ai.attributes.AttributeInstance handle, final Attribute attribute) {
        super(handle, attribute);
    }
    
    @Override
    public void setBaseValue(final double d) {
        throw new UnsupportedOperationException("Cannot modify default attributes");
    }
    
    @Override
    public void removeModifier(final UUID uuid) {
        throw new UnsupportedOperationException("Cannot modify default attributes");
    }
    
    @Override
    public void addModifier(final AttributeModifier modifier) {
        throw new UnsupportedOperationException("Cannot modify default attributes");
    }
    
    @Override
    public void addTransientModifier(final AttributeModifier modifier) {
        throw new UnsupportedOperationException("Cannot modify default attributes");
    }
    
    @Override
    public void removeModifier(final AttributeModifier modifier) {
        throw new UnsupportedOperationException("Cannot modify default attributes");
    }
}
