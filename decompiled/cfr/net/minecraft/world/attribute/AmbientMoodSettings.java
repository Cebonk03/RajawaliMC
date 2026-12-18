/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.world.attribute;

import com.mojang.datafixers.kinds.Applicative;
import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.Holder;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;

public record AmbientMoodSettings(Holder<SoundEvent> soundEvent, int tickDelay, int blockSearchExtent, double soundPositionOffset) {
    public static final Codec<AmbientMoodSettings> CODEC = RecordCodecBuilder.create(instance -> instance.group(((MapCodec)SoundEvent.CODEC.fieldOf("sound")).forGetter(settings -> settings.soundEvent), ((MapCodec)Codec.INT.fieldOf("tick_delay")).forGetter(settings -> settings.tickDelay), ((MapCodec)Codec.INT.fieldOf("block_search_extent")).forGetter(settings -> settings.blockSearchExtent), ((MapCodec)Codec.DOUBLE.fieldOf("offset")).forGetter(settings -> settings.soundPositionOffset)).apply((Applicative<AmbientMoodSettings, ?>)instance, AmbientMoodSettings::new));
    public static final AmbientMoodSettings LEGACY_CAVE_SETTINGS = new AmbientMoodSettings(SoundEvents.AMBIENT_CAVE, 6000, 8, 2.0);
    private static transient /* synthetic */ String fjJOHUlWPl = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";
}

