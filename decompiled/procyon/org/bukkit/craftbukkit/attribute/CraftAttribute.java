// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.craftbukkit.attribute;

import io.papermc.paper.registry.HolderableBase;
import io.papermc.paper.registry.RegistryKey;
import org.bukkit.NamespacedKey;
import java.util.Locale;
import org.bukkit.craftbukkit.legacy.FieldRename;
import org.bukkit.craftbukkit.util.ApiVersion;
import com.google.common.base.Preconditions;
import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceKey;
import org.bukkit.craftbukkit.CraftRegistry;
import net.minecraft.core.registries.Registries;
import net.minecraft.core.Holder;
import org.bukkit.attribute.Attribute;
import io.papermc.paper.util.OldEnumHolderable;

public class CraftAttribute extends OldEnumHolderable<Attribute, net.minecraft.world.entity.ai.attributes.Attribute> implements Attribute
{
    private static int count;
    
    public static Attribute minecraftHolderToBukkit(final Holder<net.minecraft.world.entity.ai.attributes.Attribute> minecraft) {
        return CraftRegistry.minecraftHolderToBukkit(minecraft, Registries.ATTRIBUTE);
    }
    
    public static Attribute stringToBukkit(String string) {
        Preconditions.checkArgument(string != null);
        string = FieldRename.convertAttributeName(ApiVersion.CURRENT, string);
        string = string.toLowerCase(Locale.ROOT);
        final NamespacedKey key = NamespacedKey.fromString(string);
        if (key == null) {
            return null;
        }
        return CraftRegistry.get(RegistryKey.ATTRIBUTE, key, ApiVersion.CURRENT);
    }
    
    public static Holder<net.minecraft.world.entity.ai.attributes.Attribute> bukkitToMinecraftHolder(final Attribute bukkit) {
        return CraftRegistry.bukkitToMinecraftHolder(bukkit);
    }
    
    public static String bukkitToString(final Attribute bukkit) {
        Preconditions.checkArgument(bukkit != null);
        return bukkit.getKey().toString();
    }
    
    public CraftAttribute(final Holder<net.minecraft.world.entity.ai.attributes.Attribute> holder) {
        super(holder, CraftAttribute.count++);
    }
    
    @Override
    public Sentiment getSentiment() {
        return Sentiment.valueOf(((HolderableBase<net.minecraft.world.entity.ai.attributes.Attribute>)this).getHandle().sentiment.name());
    }
    
    @Override
    public String getTranslationKey() {
        return ((HolderableBase<net.minecraft.world.entity.ai.attributes.Attribute>)this).getHandle().getDescriptionId();
    }
    
    @Override
    public String translationKey() {
        return ((HolderableBase<net.minecraft.world.entity.ai.attributes.Attribute>)this).getHandle().getDescriptionId();
    }
    
    static {
        CraftAttribute.count = 0;
    }
}
