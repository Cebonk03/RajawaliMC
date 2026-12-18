// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.server.packs.metadata.pack;

import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.function.BiFunction;
import com.mojang.datafixers.kinds.Applicative;
import com.mojang.datafixers.kinds.App;
import net.minecraft.network.chat.ComponentSerialization;
import net.minecraft.server.packs.PackType;
import net.minecraft.server.packs.metadata.MetadataSectionType;
import com.mojang.serialization.Codec;
import net.minecraft.util.InclusiveRange;
import net.minecraft.network.chat.Component;

record PackMetadataSection(Component description, InclusiveRange<PackFormat> supportedFormats) {
    private static final Codec<PackMetadataSection> FALLBACK_CODEC;
    public static final MetadataSectionType<PackMetadataSection> CLIENT_TYPE;
    public static final MetadataSectionType<PackMetadataSection> SERVER_TYPE;
    public static final MetadataSectionType<PackMetadataSection> FALLBACK_TYPE;
    
    private static Codec<PackMetadataSection> codecForPackType(final PackType packType) {
        return RecordCodecBuilder.create(instance -> instance.group(ComponentSerialization.CODEC.fieldOf("description").forGetter(PackMetadataSection::description), PackFormat.packCodec(packType).forGetter(PackMetadataSection::supportedFormats)).apply(instance, PackMetadataSection::new));
    }
    
    public static MetadataSectionType<PackMetadataSection> forPackType(final PackType packType) {
        return switch (packType) {
            default -> throw new MatchException(null, null);
            case CLIENT_RESOURCES -> PackMetadataSection.CLIENT_TYPE;
            case SERVER_DATA -> PackMetadataSection.SERVER_TYPE;
        };
    }
    
    static {
        FALLBACK_CODEC = RecordCodecBuilder.create(instance -> instance.group(ComponentSerialization.CODEC.fieldOf("description").forGetter(PackMetadataSection::description)).apply(instance, component -> {
            new PackMetadataSection(component, new InclusiveRange<PackFormat>(PackFormat.of(Integer.MAX_VALUE)));
            return;
        }));
        CLIENT_TYPE = new MetadataSectionType<PackMetadataSection>("pack", codecForPackType(PackType.CLIENT_RESOURCES));
        SERVER_TYPE = new MetadataSectionType<PackMetadataSection>("pack", codecForPackType(PackType.SERVER_DATA));
        FALLBACK_TYPE = new MetadataSectionType<PackMetadataSection>("pack", PackMetadataSection.FALLBACK_CODEC);
    }
}
