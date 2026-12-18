// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit;

import net.kyori.adventure.key.Key;
import net.kyori.adventure.text.Component;
import java.util.Collections;
import com.google.common.collect.Lists;
import java.util.Collection;
import io.papermc.paper.registry.RegistryKey;
import io.papermc.paper.registry.RegistryAccess;
import org.jetbrains.annotations.ApiStatus;
import io.papermc.paper.registry.data.InlinedRegistryBuilderProvider;
import io.papermc.paper.registry.data.InstrumentRegistryEntry;
import io.papermc.paper.registry.RegistryBuilderFactory;
import java.util.function.Consumer;
import org.jspecify.annotations.NullMarked;
import net.kyori.adventure.translation.Translatable;

@NullMarked
public abstract class MusicInstrument implements Keyed, Translatable
{
    public static final MusicInstrument ADMIRE_GOAT_HORN;
    public static final MusicInstrument CALL_GOAT_HORN;
    public static final MusicInstrument DREAM_GOAT_HORN;
    public static final MusicInstrument FEEL_GOAT_HORN;
    public static final MusicInstrument PONDER_GOAT_HORN;
    public static final MusicInstrument SEEK_GOAT_HORN;
    public static final MusicInstrument SING_GOAT_HORN;
    public static final MusicInstrument YEARN_GOAT_HORN;
    
    @ApiStatus.Experimental
    public static MusicInstrument create(final Consumer<RegistryBuilderFactory<MusicInstrument, ? extends InstrumentRegistryEntry.Builder>> value) {
        return InlinedRegistryBuilderProvider.instance().createInstrument(value);
    }
    
    private static MusicInstrument getInstrument(final String key) {
        return RegistryAccess.registryAccess().getRegistry(RegistryKey.INSTRUMENT).getOrThrow(NamespacedKey.minecraft(key));
    }
    
    @Deprecated(since = "1.20.1")
    public static MusicInstrument getByKey(final NamespacedKey namespacedKey) {
        return Registry.INSTRUMENT.get(namespacedKey);
    }
    
    @Deprecated(since = "1.20.1")
    public static Collection<MusicInstrument> values() {
        return Collections.unmodifiableCollection((Collection<? extends MusicInstrument>)Lists.newArrayList((Iterable<?>)Registry.INSTRUMENT));
    }
    
    public abstract float getDuration();
    
    public abstract float getRange();
    
    public abstract Component description();
    
    public abstract Sound getSound();
    
    @Deprecated(forRemoval = true, since = "1.20.5")
    @Override
    public abstract NamespacedKey getKey();
    
    @Deprecated(forRemoval = true, since = "1.20.5")
    @Override
    public Key key() {
        return super.key();
    }
    
    @Deprecated(forRemoval = true)
    @Override
    public abstract String translationKey();
    
    static {
        ADMIRE_GOAT_HORN = getInstrument("admire_goat_horn");
        CALL_GOAT_HORN = getInstrument("call_goat_horn");
        DREAM_GOAT_HORN = getInstrument("dream_goat_horn");
        FEEL_GOAT_HORN = getInstrument("feel_goat_horn");
        PONDER_GOAT_HORN = getInstrument("ponder_goat_horn");
        SEEK_GOAT_HORN = getInstrument("seek_goat_horn");
        SING_GOAT_HORN = getInstrument("sing_goat_horn");
        YEARN_GOAT_HORN = getInstrument("yearn_goat_horn");
    }
}
