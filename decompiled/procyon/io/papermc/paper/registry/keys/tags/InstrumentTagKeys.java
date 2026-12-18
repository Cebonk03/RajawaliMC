// 
// Decompiled by Procyon v0.6.0
// 

package io.papermc.paper.registry.keys.tags;

import io.papermc.paper.registry.RegistryKey;
import net.kyori.adventure.key.Key;
import org.bukkit.MusicInstrument;
import io.papermc.paper.registry.tag.TagKey;
import io.papermc.paper.annotation.GeneratedClass;
import org.jspecify.annotations.NullMarked;

@NullMarked
@GeneratedClass
public final class InstrumentTagKeys
{
    public static final TagKey<MusicInstrument> GOAT_HORNS;
    public static final TagKey<MusicInstrument> REGULAR_GOAT_HORNS;
    public static final TagKey<MusicInstrument> SCREAMING_GOAT_HORNS;
    
    private InstrumentTagKeys() {
    }
    
    public static TagKey<MusicInstrument> create(final Key key) {
        return TagKey.create(RegistryKey.INSTRUMENT, key);
    }
    
    static {
        GOAT_HORNS = create(Key.key("goat_horns"));
        REGULAR_GOAT_HORNS = create(Key.key("regular_goat_horns"));
        SCREAMING_GOAT_HORNS = create(Key.key("screaming_goat_horns"));
    }
}
