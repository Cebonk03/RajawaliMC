/*
 * Decompiled with CFR 0.152.
 */
package io.papermc.paper.registry.keys.tags;

import io.papermc.paper.annotation.GeneratedClass;
import io.papermc.paper.registry.RegistryKey;
import io.papermc.paper.registry.tag.TagKey;
import net.kyori.adventure.key.Key;
import org.bukkit.MusicInstrument;
import org.jspecify.annotations.NullMarked;

@NullMarked
@GeneratedClass
public final class InstrumentTagKeys {
    public static final TagKey<MusicInstrument> GOAT_HORNS = InstrumentTagKeys.create(Key.key("goat_horns"));
    public static final TagKey<MusicInstrument> REGULAR_GOAT_HORNS = InstrumentTagKeys.create(Key.key("regular_goat_horns"));
    public static final TagKey<MusicInstrument> SCREAMING_GOAT_HORNS = InstrumentTagKeys.create(Key.key("screaming_goat_horns"));
    private static transient /* synthetic */ String uNYCrfouCd = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private InstrumentTagKeys() {
    }

    public static TagKey<MusicInstrument> create(Key key) {
        return TagKey.create(RegistryKey.INSTRUMENT, key);
    }
}

