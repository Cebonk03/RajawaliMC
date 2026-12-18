/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.world.entity.variant;

import com.mojang.datafixers.kinds.Applicative;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.advancements.criterion.MinMaxBounds;
import net.minecraft.world.attribute.EnvironmentAttributes;
import net.minecraft.world.entity.variant.SpawnCondition;
import net.minecraft.world.entity.variant.SpawnContext;
import net.minecraft.world.level.MoonPhase;
import net.minecraft.world.level.dimension.DimensionType;
import net.minecraft.world.phys.Vec3;

public record MoonBrightnessCheck(MinMaxBounds.Doubles range) implements SpawnCondition
{
    public static final MapCodec<MoonBrightnessCheck> MAP_CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(((MapCodec)MinMaxBounds.Doubles.CODEC.fieldOf("range")).forGetter(MoonBrightnessCheck::range)).apply((Applicative<MoonBrightnessCheck, ?>)instance, MoonBrightnessCheck::new));
    private static transient /* synthetic */ String TpGvKmyIDj = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    @Override
    public boolean test(SpawnContext context) {
        MoonPhase moonPhase = context.environmentAttributes().getValue(EnvironmentAttributes.MOON_PHASE, Vec3.atCenterOf(context.pos()));
        float f = DimensionType.MOON_BRIGHTNESS_PER_PHASE[moonPhase.index()];
        return this.range.matches(f);
    }

    public MapCodec<MoonBrightnessCheck> codec() {
        return MAP_CODEC;
    }
}

