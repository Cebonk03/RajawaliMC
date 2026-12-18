/*
 * Decompiled with CFR 0.152.
 */
package com.universeprojects.util.thread.pathfinder.util;

import ca.spottedleaf.moonrise.common.util.TickThread;
import com.universeprojects.util.thread.pathfinder.util.AsyncPathProcessor;
import java.util.List;
import java.util.Set;
import java.util.concurrent.ConcurrentLinkedQueue;
import java.util.function.Supplier;
import net.minecraft.core.BlockPos;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.pathfinder.Node;
import net.minecraft.world.level.pathfinder.Path;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public class AsyncPath
extends Path {
    private volatile boolean ready = false;
    private final ConcurrentLinkedQueue<Runnable> postProcessing = new ConcurrentLinkedQueue();
    private final Set<BlockPos> positions;
    private final Supplier<Path> pathSupplier;
    private final List<Node> nodes;
    private BlockPos target;
    private float distToTarget = 0.0f;
    private boolean canReach = true;
    private static transient /* synthetic */ String rDUDlzjEWf = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    public AsyncPath(@NotNull List<Node> emptyNodeList, @NotNull Set<BlockPos> positions, @NotNull Supplier<Path> pathSupplier) {
        super(emptyNodeList, null, false);
        this.nodes = emptyNodeList;
        this.positions = positions;
        this.pathSupplier = pathSupplier;
        AsyncPathProcessor.queue(this);
    }

    @Override
    public boolean isProcessed() {
        return this.ready;
    }

    public final void schedulePostProcessing(@NotNull Runnable runnable) {
        if (this.ready) {
            runnable.run();
        } else {
            this.postProcessing.offer(runnable);
            if (this.ready) {
                this.runAllPostProcessing(true);
            }
        }
    }

    public final boolean hasSameProcessingPositions(Set<BlockPos> positions) {
        if (this.positions.size() != positions.size()) {
            return false;
        }
        if (positions.size() == 1) {
            return this.positions.iterator().next().equals(positions.iterator().next());
        }
        return this.positions.containsAll(positions);
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    public final void process() {
        if (this.ready) {
            return;
        }
        AsyncPath asyncPath = this;
        synchronized (asyncPath) {
            if (this.ready) {
                return;
            }
            Path bestPath = this.pathSupplier.get();
            this.nodes.addAll(bestPath.nodes);
            this.target = bestPath.getTarget();
            this.distToTarget = bestPath.getDistToTarget();
            this.canReach = bestPath.canReach();
            this.ready = true;
        }
        this.runAllPostProcessing(TickThread.isTickThread());
    }

    private void runAllPostProcessing(boolean isTickThread) {
        Runnable runnable;
        while ((runnable = this.postProcessing.poll()) != null) {
            if (isTickThread) {
                runnable.run();
                continue;
            }
            MinecraftServer.getServer().scheduleOnMain(runnable);
        }
    }

    @Override
    @NotNull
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

    @Override
    @Nullable
    public Node getEndNode() {
        this.process();
        return super.getEndNode();
    }

    @Override
    @NotNull
    public Node getNode(int index) {
        this.process();
        return super.getNode(index);
    }

    @Override
    public void truncateNodes(int length) {
        this.process();
        super.truncateNodes(length);
    }

    @Override
    public void replaceNode(int index, @NotNull Node node) {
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
    public void setNextNodeIndex(int nodeIndex) {
        this.process();
        super.setNextNodeIndex(nodeIndex);
    }

    @Override
    @NotNull
    public Vec3 getEntityPosAtNode(@NotNull Entity entity, int index) {
        this.process();
        return super.getEntityPosAtNode(entity, index);
    }

    @Override
    @NotNull
    public BlockPos getNodePos(int index) {
        this.process();
        return super.getNodePos(index);
    }

    @Override
    @NotNull
    public Vec3 getNextEntityPos(@NotNull Entity entity) {
        this.process();
        return super.getNextEntityPos(entity);
    }

    @Override
    @NotNull
    public BlockPos getNextNodePos() {
        this.process();
        return super.getNextNodePos();
    }

    @Override
    @NotNull
    public Node getNextNode() {
        this.process();
        return super.getNextNode();
    }

    @Override
    @Nullable
    public Node getPreviousNode() {
        this.process();
        return super.getPreviousNode();
    }
}

