// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.data.tags;

import net.minecraft.world.timeline.Timelines;
import net.minecraft.tags.TimelineTags;
import net.minecraft.resources.ResourceKey;
import net.minecraft.core.registries.Registries;
import net.minecraft.core.HolderLookup;
import java.util.concurrent.CompletableFuture;
import net.minecraft.data.PackOutput;
import net.minecraft.world.timeline.Timeline;

public class TimelineTagsProvider extends KeyTagProvider<Timeline>
{
    public TimelineTagsProvider(final PackOutput output, final CompletableFuture<HolderLookup.Provider> lookupProvider) {
        super(output, Registries.TIMELINE, lookupProvider);
    }
    
    @Override
    protected void addTags(final HolderLookup.Provider provider) {
        this.tag(TimelineTags.UNIVERSAL).add(Timelines.VILLAGER_SCHEDULE);
        this.tag(TimelineTags.IN_OVERWORLD).addTag(TimelineTags.UNIVERSAL).add(Timelines.DAY, Timelines.MOON, Timelines.EARLY_GAME);
        this.tag(TimelineTags.IN_NETHER).addTag(TimelineTags.UNIVERSAL);
        this.tag(TimelineTags.IN_END).addTag(TimelineTags.UNIVERSAL);
    }
}
