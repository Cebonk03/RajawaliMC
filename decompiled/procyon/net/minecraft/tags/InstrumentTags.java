// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.tags;

import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.Identifier;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.item.Instrument;

public interface InstrumentTags
{
    public static final TagKey<Instrument> REGULAR_GOAT_HORNS = create("regular_goat_horns");
    public static final TagKey<Instrument> SCREAMING_GOAT_HORNS = create("screaming_goat_horns");
    public static final TagKey<Instrument> GOAT_HORNS = create("goat_horns");
    
    default TagKey<Instrument> create(final String name) {
        return TagKey.create((ResourceKey<? extends Registry<Instrument>>)Registries.INSTRUMENT, Identifier.withDefaultNamespace(name));
    }
}
