// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.server.packs.repository;

import java.util.function.Function;
import com.mojang.logging.LogUtils;
import net.minecraft.network.chat.Component;
import net.minecraft.server.packs.PackResources;
import java.util.List;
import net.minecraft.server.packs.OverlayMetadataSection;
import net.minecraft.world.flag.FeatureFlagSet;
import net.minecraft.server.packs.FeatureFlagsMetadataSection;
import net.minecraft.server.packs.metadata.pack.PackMetadataSection;
import net.minecraft.server.packs.metadata.pack.PackFormat;
import net.minecraft.SharedConstants;
import net.minecraft.server.packs.PackType;
import net.minecraft.server.packs.PackSelectionConfig;
import net.minecraft.server.packs.PackLocationInfo;
import org.slf4j.Logger;

public class Pack
{
    private static final Logger LOGGER;
    private final PackLocationInfo location;
    public final ResourcesSupplier resources;
    private final Metadata metadata;
    private final PackSelectionConfig selectionConfig;
    
    public static Pack readMetaAndCreate(final PackLocationInfo location, final ResourcesSupplier resources, final PackType packType, final PackSelectionConfig selectionConfig) {
        final PackFormat packFormat = SharedConstants.getCurrentVersion().packVersion(packType);
        final Metadata packMetadata = readPackMetadata(location, resources, packFormat, packType);
        return (packMetadata != null) ? new Pack(location, resources, packMetadata, selectionConfig) : null;
    }
    
    public Pack(final PackLocationInfo location, final ResourcesSupplier resources, final Metadata metadata, final PackSelectionConfig selectionConfig) {
        this.location = location;
        this.resources = resources;
        this.metadata = metadata;
        this.selectionConfig = selectionConfig;
    }
    
    public static Metadata readPackMetadata(final PackLocationInfo location, final ResourcesSupplier resources, final PackFormat packFormat, final PackType packType) {
        try {
            Metadata var11;
            try (final PackResources packResources = resources.openPrimary(location)) {
                PackMetadataSection packMetadataSection = packResources.getMetadataSection(PackMetadataSection.forPackType(packType));
                if (packMetadataSection == null) {
                    packMetadataSection = packResources.getMetadataSection(PackMetadataSection.FALLBACK_TYPE);
                }
                if (packMetadataSection == null) {
                    Pack.LOGGER.warn("Missing metadata in pack {}", location.id());
                    final Metadata metadata = null;
                    if (packResources != null) {
                        packResources.close();
                    }
                    return metadata;
                }
                final FeatureFlagsMetadataSection featureFlagsMetadataSection = packResources.getMetadataSection(FeatureFlagsMetadataSection.TYPE);
                final FeatureFlagSet featureFlagSet = (featureFlagsMetadataSection != null) ? featureFlagsMetadataSection.flags() : FeatureFlagSet.of();
                final PackCompatibility packCompatibility = PackCompatibility.forVersion(packMetadataSection.supportedFormats(), packFormat);
                final OverlayMetadataSection overlayMetadataSection = packResources.getMetadataSection(OverlayMetadataSection.forPackType(packType));
                final List<String> list = (overlayMetadataSection != null) ? overlayMetadataSection.overlaysForVersion(packFormat) : List.of();
                var11 = new Metadata(packMetadataSection.description(), packCompatibility, featureFlagSet, list);
            }
            return var11;
        }
        catch (final Exception var12) {
            Pack.LOGGER.warn("Failed to read pack {} metadata", location.id(), var12);
            return null;
        }
    }
    
    public PackLocationInfo location() {
        return this.location;
    }
    
    public Component getTitle() {
        return this.location.title();
    }
    
    public Component getDescription() {
        return this.metadata.description();
    }
    
    public Component getChatLink(final boolean green) {
        return this.location.createChatLink(green, this.metadata.description);
    }
    
    public PackCompatibility getCompatibility() {
        return this.metadata.compatibility();
    }
    
    public FeatureFlagSet getRequestedFeatures() {
        return this.metadata.requestedFeatures();
    }
    
    public PackResources open() {
        return this.resources.openFull(this.location, this.metadata);
    }
    
    public String getId() {
        return this.location.id();
    }
    
    public PackSelectionConfig selectionConfig() {
        return this.selectionConfig;
    }
    
    public boolean isRequired() {
        return this.selectionConfig.required();
    }
    
    public boolean isFixedPosition() {
        return this.selectionConfig.fixedPosition();
    }
    
    public Position getDefaultPosition() {
        return this.selectionConfig.defaultPosition();
    }
    
    public PackSource getPackSource() {
        return this.location.source();
    }
    
    @Override
    public boolean equals(final Object other) {
        if (this != other) {
            if (other instanceof final Pack pack) {
                if (this.location.equals(pack.location)) {
                    return true;
                }
            }
            return false;
        }
        return true;
    }
    
    @Override
    public int hashCode() {
        return this.location.hashCode();
    }
    
    static {
        LOGGER = LogUtils.getLogger();
    }
    
    record Metadata(Component description, PackCompatibility compatibility, FeatureFlagSet requestedFeatures, List<String> overlays) {}
    
    public enum Position
    {
        TOP, 
        BOTTOM;
        
        public <T> int insert(final List<T> list, final T element, final Function<T, PackSelectionConfig> packFactory, final boolean flipPosition) {
            final Position position = flipPosition ? this.opposite() : this;
            if (position == Position.BOTTOM) {
                int i;
                for (i = 0; i < list.size(); ++i) {
                    final PackSelectionConfig packSelectionConfig = packFactory.apply(list.get(i));
                    if (!packSelectionConfig.fixedPosition()) {
                        break;
                    }
                    if (packSelectionConfig.defaultPosition() != this) {
                        break;
                    }
                }
                list.add(i, element);
                return i;
            }
            int i;
            for (i = list.size() - 1; i >= 0; --i) {
                final PackSelectionConfig packSelectionConfig = packFactory.apply(list.get(i));
                if (!packSelectionConfig.fixedPosition()) {
                    break;
                }
                if (packSelectionConfig.defaultPosition() != this) {
                    break;
                }
            }
            list.add(i + 1, element);
            return i + 1;
        }
        
        public Position opposite() {
            return (this == Position.TOP) ? Position.BOTTOM : Position.TOP;
        }
    }
    
    public interface ResourcesSupplier
    {
        PackResources openPrimary(final PackLocationInfo p0);
        
        PackResources openFull(final PackLocationInfo p0, final Metadata p1);
    }
}
