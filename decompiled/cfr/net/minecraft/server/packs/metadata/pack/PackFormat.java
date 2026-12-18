/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.server.packs.metadata.pack;

import com.google.common.annotations.VisibleForTesting;
import com.mojang.datafixers.kinds.Applicative;
import com.mojang.logging.LogUtils;
import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Optional;
import java.util.function.BiFunction;
import net.minecraft.server.packs.PackType;
import net.minecraft.util.ExtraCodecs;
import net.minecraft.util.InclusiveRange;
import org.jspecify.annotations.Nullable;
import org.slf4j.Logger;

public record PackFormat(int major, int minor) implements Comparable<PackFormat>
{
    private static final Logger LOGGER = LogUtils.getLogger();
    public static final Codec<PackFormat> BOTTOM_CODEC = PackFormat.fullCodec(0);
    public static final Codec<PackFormat> TOP_CODEC = PackFormat.fullCodec(Integer.MAX_VALUE);
    private static transient /* synthetic */ String NfTrciuAzI = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private static Codec<PackFormat> fullCodec(int defaultMinorVersion) {
        return ExtraCodecs.compactListCodec(ExtraCodecs.NON_NEGATIVE_INT, ExtraCodecs.NON_NEGATIVE_INT.listOf(1, 256)).xmap(list -> list.size() > 1 ? PackFormat.of((Integer)list.getFirst(), (Integer)list.get(1)) : PackFormat.of((Integer)list.getFirst(), defaultMinorVersion), packFormat -> packFormat.minor != defaultMinorVersion ? List.of(Integer.valueOf(packFormat.major()), Integer.valueOf(packFormat.minor())) : List.of(Integer.valueOf(packFormat.major())));
    }

    public static <ResultType, HolderType extends IntermediaryFormatHolder> DataResult<List<ResultType>> validateHolderList(List<HolderType> holderList, int versionThreshold, BiFunction<HolderType, InclusiveRange<PackFormat>, ResultType> mapper) {
        int i = holderList.stream().map(IntermediaryFormatHolder::format).mapToInt(IntermediaryFormat::effectiveMinMajorVersion).min().orElse(Integer.MAX_VALUE);
        ArrayList<ResultType> list = new ArrayList<ResultType>(holderList.size());
        for (IntermediaryFormatHolder intermediaryFormatHolder : holderList) {
            IntermediaryFormat intermediaryFormat = intermediaryFormatHolder.format();
            if (intermediaryFormat.min().isEmpty() && intermediaryFormat.max().isEmpty() && intermediaryFormat.supported().isEmpty()) {
                LOGGER.warn("Unknown or broken overlay entry {}", (Object)intermediaryFormatHolder);
                continue;
            }
            DataResult<InclusiveRange<PackFormat>> dataResult = intermediaryFormat.validate(versionThreshold, false, i <= versionThreshold, "Overlay \"" + String.valueOf(intermediaryFormatHolder) + "\"", "formats");
            if (!dataResult.isSuccess()) {
                return DataResult.error(dataResult.error().get()::message);
            }
            list.add(mapper.apply(intermediaryFormatHolder, dataResult.getOrThrow()));
        }
        return DataResult.success(List.copyOf(list));
    }

    @VisibleForTesting
    public static int lastPreMinorVersion(PackType packType) {
        return switch (packType) {
            default -> throw new MatchException(null, null);
            case PackType.CLIENT_RESOURCES -> 64;
            case PackType.SERVER_DATA -> 81;
        };
    }

    public static MapCodec<InclusiveRange<PackFormat>> packCodec(PackType packType) {
        int i = PackFormat.lastPreMinorVersion(packType);
        return IntermediaryFormat.PACK_CODEC.flatXmap(intermediaryFormat -> intermediaryFormat.validate(i, true, false, "Pack", "supported_formats"), inclusiveRange -> DataResult.success(IntermediaryFormat.fromRange(inclusiveRange, i)));
    }

    public static PackFormat of(int major, int minor) {
        return new PackFormat(major, minor);
    }

    public static PackFormat of(int major) {
        return new PackFormat(major, 0);
    }

