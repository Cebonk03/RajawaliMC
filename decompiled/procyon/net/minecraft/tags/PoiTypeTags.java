// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.tags;

import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.Identifier;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.entity.ai.village.poi.PoiType;

public class PoiTypeTags
{
    public static final TagKey<PoiType> ACQUIRABLE_JOB_SITE;
    public static final TagKey<PoiType> VILLAGE;
    public static final TagKey<PoiType> BEE_HOME;
    
    private PoiTypeTags() {
    }
    
    private static TagKey<PoiType> create(final String name) {
        return TagKey.create((ResourceKey<? extends Registry<PoiType>>)Registries.POINT_OF_INTEREST_TYPE, Identifier.withDefaultNamespace(name));
    }
    
    static {
        ACQUIRABLE_JOB_SITE = create("acquirable_job_site");
        VILLAGE = create("village");
        BEE_HOME = create("bee_home");
    }
}
