// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.craftbukkit.util;

import java.util.Arrays;
import org.bukkit.material.MaterialData;
import org.bukkit.Material;

@Deprecated
public final class CraftLegacy
{
    private CraftLegacy() {
    }
    
    public static Material fromLegacy(final Material material) {
        if (material == null || !material.isLegacy()) {
            return material;
        }
        return org.bukkit.craftbukkit.legacy.CraftLegacy.fromLegacy(material);
    }
    
    public static Material fromLegacy(final MaterialData materialData) {
        return org.bukkit.craftbukkit.legacy.CraftLegacy.fromLegacy(materialData);
    }
    
    public static Material[] modern_values() {
        final Material[] values = Material.values();
        return Arrays.copyOfRange(values, 0, Material.LEGACY_AIR.ordinal());
    }
    
    public static int modern_ordinal(final Material material) {
        if (material.isLegacy()) {
            throw new NoSuchFieldError("Legacy field ordinal: " + String.valueOf(material));
        }
        return material.ordinal();
    }
}