    public InclusiveRange<PackFormat> minorRange() {
        return new InclusiveRange<PackFormat>(this, PackFormat.of(this.major, Integer.MAX_VALUE));
    }

    @Override
    public int compareTo(PackFormat packFormat) {
        int i = Integer.compare(this.major(), packFormat.major());
        return i != 0 ? i : Integer.compare(this.minor(), packFormat.minor());
    }

    @Override
    public String toString() {
        return this.minor == Integer.MAX_VALUE ? String.format(Locale.ROOT, "%d.*", this.major()) : String.format(Locale.ROOT, "%d.%d", this.major(), this.minor());
    }

    public static interface IntermediaryFormatHolder {
        public IntermediaryFormat format();
    }

    public record IntermediaryFormat(Optional<PackFormat> min, Optional<PackFormat> max, Optional<Integer> format, Optional<InclusiveRange<Integer>> supported) {
        static final MapCodec<IntermediaryFormat> PACK_CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(BOTTOM_CODEC.optionalFieldOf("min_format").forGetter(IntermediaryFormat::min), TOP_CODEC.optionalFieldOf("max_format").forGetter(IntermediaryFormat::max), Codec.INT.optionalFieldOf("pack_format").forGetter(IntermediaryFormat::format), InclusiveRange.codec(Codec.INT).optionalFieldOf("supported_formats").forGetter(IntermediaryFormat::supported)).apply((Applicative<IntermediaryFormat, ?>)instance, IntermediaryFormat::new));
        public static final MapCodec<IntermediaryFormat> OVERLAY_CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(BOTTOM_CODEC.optionalFieldOf("min_format").forGetter(IntermediaryFormat::min), TOP_CODEC.optionalFieldOf("max_format").forGetter(IntermediaryFormat::max), InclusiveRange.codec(Codec.INT).optionalFieldOf("formats").forGetter(IntermediaryFormat::supported)).apply((Applicative<IntermediaryFormat, ?>)instance, (optional, optional1, optional2) -> new IntermediaryFormat((Optional<PackFormat>)optional, (Optional<PackFormat>)optional1, optional.map(PackFormat::major), (Optional<InclusiveRange<Integer>>)optional2)));
        private static transient /* synthetic */ String XmujrDFCXs = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

        public static IntermediaryFormat fromRange(InclusiveRange<PackFormat> range, int versionThreshold) {
            InclusiveRange<Integer> inclusiveRange = range.map(PackFormat::major);
            return new IntermediaryFormat(Optional.of(range.minInclusive()), Optional.of(range.maxInclusive()), inclusiveRange.isValueInRange(versionThreshold) ? Optional.of(inclusiveRange.minInclusive()) : Optional.empty(), inclusiveRange.isValueInRange(versionThreshold) ? Optional.of(new InclusiveRange<Integer>(inclusiveRange.minInclusive(), inclusiveRange.maxInclusive())) : Optional.empty());
        }

        public int effectiveMinMajorVersion() {
            if (this.min.isPresent()) {
                return this.supported.isPresent() ? Math.min(this.min.get().major(), this.supported.get().minInclusive()) : this.min.get().major();
            }
            return this.supported.isPresent() ? this.supported.get().minInclusive() : Integer.MAX_VALUE;
        }

        public DataResult<InclusiveRange<PackFormat>> validate(int versionThreshold, boolean requireOldFormat, boolean requireNewFormat, String contextLabel, String oldFormatsKey) {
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
                int i = this.format.get();
                return i > versionThreshold ? DataResult.error(() -> contextLabel + " declares support for version newer than " + versionThreshold + ", but is missing mandatory fields min_format and max_format") : DataResult.success(new InclusiveRange<PackFormat>(PackFormat.of(i)));
            }
            return DataResult.error(() -> contextLabel + " could not be parsed, missing format version information");
        }

        private DataResult<InclusiveRange<PackFormat>> validateNewFormat(int versionThreshold, boolean requireOldFormat, boolean requireNewFormat, String contextLabel, String oldFormatsKey) {
            int major = this.min.get().major();
            int major1 = this.max.get().major();
            if (this.min.get().compareTo(this.max.get()) > 0) {
                return DataResult.error(() -> contextLabel + " min_format (" + String.valueOf(this.min.get()) + ") is greater than max_format (" + String.valueOf(this.max.get()) + ")");
            }
            if (major > versionThreshold && !requireNewFormat) {
                String string;
                if (this.supported.isPresent()) {
                    return DataResult.error(() -> contextLabel + " key " + oldFormatsKey + " is deprecated starting from pack format " + (versionThreshold + 1) + ". Remove " + oldFormatsKey + " from your pack.mcmeta.");
                }
                if (requireOldFormat && this.format.isPresent() && (string = this.validatePackFormatForRange(major, major1)) != null) {
                    return DataResult.error(() -> string);
                }
            } else {
                if (!this.supported.isPresent()) {
                    return DataResult.error(() -> contextLabel + " declares support for format " + major + ", but game versions supporting formats 17 to " + versionThreshold + " require a " + oldFormatsKey + " field. Add \"" + oldFormatsKey + "\": [" + major + ", " + versionThreshold + "] or require a version greater or equal to " + (versionThreshold + 1) + ".0.");
                }
                InclusiveRange<Integer> inclusiveRange = this.supported.get();
                if (inclusiveRange.minInclusive() != major) {
                    return DataResult.error(() -> contextLabel + " version declaration mismatch between " + oldFormatsKey + " (from " + String.valueOf(inclusiveRange.minInclusive()) + ") and min_format (" + String.valueOf(this.min.get()) + ")");
                }
                if (inclusiveRange.maxInclusive() != major1 && inclusiveRange.maxInclusive() != versionThreshold) {
                    return DataResult.error(() -> contextLabel + " version declaration mismatch between " + oldFormatsKey + " (up to " + String.valueOf(inclusiveRange.maxInclusive()) + ") and max_format (" + String.valueOf(this.max.get()) + ")");
                }
                if (requireOldFormat) {
                    if (!this.format.isPresent()) {
                        return DataResult.error(() -> contextLabel + " declares support for formats up to " + versionThreshold + ", but game versions supporting formats 17 to " + versionThreshold + " require a pack_format field. Add \"pack_format\": " + major + " or require a version greater or equal to " + (versionThreshold + 1) + ".0.");
                    }
                    String string = this.validatePackFormatForRange(major, major1);
                    if (string != null) {
                        return DataResult.error(() -> string);
                    }
                }
            }
            return DataResult.success(new InclusiveRange<PackFormat>(this.min.get(), this.max.get()));
        }

        private DataResult<InclusiveRange<PackFormat>> validateOldFormat(int versionThreshold, boolean requireOldFormat, String contextLabel, String oldFormatsKey) {
            InclusiveRange<Integer> inclusiveRange = this.supported.get();
            int i = inclusiveRange.minInclusive();
            int i1 = inclusiveRange.maxInclusive();
            if (i1 > versionThreshold) {
                return DataResult.error(() -> contextLabel + " declares support for version newer than " + versionThreshold + ", but is missing mandatory fields min_format and max_format");
            }
            if (requireOldFormat) {
                if (!this.format.isPresent()) {
                    return DataResult.error(() -> contextLabel + " declares support for formats up to " + versionThreshold + ", but game versions supporting formats 17 to " + versionThreshold + " require a pack_format field. Add \"pack_format\": " + i + " or require a version greater or equal to " + (versionThreshold + 1) + ".0.");
                }
                String string = this.validatePackFormatForRange(i, i1);
                if (string != null) {
                    return DataResult.error(() -> string);
                }
            }
            return DataResult.success(new InclusiveRange<Integer>(i, i1).map(PackFormat::of));
        }

        private @Nullable String validatePackFormatForRange(int min, int max) {
            int i = this.format.get();
            if (i < min || i > max) {
                return "Pack declared support for versions " + min + " to " + max + " but declared main format is " + i;
            }
            return i < 15 ? "Multi-version packs cannot support minimum version of less than 15, since this will leave versions in range unable to load pack." : null;
        }
    }
}

