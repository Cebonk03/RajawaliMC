// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.item;

import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Util;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.core.Holder;
import net.minecraft.data.worldgen.BootstrapContext;
import net.minecraft.core.Registry;
import net.minecraft.resources.Identifier;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;

public interface Instruments
{
    public static final int GOAT_HORN_RANGE_BLOCKS = 256;
    public static final float GOAT_HORN_DURATION = 7.0f;
    public static final ResourceKey<Instrument> PONDER_GOAT_HORN = create("ponder_goat_horn");
    public static final ResourceKey<Instrument> SING_GOAT_HORN = create("sing_goat_horn");
    public static final ResourceKey<Instrument> SEEK_GOAT_HORN = create("seek_goat_horn");
    public static final ResourceKey<Instrument> FEEL_GOAT_HORN = create("feel_goat_horn");
    public static final ResourceKey<Instrument> ADMIRE_GOAT_HORN = create("admire_goat_horn");
    public static final ResourceKey<Instrument> CALL_GOAT_HORN = create("call_goat_horn");
    public static final ResourceKey<Instrument> YEARN_GOAT_HORN = create("yearn_goat_horn");
    public static final ResourceKey<Instrument> DREAM_GOAT_HORN = create("dream_goat_horn");
    
    default ResourceKey<Instrument> create(final String name) {
        return ResourceKey.create((ResourceKey<? extends Registry<Instrument>>)Registries.INSTRUMENT, Identifier.withDefaultNamespace(name));
    }
    
    default void bootstrap(final BootstrapContext<Instrument> context) {
        register(context, Instruments.PONDER_GOAT_HORN, SoundEvents.GOAT_HORN_SOUND_VARIANTS.get(0), 7.0f, 256.0f);
        register(context, Instruments.SING_GOAT_HORN, SoundEvents.GOAT_HORN_SOUND_VARIANTS.get(1), 7.0f, 256.0f);
        register(context, Instruments.SEEK_GOAT_HORN, SoundEvents.GOAT_HORN_SOUND_VARIANTS.get(2), 7.0f, 256.0f);
        register(context, Instruments.FEEL_GOAT_HORN, SoundEvents.GOAT_HORN_SOUND_VARIANTS.get(3), 7.0f, 256.0f);
        register(context, Instruments.ADMIRE_GOAT_HORN, SoundEvents.GOAT_HORN_SOUND_VARIANTS.get(4), 7.0f, 256.0f);
        register(context, Instruments.CALL_GOAT_HORN, SoundEvents.GOAT_HORN_SOUND_VARIANTS.get(5), 7.0f, 256.0f);
        register(context, Instruments.YEARN_GOAT_HORN, SoundEvents.GOAT_HORN_SOUND_VARIANTS.get(6), 7.0f, 256.0f);
        register(context, Instruments.DREAM_GOAT_HORN, SoundEvents.GOAT_HORN_SOUND_VARIANTS.get(7), 7.0f, 256.0f);
    }
    
    default void register(final BootstrapContext<Instrument> context, final ResourceKey<Instrument> key, final Holder<SoundEvent> soundEvent, final float useDuration, final float range) {
        final MutableComponent mutableComponent = Component.translatable(Util.makeDescriptionId("instrument", key.identifier()));
        context.register(key, new Instrument(soundEvent, useDuration, range, mutableComponent));
    }
}
