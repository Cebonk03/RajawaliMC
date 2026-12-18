// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.tags;

import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.Identifier;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.timeline.Timeline;

public interface TimelineTags
{
    public static final TagKey<Timeline> UNIVERSAL = create("universal");
    public static final TagKey<Timeline> IN_OVERWORLD = create("in_overworld");
    public static final TagKey<Timeline> IN_NETHER = create("in_nether");
    public static final TagKey<Timeline> IN_END = create("in_end");
    
    default TagKey<Timeline> create(final String name) {
        return TagKey.create((ResourceKey<? extends Registry<Timeline>>)Registries.TIMELINE, Identifier.withDefaultNamespace(name));
    }
}
