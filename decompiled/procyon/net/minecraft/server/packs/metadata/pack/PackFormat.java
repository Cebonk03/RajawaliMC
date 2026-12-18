// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.server.packs.metadata.pack;

import com.mojang.datafixers.util.Function4;
import com.mojang.datafixers.kinds.Applicative;
import com.mojang.datafixers.kinds.App;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.Optional;
import com.mojang.logging.LogUtils;
import java.util.Locale;
import com.mojang.serialization.MapCodec;
import com.google.common.annotations.VisibleForTesting;
import net.minecraft.server.packs.PackType;
import java.util.Iterator;
import java.util.Collection;
import java.util.Objects;
import java.util.ArrayList;
import java.util.function.Function;
import com.mojang.serialization.DataResult;
import net.minecraft.util.InclusiveRange;
import java.util.function.BiFunction;
import java.util.List;
import net.minecraft.util.ExtraCodecs;
import com.mojang.serialization.Codec;
import org.slf4j.Logger;

record PackFormat(int major, int minor) implements Comparable<PackFormat> {
    private static final Logger LOGGER;
    public static final Codec<PackFormat> BOTTOM_CODEC;
    public static final Codec<PackFormat> TOP_CODEC;
    
    private static Codec<PackFormat> fullCodec(final int defaultMinorVersion) {
        return ExtraCodecs.compactListCodec(ExtraCodecs.NON_NEGATIVE_INT, ExtraCodecs.NON_NEGATIVE_INT.listOf(1, 256)).xmap(list -> (list.size() > 1) ? of(list.getFirst(), list.get(1)) : of(list.getFirst(), defaultMinorVersion), packFormat -> (packFormat.minor != defaultMinorVersion) ? List.of(packFormat.major(), packFormat.minor()) : List.of(packFormat.major()));
    }
    
    public static <ResultType, HolderType extends IntermediaryFormatHolder> DataResult<List<ResultType>> validateHolderList(final List<HolderType> holderList, final int versionThreshold, final BiFunction<HolderType, InclusiveRange<PackFormat>, ResultType> mapper) {
        final int i = holderList.stream().map((Function<? super Object, ?>)IntermediaryFormatHolder::format).mapToInt(IntermediaryFormat::effectiveMinMajorVersion).min().orElse(Integer.MAX_VALUE);
        final List<ResultType> list = new ArrayList<ResultType>(holderList.size());
        for (HolderType intermediaryFormatHolder : holderList) {
            final IntermediaryFormat intermediaryFormat = intermediaryFormatHolder.format();
            if (intermediaryFormat.min().isEmpty() && intermediaryFormat.max().isEmpty() && intermediaryFormat.supported().isEmpty()) {
                PackFormat.LOGGER.warn("Unknown or broken overlay entry {}", intermediaryFormatHolder);
            }
            else {
                final DataResult<InclusiveRange<PackFormat>> dataResult = intermediaryFormat.validate(versionThreshold, false, i <= versionThreshold, "Overlay \"" + String.valueOf(intermediaryFormatHolder), "formats");
                if (!dataResult.isSuccess()) {
                    final DataResult.Error obj = dataResult.error().get();
                    Objects.requireNonNull(obj);
                    return (DataResult<List<ResultType>>)DataResult.error(obj::message);
                }
                list.add(mapper.apply(intermediaryFormatHolder, dataResult.getOrThrow()));
            }
        }
        return DataResult.success(List.copyOf((Collection<? extends ResultType>)list));
    }
    
    @VisibleForTesting
    public static int lastPreMinorVersion(final PackType packType) {
        return switch (packType) {
            default -> throw new MatchException(null, null);
            case CLIENT_RESOURCES -> 64;
            case SERVER_DATA -> 81;
        };
    }
    
    public static MapCodec<InclusiveRange<PackFormat>> packCodec(final PackType packType) {
        final int i = lastPreMinorVersion(packType);
        return IntermediaryFormat.PACK_CODEC.flatXmap(intermediaryFormat -> intermediaryFormat.validate(i, true, false, "Pack", "supported_formats"), inclusiveRange -> DataResult.success(IntermediaryFormat.fromRange(inclusiveRange, i)));
    }
    
    public static PackFormat of(final int major, final int minor) {
        return new PackFormat(major, minor);
    }
    
    public static PackFormat of(final int major) {
        return new PackFormat(major, 0);
    }
    
    public InclusiveRange<PackFormat> minorRange() {
        return new InclusiveRange<PackFormat>(this, of(this.major, Integer.MAX_VALUE));
    }
    
