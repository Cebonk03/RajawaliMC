// 
// Decompiled by Procyon v0.6.0
// 

package com.universeprojects.util.thread.pathfinder.util;

import net.minecraft.world.phys.Vec3;
import net.minecraft.world.entity.Entity;
import org.jetbrains.annotations.Nullable;
import net.minecraft.server.MinecraftServer;
import ca.spottedleaf.moonrise.common.util.TickThread;
import java.util.Collection;
import org.jetbrains.annotations.NotNull;
import net.minecraft.world.level.pathfinder.Node;
import java.util.List;
import java.util.function.Supplier;
import net.minecraft.core.BlockPos;
import java.util.Set;
import java.util.concurrent.ConcurrentLinkedQueue;
import net.minecraft.world.level.pathfinder.Path;

public class AsyncPath extends Path
{
    private volatile boolean ready;
    private final ConcurrentLinkedQueue<Runnable> postProcessing;
    private final Set<BlockPos> positions;
    private final Supplier<Path> pathSupplier;
    private final List<Node> nodes;
    private BlockPos target;
    private float distToTarget;
    private boolean canReach;
    
    public AsyncPath(@NotNull final List<Node> emptyNodeList, @NotNull final Set<BlockPos> positions, @NotNull final Supplier<Path> pathSupplier) {
        super(emptyNodeList, null, false);
        this.ready = false;
        this.postProcessing = new ConcurrentLinkedQueue<Runnable>();
        this.distToTarget = 0.0f;
        this.canReach = true;
        this.nodes = emptyNodeList;
        this.positions = positions;
        this.pathSupplier = pathSupplier;
        AsyncPathProcessor.queue(this);
    }
    
    @Override
    public boolean isProcessed() {
        return this.ready;
    }
    
    public final void schedulePostProcessing(@NotNull final Runnable runnable) {
        if (this.ready) {
            runnable.run();
        }
        else {
            this.postProcessing.offer(runnable);
            if (this.ready) {
                this.runAllPostProcessing(true);
            }
        }
    }
    
    public final boolean hasSameProcessingPositions(final Set<BlockPos> positions) {
        if (this.positions.size() != positions.size()) {
            return false;
        }
        if (positions.size() == 1) {
            return this.positions.iterator().next().equals(positions.iterator().next());
        }
        return this.positions.containsAll(positions);
    }
    
    public final void process() {
        if (this.ready) {
            return;
        }
        synchronized (this) {
            if (this.ready) {
                return;
            }
            final Path bestPath = this.pathSupplier.get();
            this.nodes.addAll(bestPath.nodes);
            this.target = bestPath.getTarget();
            this.distToTarget = bestPath.getDistToTarget();
            this.canReach = bestPath.canReach();
            this.ready = true;
        }
        this.runAllPostProcessing(TickThread.isTickThread());
    }
    
    private void runAllPostProcessing(final boolean isTickThread) {
        Runnable runnable;
        while ((runnable = this.postProcessing.poll()) != null) {
            if (isTickThread) {
                runnable.run();
            }
            else {
                MinecraftServer.getServer().scheduleOnMain(runnable);
            }
        }
    }
    
    @NotNull
    @Override
    public BlockPos getTarget() {
        this.process();
        return this.target;
    }
    
    @Override
    public float getDistToTarget() {
        this.process();
        return this.distToTarget;
    }
    
    @Override
    public boolean canReach() {
        this.process();
        return this.canReach;
    }
    
    @Override
    public boolean isDone() {
        return this.ready && super.isDone();
    }
    
    @Override
    public void advance() {
        this.process();
        super.advance();
    }
    
    @Override
    public boolean notStarted() {
        this.process();
        return super.notStarted();
    }
    
    @Nullable
    @Override
    public Node getEndNode() {
        this.process();
        return super.getEndNode();
    }
    
    @NotNull
    @Override
    public Node getNode(final int index) {
        this.process();
        return super.getNode(index);
    }
    
    @Override
    public void truncateNodes(final int length) {
        this.process();
        super.truncateNodes(length);
    }
    
    @Override
    public void replaceNode(final int index, @NotNull final Node node) {
        this.process();
        super.replaceNode(index, node);
    }
    
    @Override
    public int getNodeCount() {
        this.process();
        return super.getNodeCount();
    }
    
    @Override
    public int getNextNodeIndex() {
        this.process();
        return super.getNextNodeIndex();
    }
    
    @Override
    public void setNextNodeIndex(final int nodeIndex) {
        this.process();
        super.setNextNodeIndex(nodeIndex);
    }
    
    @NotNull
    @Override
    public Vec3 getEntityPosAtNode(@NotNull final Entity entity, final int index) {
        this.process();
        return super.getEntityPosAtNode(entity, index);
    }
    
    @NotNull
    @Override
    public BlockPos getNodePos(final int index) {
        this.process();
        return super.getNodePos(index);
    }
    
    @NotNull
    @Override
    public Vec3 getNextEntityPos(@NotNull final Entity entity) {
        this.process();
        return super.getNextEntityPos(entity);
    }
    
    @NotNull
    @Override
    public BlockPos getNextNodePos() {
        this.process();
        return super.getNextNodePos();
    }
    
    @NotNull
    @Override
    public Node getNextNode() {
        this.process();
        return super.getNextNode();
    }
    
    @Nullable
    @Override
    public Node getPreviousNode() {
        this.process();
        return super.getPreviousNode();
    }
}
