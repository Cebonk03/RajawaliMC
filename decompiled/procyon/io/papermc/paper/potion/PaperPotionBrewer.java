// 
// Decompiled by Procyon v0.6.0
// 

package io.papermc.paper.potion;

import org.bukkit.Registry;
import org.bukkit.NamespacedKey;
import com.google.common.base.Preconditions;
import org.bukkit.potion.PotionEffect;
import java.util.Collection;
import org.bukkit.potion.PotionType;
import net.minecraft.server.MinecraftServer;
import org.checkerframework.checker.nullness.qual.NonNull;
import org.checkerframework.framework.qual.DefaultQualifier;
import org.bukkit.potion.PotionBrewer;

@DefaultQualifier(NonNull.class)
public class PaperPotionBrewer implements PotionBrewer
{
    private final MinecraftServer minecraftServer;
    
    public PaperPotionBrewer(final MinecraftServer minecraftServer) {
        this.minecraftServer = minecraftServer;
    }
    
    @Deprecated(forRemoval = true)
    @Override
    public Collection<PotionEffect> getEffects(final PotionType type, final boolean upgraded, final boolean extended) {
        final NamespacedKey key = type.getKey();
        Preconditions.checkArgument(!key.getKey().startsWith("strong_"), "Strong potion type cannot be used directly, got %s", key);
        Preconditions.checkArgument(!key.getKey().startsWith("long_"), "Extended potion type cannot be used directly, got %s", key);
        NamespacedKey effectiveKey = key;
        if (upgraded) {
            effectiveKey = new NamespacedKey(key.namespace(), "strong_" + String.valueOf(key.key()));
        }
        else if (extended) {
            effectiveKey = new NamespacedKey(key.namespace(), "long_" + String.valueOf(key.key()));
        }
        final PotionType effectivePotionType = Registry.POTION.get(effectiveKey);
        Preconditions.checkNotNull(type, "Unknown potion type from data " + effectiveKey.asMinimalString());
        return effectivePotionType.getPotionEffects();
    }
    
    @Override
    public void addPotionMix(final PotionMix potionMix) {
        this.minecraftServer.potionBrewing().addPotionMix(potionMix);
    }
    
    @Override
    public void removePotionMix(final NamespacedKey key) {
        this.minecraftServer.potionBrewing.removePotionMix(key);
    }
    
    @Override
    public void resetPotionMixes() {
        this.minecraftServer.potionBrewing = this.minecraftServer.potionBrewing().reload(this.minecraftServer.getWorldData().enabledFeatures());
    }
}