    @Override
    public int compareTo(final PackFormat packFormat) {
        final int i = Integer.compare(this.major(), packFormat.major());
        return (i != 0) ? i : Integer.compare(this.minor(), packFormat.minor());
    }
    
    @Override
    public String toString() {
        return (this.minor == Integer.MAX_VALUE) ? String.format(Locale.ROOT, "%d.*", this.major()) : String.format(Locale.ROOT, "%d.%d", this.major(), this.minor());
    }
    
    static {
        LOGGER = LogUtils.getLogger();
        BOTTOM_CODEC = fullCodec(0);
        TOP_CODEC = fullCodec(Integer.MAX_VALUE);
    }
    
    record IntermediaryFormat(Optional<PackFormat> min, Optional<PackFormat> max, Optional<Integer> format, Optional<InclusiveRange<Integer>> supported) {
        static final MapCodec<IntermediaryFormat> PACK_CODEC;
        public static final MapCodec<IntermediaryFormat> OVERLAY_CODEC;
        
        public static IntermediaryFormat fromRange(final InclusiveRange<PackFormat> range, final int versionThreshold) {
            final InclusiveRange<Integer> inclusiveRange = range.map((Function<? super PackFormat, ? extends Integer>)PackFormat::major);
            return new IntermediaryFormat(Optional.of(range.minInclusive()), Optional.of(range.maxInclusive()), inclusiveRange.isValueInRange(versionThreshold) ? Optional.of(inclusiveRange.minInclusive()) : Optional.empty(), inclusiveRange.isValueInRange(versionThreshold) ? Optional.of(new InclusiveRange<Integer>(inclusiveRange.minInclusive(), inclusiveRange.maxInclusive())) : Optional.empty());
        }
        
        public int effectiveMinMajorVersion() {
            if (this.min.isPresent()) {
                return this.supported.isPresent() ? Math.min(this.min.get().major(), this.supported.get().minInclusive()) : this.min.get().major();
            }
            return this.supported.isPresent() ? this.supported.get().minInclusive() : Integer.MAX_VALUE;
        }
        
        public DataResult<InclusiveRange<PackFormat>> validate(final int versionThreshold, final boolean requireOldFormat, final boolean requireNewFormat, final String contextLabel, final String oldFormatsKey) {
            if (this.min.isPresent() != this.max.isPresent()) {
                return DataResult.error(() -> contextLabel + " missing field, must declare both min_format and max_format");
            }
            if (requireNewFormat && this.supported.isEmpty()) {
                return DataResult.error(() -> contextLabel + " missing required field " + oldFormatsKey + ", must be present in all overlays for any overlays to work across game versions");
            }
            if (this.min.isPresent()) {
                return this.validateNewFormat(versionThreshold, requireOldFormat, requireNewFormat, contextLabel, oldFormatsKey);
            }
            if (this.supported.isPresent()) {
                return this.validateOldFormat(versionThreshold, requireOldFormat, contextLabel, oldFormatsKey);
            }
            if (requireOldFormat && this.format.isPresent()) {
                final int i = this.format.get();
                return (i > versionThreshold) ? DataResult.error(() -> contextLabel + " declares support for version newer than " + versionThreshold + ", but is missing mandatory fields min_format and max_format") : DataResult.success(new InclusiveRange<PackFormat>(PackFormat.of(i)));
            }
            return DataResult.error(() -> contextLabel + " could not be parsed, missing format version information");
        }
        
