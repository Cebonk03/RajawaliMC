// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.attribute;

import com.mojang.datafixers.util.Function3;
import com.mojang.datafixers.kinds.Applicative;
import net.minecraft.util.ExtraCodecs;
import com.mojang.datafixers.kinds.App;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.mojang.serialization.Codec;
import java.util.List;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.core.Holder;
import java.util.Optional;

record AmbientSounds(Optional<Holder<SoundEvent>> loop, Optional<AmbientMoodSettings> mood, List<AmbientAdditionsSettings> additions) {
    public static final AmbientSounds EMPTY;
    public static final AmbientSounds LEGACY_CAVE_SETTINGS;
    public static final Codec<AmbientSounds> CODEC;
    
    static {
        EMPTY = new AmbientSounds(Optional.empty(), Optional.empty(), List.of());
        LEGACY_CAVE_SETTINGS = new AmbientSounds(Optional.empty(), Optional.of(AmbientMoodSettings.LEGACY_CAVE_SETTINGS), List.of());
        CODEC = RecordCodecBuilder.create(instance -> instance.group(SoundEvent.CODEC.optionalFieldOf("loop").forGetter(AmbientSounds::loop), AmbientMoodSettings.CODEC.optionalFieldOf("mood").forGetter(AmbientSounds::mood), ExtraCodecs.compactListCodec(AmbientAdditionsSettings.CODEC).optionalFieldOf("additions", List.of()).forGetter(AmbientSounds::additions)).apply(instance, AmbientSounds::new));
    }
}
