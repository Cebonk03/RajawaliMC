// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.levelgen;

import com.mojang.datafixers.util.Function3;
import com.mojang.datafixers.kinds.Applicative;
import net.minecraft.world.level.levelgen.feature.configurations.GeodeConfiguration;
import com.mojang.datafixers.kinds.App;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.mojang.serialization.Codec;

public class GeodeCrackSettings
{
    public static final Codec<GeodeCrackSettings> CODEC;
    public final double generateCrackChance;
    public final double baseCrackSize;
    public final int crackPointOffset;
    
    public GeodeCrackSettings(final double generateCrackChance, final double baseCrackSize, final int crackPointOffset) {
        this.generateCrackChance = generateCrackChance;
        this.baseCrackSize = baseCrackSize;
        this.crackPointOffset = crackPointOffset;
    }
    
    static {
        CODEC = RecordCodecBuilder.create(instance -> instance.group(GeodeConfiguration.CHANCE_RANGE.fieldOf("generate_crack_chance").orElse(1.0).forGetter(geodeCrackSettings -> geodeCrackSettings.generateCrackChance), Codec.doubleRange(0.0, 5.0).fieldOf("base_crack_size").orElse(2.0).forGetter(geodeCrackSettings -> geodeCrackSettings.baseCrackSize), Codec.intRange(0, 10).fieldOf("crack_point_offset").orElse(2).forGetter(geodeCrackSettings -> geodeCrackSettings.crackPointOffset)).apply(instance, GeodeCrackSettings::new));
    }
}
