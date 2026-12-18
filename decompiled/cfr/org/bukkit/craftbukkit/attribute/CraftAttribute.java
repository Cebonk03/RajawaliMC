/*
 * Decompiled with CFR 0.152.
 */
package org.bukkit.craftbukkit.attribute;

import com.google.common.base.Preconditions;
import io.papermc.paper.registry.RegistryKey;
import io.papermc.paper.util.OldEnumHolderable;
import java.util.Locale;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import org.bukkit.NamespacedKey;
import org.bukkit.attribute.Attribute;
import org.bukkit.craftbukkit.CraftRegistry;
import org.bukkit.craftbukkit.legacy.FieldRename;
import org.bukkit.craftbukkit.util.ApiVersion;

public class CraftAttribute
extends OldEnumHolderable<Attribute, net.minecraft.world.entity.ai.attributes.Attribute>
implements Attribute {
    private static int count = 0;
    private static transient /* synthetic */ String XIwfpAByGh = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    public static Attribute minecraftHolderToBukkit(Holder<net.minecraft.world.entity.ai.attributes.Attribute> minecraft) {
        return (Attribute)CraftRegistry.minecraftHolderToBukkit(minecraft, Registries.ATTRIBUTE);
    }

    public static Attribute stringToBukkit(String string) {
        Preconditions.checkArgument(string != null);
        string = FieldRename.convertAttributeName(ApiVersion.CURRENT, string);
        string = string.toLowerCase(Locale.ROOT);
        NamespacedKey key = NamespacedKey.fromString(string);
        if (key == null) {
            return null;
        }
        return CraftRegistry.get(RegistryKey.ATTRIBUTE, key, ApiVersion.CURRENT);
    }

    public static Holder<net.minecraft.world.entity.ai.attributes.Attribute> bukkitToMinecraftHolder(Attribute bukkit) {
        return CraftRegistry.bukkitToMinecraftHolder(bukkit);
    }

    public static String bukkitToString(Attribute bukkit) {
        Preconditions.checkArgument(bukkit != null);
        return bukkit.getKey().toString();
    }

    public CraftAttribute(Holder<net.minecraft.world.entity.ai.attributes.Attribute> holder) {
        super(holder, count++);
    }

    @Override
    public Attribute.Sentiment getSentiment() {
        return Attribute.Sentiment.valueOf(((net.minecraft.world.entity.ai.attributes.Attribute)this.getHandle()).sentiment.name());
    }

    @Override
    public String getTranslationKey() {
        return ((net.minecraft.world.entity.ai.attributes.Attribute)this.getHandle()).getDescriptionId();
    }

    @Override
    public String translationKey() {
        return ((net.minecraft.world.entity.ai.attributes.Attribute)this.getHandle()).getDescriptionId();
    }
}

