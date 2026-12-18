// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.server.packs;

import java.util.function.BiFunction;
import net.minecraft.util.InclusiveRange;
import net.minecraft.server.packs.metadata.pack.PackFormat;
import com.google.common.annotations.VisibleForTesting;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.function.Function;
import com.mojang.datafixers.kinds.Applicative;
import com.mojang.datafixers.kinds.App;
import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import net.minecraft.server.packs.metadata.MetadataSectionType;
import java.util.regex.Pattern;
import java.util.List;

record OverlayMetadataSection(List<OverlayEntry> overlays) {
    private static final Pattern DIR_VALIDATOR;
    public static final MetadataSectionType<OverlayMetadataSection> CLIENT_TYPE;
    public static final MetadataSectionType<OverlayMetadataSection> SERVER_TYPE;
    
    private static DataResult<String> validateOverlayDir(final String directoryName) {
        return OverlayMetadataSection.DIR_VALIDATOR.matcher(directoryName).matches() ? DataResult.success(directoryName) : DataResult.error(() -> directoryName + " is not accepted directory name");
    }
    
    @VisibleForTesting
    public static Codec<OverlayMetadataSection> codecForPackType(final PackType packType) {
        return RecordCodecBuilder.create(instance -> instance.group(OverlayEntry.listCodecForPackType(packType).fieldOf("entries").forGetter(OverlayMetadataSection::overlays)).apply(instance, OverlayMetadataSection::new));
    }
    
    public static MetadataSectionType<OverlayMetadataSection> forPackType(final PackType packType) {
        return switch (packType) {
            default -> throw new MatchException(null, null);
            case CLIENT_RESOURCES -> OverlayMetadataSection.CLIENT_TYPE;
            case SERVER_DATA -> OverlayMetadataSection.SERVER_TYPE;
        };
    }
    
    public List<String> overlaysForVersion(final PackFormat packFormat) {
        return this.overlays.stream().filter(overlay -> overlay.isApplicable(packFormat)).map((Function<? super Object, ? extends String>)OverlayEntry::overlay).toList();
    }
    
    static {
        DIR_VALIDATOR = Pattern.compile("[-_a-zA-Z0-9.]+");
        CLIENT_TYPE = new MetadataSectionType<OverlayMetadataSection>("overlays", codecForPackType(PackType.CLIENT_RESOURCES));
        SERVER_TYPE = new MetadataSectionType<OverlayMetadataSection>("overlays", codecForPackType(PackType.SERVER_DATA));
    }
    
    record OverlayEntry(InclusiveRange<PackFormat> format, String overlay) {
        static Codec<List<OverlayEntry>> listCodecForPackType(final PackType packType) {
            final int i = PackFormat.lastPreMinorVersion(packType);
            return IntermediateEntry.CODEC.listOf().flatXmap(list -> PackFormat.validateHolderList((List<IntermediateEntry>)list, i, (intermediateEntry, inclusiveRange) -> new OverlayEntry(inclusiveRange, intermediateEntry.overlay())), list -> DataResult.success(list.stream().map(overlayEntry -> new IntermediateEntry(PackFormat.IntermediaryFormat.fromRange(overlayEntry.format(), i), overlayEntry.overlay())).toList()));
        }
        
        public boolean isApplicable(final PackFormat packFormat) {
            return this.format.isValueInRange(packFormat);
        }
        
        record IntermediateEntry(PackFormat.IntermediaryFormat format, String overlay) implements PackFormat.IntermediaryFormatHolder {
            static final Codec<IntermediateEntry> CODEC;
            
            @Override
            public String toString() {
                return this.overlay;
            }
            
            static {
                CODEC = RecordCodecBuilder.create(instance -> instance.group(PackFormat.IntermediaryFormat.OVERLAY_CODEC.forGetter(IntermediateEntry::format), Codec.STRING.validate(OverlayMetadataSection::validateOverlayDir).fieldOf("directory").forGetter(IntermediateEntry::overlay)).apply(instance, IntermediateEntry::new));
            }
        }
    }
}
