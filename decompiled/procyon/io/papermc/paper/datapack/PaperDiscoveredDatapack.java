// 
// Decompiled by Procyon v0.6.0
// 

package io.papermc.paper.datapack;

import com.google.common.collect.ImmutableMap;
import io.papermc.paper.world.flag.PaperFeatureFlagProviderImpl;
import org.bukkit.FeatureFlag;
import java.util.Set;
import io.papermc.paper.adventure.PaperAdventure;
import net.kyori.adventure.text.Component;
import net.minecraft.server.packs.repository.Pack;
import net.minecraft.server.packs.repository.PackSource;
import java.util.Map;
import org.jspecify.annotations.NullMarked;

@NullMarked
public class PaperDiscoveredDatapack implements DiscoveredDatapack
{
    private static final Map<PackSource, DatapackSource> PACK_SOURCES;
    private final Pack pack;
    
    PaperDiscoveredDatapack(final Pack pack) {
        this.pack = pack;
    }
    
    @Override
    public String getName() {
        return this.pack.getId();
    }
    
    @Override
    public Component getTitle() {
        return PaperAdventure.asAdventure(this.pack.getTitle());
    }
    
    @Override
    public Component getDescription() {
        return PaperAdventure.asAdventure(this.pack.getDescription());
    }
    
    @Override
    public boolean isRequired() {
        return this.pack.isRequired();
    }
    
    @Override
    public Datapack.Compatibility getCompatibility() {
        return Datapack.Compatibility.valueOf(this.pack.getCompatibility().name());
    }
    
    @Override
    public Set<FeatureFlag> getRequiredFeatures() {
        return PaperFeatureFlagProviderImpl.fromNms(this.pack.getRequestedFeatures());
    }
    
    @Override
    public DatapackSource getSource() {
        return PaperDiscoveredDatapack.PACK_SOURCES.get(this.pack.location().source());
    }
    
    static {
        PACK_SOURCES = ImmutableMap.builder().put(PackSource.DEFAULT, DatapackSource.DEFAULT).put(PackSource.BUILT_IN, DatapackSource.BUILT_IN).put(PackSource.FEATURE, DatapackSource.FEATURE).put(PackSource.WORLD, DatapackSource.WORLD).put(PackSource.SERVER, DatapackSource.SERVER).put(PluginPackSource.INSTANCE, DatapackSource.PLUGIN).buildOrThrow();
    }
}
