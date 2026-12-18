// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.server;

import com.mojang.logging.LogUtils;
import java.util.Collection;
import net.minecraft.core.HolderGetter;
import net.minecraft.util.ProblemReporter;
import java.util.Iterator;
import net.minecraft.advancements.TreeNodePosition;
import net.minecraft.advancements.AdvancementNode;
import org.spigotmc.SpigotConfig;
import com.google.common.collect.ImmutableMap;
import net.minecraft.util.profiling.ProfilerFiller;
import net.minecraft.server.packs.resources.ResourceManager;
import java.util.HashMap;
import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceKey;
import net.minecraft.core.registries.Registries;
import net.minecraft.core.HolderLookup;
import net.minecraft.advancements.AdvancementTree;
import net.minecraft.advancements.AdvancementHolder;
import net.minecraft.resources.Identifier;
import java.util.Map;
import org.slf4j.Logger;
import net.minecraft.advancements.Advancement;
import net.minecraft.server.packs.resources.SimpleJsonResourceReloadListener;

public class ServerAdvancementManager extends SimpleJsonResourceReloadListener<Advancement>
{
    private static final Logger LOGGER;
    public Map<Identifier, AdvancementHolder> advancements;
    private AdvancementTree tree;
    private final HolderLookup.Provider registries;
    
    public ServerAdvancementManager(final HolderLookup.Provider registries) {
        super(registries, Advancement.CODEC, Registries.ADVANCEMENT);
        this.advancements = new HashMap<Identifier, AdvancementHolder>();
        this.tree = new AdvancementTree();
        this.registries = registries;
    }
    
    @Override
    protected void apply(final Map<Identifier, Advancement> object, final ResourceManager resourceManager, final ProfilerFiller profiler) {
        final ImmutableMap.Builder<Identifier, AdvancementHolder> builder = ImmutableMap.builder();
        object.forEach((identifier, advancement) -> {
            if (SpigotConfig.disabledAdvancements != null && (SpigotConfig.disabledAdvancements.contains("*") || SpigotConfig.disabledAdvancements.contains(identifier.toString()) || SpigotConfig.disabledAdvancements.contains(identifier.getNamespace()))) {
                return;
            }
            else {
                this.validate(identifier, advancement);
                builder.put(identifier, new AdvancementHolder(identifier, advancement));
                return;
            }
        });
        this.advancements = new HashMap<Identifier, AdvancementHolder>(builder.buildOrThrow());
        final AdvancementTree advancementTree = new AdvancementTree();
        advancementTree.addAll(this.advancements.values());
        ServerAdvancementManager.LOGGER.info("Loaded {} advancements", (Object)advancementTree.nodes().size());
        for (final AdvancementNode advancementNode : advancementTree.roots()) {
            if (advancementNode.holder().value().display().isPresent()) {
                TreeNodePosition.run(advancementNode);
            }
        }
        this.tree = advancementTree;
    }
    
    private void validate(final Identifier location, final Advancement advancement) {
        final ProblemReporter.Collector collector = new ProblemReporter.Collector();
        advancement.validate(collector, this.registries);
        if (!collector.isEmpty()) {
            ServerAdvancementManager.LOGGER.warn("Found validation problems in advancement {}: \n{}", location, collector.getReport());
        }
    }
    
    public AdvancementHolder get(final Identifier location) {
        return this.advancements.get(location);
    }
    
    public AdvancementTree tree() {
        return this.tree;
    }
    
    public Collection<AdvancementHolder> getAllAdvancements() {
        return this.advancements.values();
    }
    
    static {
        LOGGER = LogUtils.getLogger();
    }
}
