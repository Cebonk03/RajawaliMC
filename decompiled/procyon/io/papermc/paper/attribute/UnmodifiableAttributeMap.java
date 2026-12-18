// 
// Decompiled by Procyon v0.6.0
// 

package io.papermc.paper.attribute;

import org.jetbrains.annotations.Nullable;
import net.minecraft.core.Holder;
import org.bukkit.craftbukkit.attribute.CraftAttribute;
import org.bukkit.attribute.AttributeInstance;
import org.bukkit.attribute.Attribute;
import org.jetbrains.annotations.NotNull;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import org.bukkit.attribute.Attributable;

public class UnmodifiableAttributeMap implements Attributable
{
    private final AttributeSupplier handle;
    
    public UnmodifiableAttributeMap(@NotNull final AttributeSupplier handle) {
        this.handle = handle;
    }
    
    @Nullable
    @Override
    public AttributeInstance getAttribute(@NotNull final Attribute attribute) {
        final Holder<net.minecraft.world.entity.ai.attributes.Attribute> nmsAttribute = CraftAttribute.bukkitToMinecraftHolder(attribute);
        if (!this.handle.hasAttribute(nmsAttribute)) {
            return null;
        }
        return new UnmodifiableAttributeInstance(this.handle.getAttributeInstance(nmsAttribute), attribute);
    }
    
    @Override
    public void registerAttribute(@NotNull final Attribute attribute) {
        throw new UnsupportedOperationException("Cannot register new attributes here");
    }
}
