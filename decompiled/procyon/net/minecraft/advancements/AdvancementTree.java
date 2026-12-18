// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.advancements;

import com.mojang.logging.LogUtils;
import java.util.Optional;
import java.util.function.Function;
import java.util.Objects;
import java.util.List;
import java.util.function.Predicate;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Iterator;
import it.unimi.dsi.fastutil.objects.ObjectLinkedOpenHashSet;
import it.unimi.dsi.fastutil.objects.Object2ObjectOpenHashMap;
import java.util.Set;
import net.minecraft.resources.Identifier;
import java.util.Map;
import org.slf4j.Logger;

public class AdvancementTree
{
    private static final Logger LOGGER;
    private final Map<Identifier, AdvancementNode> nodes;
    private final Set<AdvancementNode> roots;
    private final Set<AdvancementNode> tasks;
    private Listener listener;
    
    public AdvancementTree() {
        this.nodes = new Object2ObjectOpenHashMap<Identifier, AdvancementNode>();
        this.roots = new ObjectLinkedOpenHashSet<AdvancementNode>();
        this.tasks = new ObjectLinkedOpenHashSet<AdvancementNode>();
    }
    
    private void remove(final AdvancementNode node) {
        for (final AdvancementNode advancementNode : node.children()) {
            this.remove(advancementNode);
        }
        AdvancementTree.LOGGER.debug("Forgot about advancement {}", node.holder());
        this.nodes.remove(node.holder().id());
        if (node.parent() == null) {
            this.roots.remove(node);
            if (this.listener != null) {
                this.listener.onRemoveAdvancementRoot(node);
            }
        }
        else {
            this.tasks.remove(node);
            if (this.listener != null) {
                this.listener.onRemoveAdvancementTask(node);
            }
        }
    }
    
    public void remove(final Set<Identifier> advancements) {
        for (final Identifier identifier : advancements) {
            final AdvancementNode advancementNode = this.nodes.get(identifier);
            if (advancementNode == null) {
                AdvancementTree.LOGGER.warn("Told to remove advancement {} but I don't know what that is", identifier);
            }
            else {
                this.remove(advancementNode);
            }
        }
    }
    
    public void addAll(final Collection<AdvancementHolder> advancements) {
        final List<AdvancementHolder> list = new ArrayList<AdvancementHolder>(advancements);
        while (!list.isEmpty()) {
            if (!list.removeIf(this::tryInsert)) {
                AdvancementTree.LOGGER.error("Couldn't load advancements: {}", list);
                break;
            }
        }
    }
    
    private boolean tryInsert(final AdvancementHolder advancement) {
        final Optional<Identifier> parent;
        final Optional<Identifier> optional = parent = advancement.value().parent();
        final Map<Identifier, AdvancementNode> nodes = this.nodes;
        Objects.requireNonNull(nodes);
        final AdvancementNode advancementNode = parent.map((Function<? super Identifier, ?>)nodes::get).orElse(null);
        if (advancementNode == null && optional.isPresent()) {
            return false;
        }
        final AdvancementNode advancementNode2 = new AdvancementNode(advancement, advancementNode);
        if (advancementNode != null) {
            advancementNode.addChild(advancementNode2);
        }
        this.nodes.put(advancement.id(), advancementNode2);
        if (advancementNode == null) {
            this.roots.add(advancementNode2);
            if (this.listener != null) {
                this.listener.onAddAdvancementRoot(advancementNode2);
            }
        }
        else {
            this.tasks.add(advancementNode2);
            if (this.listener != null) {
                this.listener.onAddAdvancementTask(advancementNode2);
            }
        }
        return true;
    }
    
    public void clear() {
        this.nodes.clear();
        this.roots.clear();
        this.tasks.clear();
        if (this.listener != null) {
            this.listener.onAdvancementsCleared();
        }
    }
    
    public Iterable<AdvancementNode> roots() {
        return this.roots;
    }
    
    public Collection<AdvancementNode> nodes() {
        return this.nodes.values();
    }
    
    public AdvancementNode get(final Identifier id) {
        return this.nodes.get(id);
    }
    
    public AdvancementNode get(final AdvancementHolder advancement) {
        return this.nodes.get(advancement.id());
    }
    
    public void setListener(final Listener listener) {
        this.listener = listener;
        if (listener != null) {
            for (final AdvancementNode advancementNode : this.roots) {
                listener.onAddAdvancementRoot(advancementNode);
            }
            for (final AdvancementNode advancementNode : this.tasks) {
                listener.onAddAdvancementTask(advancementNode);
            }
        }
    }
    
    static {
        LOGGER = LogUtils.getLogger();
    }
    
    public interface Listener
    {
        void onAddAdvancementRoot(final AdvancementNode p0);
        
        void onRemoveAdvancementRoot(final AdvancementNode p0);
        
        void onAddAdvancementTask(final AdvancementNode p0);
        
        void onRemoveAdvancementTask(final AdvancementNode p0);
        
        void onAdvancementsCleared();
    }
}