        private DataResult<InclusiveRange<PackFormat>> validateNewFormat(final int versionThreshold, final boolean requireOldFormat, final boolean requireNewFormat, final String contextLabel, final String oldFormatsKey) {
            final int major = this.min.get().major();
            final int major2 = this.max.get().major();
            if (this.min.get().compareTo(this.max.get()) > 0) {
                return DataResult.error(() -> contextLabel + " min_format (" + String.valueOf(this.min.get()) + ") is greater than max_format (" + String.valueOf(this.max.get()));
            }
            if (major > versionThreshold && !requireNewFormat) {
                if (this.supported.isPresent()) {
                    return DataResult.error(() -> contextLabel + " key " + oldFormatsKey + " is deprecated starting from pack format " + (versionThreshold + 1) + ". Remove " + oldFormatsKey + " from your pack.mcmeta.");
                }
                if (requireOldFormat && this.format.isPresent()) {
                    final String string = this.validatePackFormatForRange(major, major2);
                    if (string != null) {
                        return DataResult.error(() -> string);
                    }
                }
            }
            else {
                if (!this.supported.isPresent()) {
                    return DataResult.error(() -> contextLabel + " declares support for format " + major + ", but game versions supporting formats 17 to " + versionThreshold + " require a " + oldFormatsKey + " field. Add \"" + oldFormatsKey + "\": [" + major + ", " + versionThreshold + "] or require a version greater or equal to " + (versionThreshold + 1) + ".0.");
                }
                final InclusiveRange<Integer> inclusiveRange = this.supported.get();
                if (inclusiveRange.minInclusive() != major) {
                    return DataResult.error(() -> contextLabel + " version declaration mismatch between " + oldFormatsKey + " (from " + String.valueOf(inclusiveRange.minInclusive()) + ") and min_format (" + String.valueOf(this.min.get()));
                }
                if (inclusiveRange.maxInclusive() != major2 && inclusiveRange.maxInclusive() != versionThreshold) {
                    return DataResult.error(() -> contextLabel + " version declaration mismatch between " + oldFormatsKey + " (up to " + String.valueOf(inclusiveRange.maxInclusive()) + ") and max_format (" + String.valueOf(this.max.get()));
                }
                if (requireOldFormat) {
                    if (!this.format.isPresent()) {
                        return DataResult.error(() -> contextLabel + " declares support for formats up to " + versionThreshold + ", but game versions supporting formats 17 to " + versionThreshold + " require a pack_format field. Add \"pack_format\": " + major + " or require a version greater or equal to " + (versionThreshold + 1) + ".0.");
                    }
                    final String string2 = this.validatePackFormatForRange(major, major2);
                    if (string2 != null) {
                        final String string;
                        return DataResult.error(() -> string);
                    }
                }
            }
            return DataResult.success(new InclusiveRange<PackFormat>(this.min.get(), this.max.get()));
        }
        
        private DataResult<InclusiveRange<PackFormat>> validateOldFormat(final int versionThreshold, final boolean requireOldFormat, final String contextLabel, final String oldFormatsKey) {
            final InclusiveRange<Integer> inclusiveRange = this.supported.get();
            final int i = inclusiveRange.minInclusive();
            final int i2 = inclusiveRange.maxInclusive();
            if (i2 > versionThreshold) {
                return DataResult.error(() -> contextLabel + " declares support for version newer than " + versionThreshold + ", but is missing mandatory fields min_format and max_format");
            }
            if (requireOldFormat) {
                if (!this.format.isPresent()) {
                    return DataResult.error(() -> contextLabel + " declares support for formats up to " + versionThreshold + ", but game versions supporting formats 17 to " + versionThreshold + " require a pack_format field. Add \"pack_format\": " + i + " or require a version greater or equal to " + (versionThreshold + 1) + ".0.");
                }
                final String string = this.validatePackFormatForRange(i, i2);
                if (string != null) {
                    return DataResult.error(() -> string);
                }
            }
            return (DataResult<InclusiveRange<PackFormat>>)DataResult.success(new InclusiveRange(i, i2).map((Function)PackFormat::of));
        }
        
        private String validatePackFormatForRange(final int min, final int max) {
            final int i = this.format.get();
            if (i < min || i > max) {
                return "Pack declared support for versions " + min + " to " + max + " but declared main format is " + i;
            }
            return (i < 15) ? "Multi-version packs cannot support minimum version of less than 15, since this will leave versions in range unable to load pack." : null;
        }
        
        static {
            PACK_CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(PackFormat.BOTTOM_CODEC.optionalFieldOf("min_format").forGetter(IntermediaryFormat::min), PackFormat.TOP_CODEC.optionalFieldOf("max_format").forGetter(IntermediaryFormat::max), Codec.INT.optionalFieldOf("pack_format").forGetter(IntermediaryFormat::format), InclusiveRange.codec(Codec.INT).optionalFieldOf("supported_formats").forGetter(IntermediaryFormat::supported)).apply(instance, IntermediaryFormat::new));
            OVERLAY_CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(PackFormat.BOTTOM_CODEC.optionalFieldOf("min_format").forGetter(IntermediaryFormat::min), PackFormat.TOP_CODEC.optionalFieldOf("max_format").forGetter(IntermediaryFormat::max), InclusiveRange.codec(Codec.INT).optionalFieldOf("formats").forGetter(IntermediaryFormat::supported)).apply(instance, (optional, optional1, optional2) -> new IntermediaryFormat(optional, optional1, optional.map(PackFormat::major), optional2)));
        }
    }
    
    public interface IntermediaryFormatHolder
    {
        IntermediaryFormat format();
    }
}
