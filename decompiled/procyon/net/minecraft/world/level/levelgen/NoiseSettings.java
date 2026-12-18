// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.levelgen;

import java.util.function.Function;
import com.mojang.datafixers.util.Function4;
import com.mojang.datafixers.kinds.Applicative;
import com.mojang.datafixers.kinds.App;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.world.level.LevelHeightAccessor;
import net.minecraft.core.QuartPos;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.Codec;

record NoiseSettings(int minY, int height, int noiseSizeHorizontal, int noiseSizeVertical) {
    public static final Codec<NoiseSettings> CODEC;
    protected static final NoiseSettings OVERWORLD_NOISE_SETTINGS;
    protected static final NoiseSettings NETHER_NOISE_SETTINGS;
    protected static final NoiseSettings END_NOISE_SETTINGS;
    protected static final NoiseSettings CAVES_NOISE_SETTINGS;
    protected static final NoiseSettings FLOATING_ISLANDS_NOISE_SETTINGS;
    
    private static DataResult<NoiseSettings> guardY(final NoiseSettings settings) {
        if (settings.minY() + settings.height() > 2032) {
            return DataResult.error(() -> "min_y + height cannot be higher than: 2032");
        }
        if (settings.height() % 16 != 0) {
            return DataResult.error(() -> "height has to be a multiple of 16");
        }
        return (settings.minY() % 16 != 0) ? DataResult.error(() -> "min_y has to be a multiple of 16") : DataResult.success(settings);
    }
    
    public static NoiseSettings create(final int minY, final int height, final int noiseSizeHorizontal, final int noiseSizeVertical) {
        final NoiseSettings noiseSettings = new NoiseSettings(minY, height, noiseSizeHorizontal, noiseSizeVertical);
        guardY(noiseSettings).error().ifPresent(error -> {
            throw new IllegalStateException(error.message());
        });
        return noiseSettings;
    }
    
    public int getCellHeight() {
        return QuartPos.toBlock(this.noiseSizeVertical());
    }
    
    public int getCellWidth() {
        return QuartPos.toBlock(this.noiseSizeHorizontal());
    }
    
    public NoiseSettings clampToHeightAccessor(final LevelHeightAccessor heightAccessor) {
        final int max = Math.max(this.minY, heightAccessor.getMinY());
        final int i = Math.min(this.minY + this.height, heightAccessor.getMaxY() + 1) - max;
        return new NoiseSettings(max, i, this.noiseSizeHorizontal, this.noiseSizeVertical);
    }
    
    static {
        CODEC = RecordCodecBuilder.create(instance -> instance.group(Codec.intRange(-2032, 2031).fieldOf("min_y").forGetter(NoiseSettings::minY), Codec.intRange(0, 4064).fieldOf("height").forGetter(NoiseSettings::height), Codec.intRange(1, 4).fieldOf("size_horizontal").forGetter(NoiseSettings::noiseSizeHorizontal), Codec.intRange(1, 4).fieldOf("size_vertical").forGetter(NoiseSettings::noiseSizeVertical)).apply(instance, NoiseSettings::new)).comapFlatMap((Function<? super Object, ? extends DataResult<? extends NoiseSettings>>)NoiseSettings::guardY, (Function<? super NoiseSettings, ?>)Function.identity());
        OVERWORLD_NOISE_SETTINGS = create(-64, 384, 1, 2);
        NETHER_NOISE_SETTINGS = create(0, 128, 1, 2);
        END_NOISE_SETTINGS = create(0, 128, 2, 1);
        CAVES_NOISE_SETTINGS = create(-64, 192, 1, 2);
        FLOATING_ISLANDS_NOISE_SETTINGS = create(0, 256, 2, 1);
    }
}
