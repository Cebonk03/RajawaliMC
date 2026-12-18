// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.server.packs;

import java.util.function.Function;
import com.mojang.datafixers.kinds.Applicative;
import net.minecraft.world.flag.FeatureFlags;
import com.mojang.datafixers.kinds.App;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.server.packs.metadata.MetadataSectionType;
import com.mojang.serialization.Codec;
import net.minecraft.world.flag.FeatureFlagSet;

record FeatureFlagsMetadataSection(FeatureFlagSet flags) {
    private static final Codec<FeatureFlagsMetadataSection> CODEC;
    public static final MetadataSectionType<FeatureFlagsMetadataSection> TYPE;
    
    static {
        CODEC = RecordCodecBuilder.create(instance -> instance.group(FeatureFlags.CODEC.fieldOf("enabled").forGetter(FeatureFlagsMetadataSection::flags)).apply(instance, FeatureFlagsMetadataSection::new));
        TYPE = new MetadataSectionType<FeatureFlagsMetadataSection>("features", FeatureFlagsMetadataSection.CODEC);
    }
}
