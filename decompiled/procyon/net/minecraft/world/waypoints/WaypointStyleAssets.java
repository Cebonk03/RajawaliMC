// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.waypoints;

import net.minecraft.resources.Identifier;
import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceKey;

public interface WaypointStyleAssets
{
    public static final ResourceKey<? extends Registry<WaypointStyleAsset>> ROOT_ID = ResourceKey.createRegistryKey(Identifier.withDefaultNamespace("waypoint_style_asset"));
    public static final ResourceKey<WaypointStyleAsset> DEFAULT = createId("default");
    public static final ResourceKey<WaypointStyleAsset> BOWTIE = createId("bowtie");
    
    default ResourceKey<WaypointStyleAsset> createId(final String name) {
        return ResourceKey.create(WaypointStyleAssets.ROOT_ID, Identifier.withDefaultNamespace(name));
    }
}
