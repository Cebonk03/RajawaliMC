// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.item;

import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.RegistryFixedCodec;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.codec.ByteBufCodecs;
import com.mojang.datafixers.util.Function4;
import com.mojang.datafixers.kinds.Applicative;
import net.minecraft.util.ExtraCodecs;
import net.minecraft.network.chat.ComponentSerialization;
import com.mojang.datafixers.kinds.App;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.component.DataComponents;
import java.util.Optional;
import net.minecraft.core.HolderLookup;
import net.minecraft.util.Mth;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import com.mojang.serialization.Codec;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.core.Holder;

record JukeboxSong(Holder<SoundEvent> soundEvent, Component description, float lengthInSeconds, int comparatorOutput) {
    public static final Codec<JukeboxSong> DIRECT_CODEC;
    public static final StreamCodec<RegistryFriendlyByteBuf, JukeboxSong> DIRECT_STREAM_CODEC;
    public static final Codec<Holder<JukeboxSong>> CODEC;
    public static final StreamCodec<RegistryFriendlyByteBuf, Holder<JukeboxSong>> STREAM_CODEC;
    private static final int SONG_END_PADDING_TICKS = 20;
    
    public int lengthInTicks() {
        return Mth.ceil(this.lengthInSeconds * 20.0f);
    }
    
    public boolean hasFinished(final long ticksSinceSongStarted) {
        return ticksSinceSongStarted >= this.lengthInTicks() + 20;
    }
    
    public static Optional<Holder<JukeboxSong>> fromStack(final HolderLookup.Provider registries, final ItemStack stack) {
        final JukeboxPlayable jukeboxPlayable = stack.get((DataComponentType<? extends JukeboxPlayable>)DataComponents.JUKEBOX_PLAYABLE);
        return (jukeboxPlayable != null) ? jukeboxPlayable.song().unwrap(registries) : Optional.empty();
    }
    
    static {
        DIRECT_CODEC = RecordCodecBuilder.create(instance -> instance.group(SoundEvent.CODEC.fieldOf("sound_event").forGetter(JukeboxSong::soundEvent), ComponentSerialization.CODEC.fieldOf("description").forGetter(JukeboxSong::description), ExtraCodecs.POSITIVE_FLOAT.fieldOf("length_in_seconds").forGetter(JukeboxSong::lengthInSeconds), ExtraCodecs.intRange(0, 15).fieldOf("comparator_output").forGetter(JukeboxSong::comparatorOutput)).apply(instance, JukeboxSong::new));
        DIRECT_STREAM_CODEC = StreamCodec.composite((StreamCodec<? super RegistryFriendlyByteBuf, Holder<SoundEvent>>)SoundEvent.STREAM_CODEC, JukeboxSong::soundEvent, (StreamCodec<? super RegistryFriendlyByteBuf, Component>)ComponentSerialization.STREAM_CODEC, JukeboxSong::description, (StreamCodec<? super RegistryFriendlyByteBuf, Float>)ByteBufCodecs.FLOAT, JukeboxSong::lengthInSeconds, (StreamCodec<? super RegistryFriendlyByteBuf, Integer>)ByteBufCodecs.VAR_INT, JukeboxSong::comparatorOutput, JukeboxSong::new);
        CODEC = RegistryFixedCodec.create((ResourceKey<? extends Registry<Object>>)Registries.JUKEBOX_SONG);
        STREAM_CODEC = ByteBufCodecs.holder(Registries.JUKEBOX_SONG, JukeboxSong.DIRECT_STREAM_CODEC);
    }
}
