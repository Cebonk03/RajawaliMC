/*
 * Decompiled with CFR 0.152.
 */
package org.bukkit;

import com.google.common.collect.Lists;
import io.papermc.paper.registry.RegistryAccess;
import io.papermc.paper.registry.RegistryBuilderFactory;
import io.papermc.paper.registry.RegistryKey;
import io.papermc.paper.registry.data.InlinedRegistryBuilderProvider;
import io.papermc.paper.registry.data.InstrumentRegistryEntry;
import java.util.Collection;
import java.util.Collections;
import java.util.function.Consumer;
import net.kyori.adventure.key.Key;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.translation.Translatable;
import org.bukkit.Keyed;
import org.bukkit.NamespacedKey;
import org.bukkit.Registry;
import org.bukkit.Sound;
import org.jetbrains.annotations.ApiStatus;
import org.jetbrains.annotations.NotNull;
import org.jspecify.annotations.NullMarked;
import org.jspecify.annotations.Nullable;

@NullMarked
public abstract class MusicInstrument
implements Keyed,
Translatable {
    public static final MusicInstrument ADMIRE_GOAT_HORN = MusicInstrument.getInstrument("admire_goat_horn");
    public static final MusicInstrument CALL_GOAT_HORN = MusicInstrument.getInstrument("call_goat_horn");
    public static final MusicInstrument DREAM_GOAT_HORN = MusicInstrument.getInstrument("dream_goat_horn");
    public static final MusicInstrument FEEL_GOAT_HORN = MusicInstrument.getInstrument("feel_goat_horn");
    public static final MusicInstrument PONDER_GOAT_HORN = MusicInstrument.getInstrument("ponder_goat_horn");
    public static final MusicInstrument SEEK_GOAT_HORN = MusicInstrument.getInstrument("seek_goat_horn");
    public static final MusicInstrument SING_GOAT_HORN = MusicInstrument.getInstrument("sing_goat_horn");
    public static final MusicInstrument YEARN_GOAT_HORN = MusicInstrument.getInstrument("yearn_goat_horn");

    @ApiStatus.Experimental
    public static MusicInstrument create(Consumer<RegistryBuilderFactory<MusicInstrument, ? extends InstrumentRegistryEntry.Builder>> value) {
        return InlinedRegistryBuilderProvider.instance().createInstrument(value);
    }

    private static MusicInstrument getInstrument(String key) {
        return RegistryAccess.registryAccess().getRegistry(RegistryKey.INSTRUMENT).getOrThrow(NamespacedKey.minecraft(key));
    }

    @Deprecated(since="1.20.1")
    public static @Nullable MusicInstrument getByKey(NamespacedKey namespacedKey) {
        return Registry.INSTRUMENT.get(namespacedKey);
    }

    @Deprecated(since="1.20.1")
    public static Collection<MusicInstrument> values() {
        return Collections.unmodifiableCollection(Lists.newArrayList(Registry.INSTRUMENT));
    }

    public abstract float getDuration();

    public abstract float getRange();

    public abstract Component description();

    public abstract Sound getSound();

    @Override
    @Deprecated(forRemoval=true, since="1.20.5")
    public abstract NamespacedKey getKey();

    @Override
    @Deprecated(forRemoval=true, since="1.20.5")
    public @NotNull Key key() {
        return Keyed.super.key();
    }

    @Override
    @Deprecated(forRemoval=true)
    public abstract String translationKey();
}

