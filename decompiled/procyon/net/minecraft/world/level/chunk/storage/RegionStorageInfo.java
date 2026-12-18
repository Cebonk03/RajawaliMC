// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.chunk.storage;

import net.minecraft.world.level.Level;
import net.minecraft.resources.ResourceKey;

record RegionStorageInfo(String level, ResourceKey<Level> dimension, String type) {
    public RegionStorageInfo withTypeSuffix(final String suffix) {
        return new RegionStorageInfo(this.level, this.dimension, this.type + suffix);
    }
}
