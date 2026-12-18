// 
// Decompiled by Procyon v0.6.0
// 

package org.eclipse.aether.internal.impl.collect.bf;

import org.slf4j.LoggerFactory;
import org.eclipse.aether.util.artifact.ArtifactIdUtils;
import java.util.LinkedHashMap;
import java.util.Map;
import org.slf4j.Logger;
import java.util.List;
import org.eclipse.aether.graph.DependencyNode;
import java.io.Closeable;

abstract class DependencyResolutionSkipper implements Closeable
{
    abstract boolean skipResolution(final DependencyNode p0, final List<DependencyNode> p1);
    
    abstract void cache(final DependencyNode p0, final List<DependencyNode> p1);
    
    @Override
    public abstract void close();
    
    public static DefaultDependencyResolutionSkipper defaultSkipper() {
        return new DefaultDependencyResolutionSkipper();
    }
    
    public static DependencyResolutionSkipper neverSkipper() {
        return DependencyResolutionSkipper.NeverDependencyResolutionSkipper.access$000();
    }
    
    static final class DefaultDependencyResolutionSkipper extends DependencyResolutionSkipper
    {
        private static final Logger LOGGER;
        private final Map<DependencyNode, DependencyResolutionSkipper.DependencyResolutionResult> results;
        private final DefaultDependencyResolutionSkipper.CacheManager cacheManager;
        private final DefaultDependencyResolutionSkipper.CoordinateManager coordinateManager;
        
        DefaultDependencyResolutionSkipper() {
            this.results = new LinkedHashMap<DependencyNode, DependencyResolutionSkipper.DependencyResolutionResult>(256);
            this.cacheManager = new DefaultDependencyResolutionSkipper.CacheManager((DependencyResolutionSkipper.DependencyResolutionSkipper$1)null);
            this.coordinateManager = new DefaultDependencyResolutionSkipper.CoordinateManager((DependencyResolutionSkipper.DependencyResolutionSkipper$1)null);
        }
        
        public boolean skipResolution(final DependencyNode node, final List<DependencyNode> parents) {
            final DependencyResolutionSkipper.DependencyResolutionResult result = new DependencyResolutionSkipper.DependencyResolutionResult(node);
            this.results.put(node, result);
            final int depth = parents.size() + 1;
            this.coordinateManager.createCoordinate(node, depth);
            if (this.cacheManager.isVersionConflict(node)) {
                result.skippedAsVersionConflict = true;
                if (DefaultDependencyResolutionSkipper.LOGGER.isTraceEnabled()) {
                    DefaultDependencyResolutionSkipper.LOGGER.trace("Skipped resolving node: {} as version conflict", ArtifactIdUtils.toId(node.getArtifact()));
                }
            }
            else if (this.cacheManager.isDuplicate(node)) {
                if (this.coordinateManager.isLeftmost(node, (List)parents)) {
                    result.forceResolution = true;
                    if (DefaultDependencyResolutionSkipper.LOGGER.isTraceEnabled()) {
                        DefaultDependencyResolutionSkipper.LOGGER.trace("Force resolving node: {} for scope selection", ArtifactIdUtils.toId(node.getArtifact()));
                    }
                }
                else {
                    result.skippedAsDuplicate = true;
                    if (DefaultDependencyResolutionSkipper.LOGGER.isTraceEnabled()) {
                        DefaultDependencyResolutionSkipper.LOGGER.trace("Skipped resolving node: {} as duplicate", ArtifactIdUtils.toId(node.getArtifact()));
                    }
                }
            }
            else {
                result.resolve = true;
                if (DefaultDependencyResolutionSkipper.LOGGER.isTraceEnabled()) {
                    DefaultDependencyResolutionSkipper.LOGGER.trace("Resolving node: {}", ArtifactIdUtils.toId(node.getArtifact()));
                }
            }
            if (result.toResolve()) {
                this.coordinateManager.updateLeftmost(node);
                return false;
            }
            return true;
        }
        
        public void cache(final DependencyNode node, final List<DependencyNode> parents) {
            final boolean parentForceResolution = parents.stream().anyMatch(n -> this.results.containsKey(n) && this.results.get(n).forceResolution);
            if (parentForceResolution) {
                if (DefaultDependencyResolutionSkipper.LOGGER.isTraceEnabled()) {
                    DefaultDependencyResolutionSkipper.LOGGER.trace("Won't cache as node: {} inherits from a force-resolved node and will be omitted for duplicate", ArtifactIdUtils.toId(node.getArtifact()));
                }
            }
            else {
                this.cacheManager.cacheWinner(node);
            }
        }
        
        @Override
        public void close() {
            if (DefaultDependencyResolutionSkipper.LOGGER.isTraceEnabled()) {
                DefaultDependencyResolutionSkipper.LOGGER.trace("Skipped {} nodes as duplicate", (Object)this.results.entrySet().stream().filter(n -> n.getValue().skippedAsDuplicate).count());
                DefaultDependencyResolutionSkipper.LOGGER.trace("Skipped {} nodes as having version conflict", (Object)this.results.entrySet().stream().filter(n -> n.getValue().skippedAsVersionConflict).count());
                DefaultDependencyResolutionSkipper.LOGGER.trace("Resolved {} nodes", (Object)this.results.entrySet().stream().filter(n -> n.getValue().resolve).count());
                DefaultDependencyResolutionSkipper.LOGGER.trace("Forced resolving {} nodes for scope selection", (Object)this.results.entrySet().stream().filter(n -> n.getValue().forceResolution).count());
            }
        }
        
        public Map<DependencyNode, DependencyResolutionSkipper.DependencyResolutionResult> getResults() {
            return this.results;
        }
        
        static {
            LOGGER = LoggerFactory.getLogger(DependencyResolutionSkipper.class);
        }
    }
}
