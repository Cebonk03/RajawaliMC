// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.attribute;

import com.mojang.datafixers.util.Function3;
import com.mojang.datafixers.kinds.Applicative;
import com.mojang.datafixers.kinds.App;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.sounds.Musics;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.core.Holder;
import com.mojang.serialization.Codec;
import net.minecraft.sounds.Music;
import java.util.Optional;

record BackgroundMusic(Optional<Music> defaultMusic, Optional<Music> creativeMusic, Optional<Music> underwaterMusic) {
    public static final BackgroundMusic EMPTY;
    public static final BackgroundMusic OVERWORLD;
    public static final Codec<BackgroundMusic> CODEC;
    
    public BackgroundMusic(final Music defaultMusic) {
        this(Optional.of(defaultMusic), Optional.empty(), Optional.empty());
    }
    
    public BackgroundMusic(final Holder<SoundEvent> defaultMusic) {
        this(Musics.createGameMusic(defaultMusic));
    }
    
    public BackgroundMusic withUnderwater(final Music underwaterMusic) {
        return new BackgroundMusic(this.defaultMusic, this.creativeMusic, Optional.of(underwaterMusic));
    }
    
    public Optional<Music> select(final boolean inCreative, final boolean isUnderWater) {
        if (isUnderWater && this.underwaterMusic.isPresent()) {
            return this.underwaterMusic;
        }
        return (inCreative && this.creativeMusic.isPresent()) ? this.creativeMusic : this.defaultMusic;
    }
    
    static {
        EMPTY = new BackgroundMusic(Optional.empty(), Optional.empty(), Optional.empty());
        OVERWORLD = new BackgroundMusic(Optional.of(Musics.GAME), Optional.of(Musics.CREATIVE), Optional.empty());
        CODEC = RecordCodecBuilder.create(instance -> instance.group(Music.CODEC.optionalFieldOf("default").forGetter(BackgroundMusic::defaultMusic), Music.CODEC.optionalFieldOf("creative").forGetter(BackgroundMusic::creativeMusic), Music.CODEC.optionalFieldOf("underwater").forGetter(BackgroundMusic::underwaterMusic)).apply(instance, BackgroundMusic::new));
    }
}
