// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.chunk.status;

import com.google.common.collect.ImmutableList;
import java.util.Arrays;
import java.util.Objects;
import net.minecraft.world.level.chunk.ProtoChunk;
import net.minecraft.util.profiling.jfr.callback.ProfiledDuration;
import com.universeprojects.util.secureseed.Globals;
import java.util.concurrent.CompletableFuture;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.server.level.GenerationChunkHolder;
import net.minecraft.util.StaticCache2D;
import ca.spottedleaf.moonrise.patches.chunk_system.status.ChunkSystemChunkStep;

public final class ChunkStep implements ChunkSystemChunkStep
{
    private final ChunkStatus targetStatus;
    private final ChunkDependencies directDependencies;
    private final ChunkDependencies accumulatedDependencies;
    private final int blockStateWriteRadius;
    private final ChunkStatusTask task;
    private final ChunkStatus[] byRadius;
    
    public ChunkStep(final ChunkStatus targetStatus, final ChunkDependencies directDependencies, final ChunkDependencies accumulatedDependencies, final int blockStateWriteRadius, final ChunkStatusTask task) {
        this.targetStatus = targetStatus;
        this.directDependencies = directDependencies;
        this.accumulatedDependencies = accumulatedDependencies;
        this.blockStateWriteRadius = blockStateWriteRadius;
        this.task = task;
        (this.byRadius = new ChunkStatus[this.getAccumulatedRadiusOf(ChunkStatus.EMPTY) + 1])[0] = targetStatus.getParent();
        for (ChunkStatus status = targetStatus.getParent(); status != ChunkStatus.EMPTY; status = status.getParent()) {
            for (int radius = this.getAccumulatedRadiusOf(status), j = 0; j <= radius; ++j) {
                if (this.byRadius[j] == null) {
                    this.byRadius[j] = status;
                }
            }
        }
    }
    
    @Override
    public final ChunkStatus moonrise$getRequiredStatusAtRadius(final int radius) {
        return this.byRadius[radius];
    }
    
    public int getAccumulatedRadiusOf(final ChunkStatus status) {
        return (status == this.targetStatus) ? 0 : this.accumulatedDependencies.getRadiusOf(status);
    }
    
    public CompletableFuture<ChunkAccess> apply(final WorldGenContext worldGenContext, final StaticCache2D<GenerationChunkHolder> cache, final ChunkAccess chunk) {
        Globals.init(worldGenContext.level());
        if (chunk.getPersistedStatus().isBefore(this.targetStatus)) {
            return this.task.doWork(worldGenContext, this, cache, chunk).thenApply(chunkAccess -> this.completeChunkGeneration(chunkAccess, null));
        }
        return this.task.doWork(worldGenContext, this, cache, chunk);
    }
    
    private ChunkAccess completeChunkGeneration(final ChunkAccess chunk, final ProfiledDuration duration) {
        if (chunk instanceof final ProtoChunk protoChunk) {
            if (protoChunk.getPersistedStatus().isBefore(this.targetStatus)) {
                protoChunk.setPersistedStatus(this.targetStatus);
            }
        }
        return chunk;
    }
    
    public ChunkStatus targetStatus() {
        return this.targetStatus;
    }
    
    public ChunkDependencies directDependencies() {
        return this.directDependencies;
    }
    
    public ChunkDependencies accumulatedDependencies() {
        return this.accumulatedDependencies;
    }
    
    public int blockStateWriteRadius() {
        return this.blockStateWriteRadius;
    }
    
    public ChunkStatusTask task() {
        return this.task;
    }
    
    @Override
    public boolean equals(final Object obj) {
        if (obj == this) {
            return true;
        }
        if (obj == null || obj.getClass() != this.getClass()) {
            return false;
        }
        final ChunkStep that = (ChunkStep)obj;
        return Objects.equals(this.targetStatus, that.targetStatus) && Objects.equals(this.directDependencies, that.directDependencies) && Objects.equals(this.accumulatedDependencies, that.accumulatedDependencies) && this.blockStateWriteRadius == that.blockStateWriteRadius && Objects.equals(this.task, that.task);
    }
    
    @Override
    public int hashCode() {
        return Objects.hash(this.targetStatus, this.directDependencies, this.accumulatedDependencies, this.blockStateWriteRadius, this.task);
    }
    
    @Override
    public String toString() {
        return "ChunkStep[targetStatus=" + String.valueOf(this.targetStatus) + ", directDependencies=" + String.valueOf(this.directDependencies) + ", accumulatedDependencies=" + String.valueOf(this.accumulatedDependencies) + ", blockStateWriteRadius=" + this.blockStateWriteRadius + ", task=" + String.valueOf(this.task);
    }
    
    public static class Builder
    {
        private final ChunkStatus status;
        private final ChunkStep parent;
        private ChunkStatus[] directDependenciesByRadius;
        private int blockStateWriteRadius;
        private ChunkStatusTask task;
        
        protected Builder(final ChunkStatus status) {
            this.blockStateWriteRadius = -1;
            this.task = ChunkStatusTasks::passThrough;
            if (status.getParent() != status) {
                throw new IllegalArgumentException("Not starting with the first status: " + String.valueOf(status));
            }
            this.status = status;
            this.parent = null;
            this.directDependenciesByRadius = new ChunkStatus[0];
        }
        
        protected Builder(final ChunkStatus status, final ChunkStep parent) {
            this.blockStateWriteRadius = -1;
            this.task = ChunkStatusTasks::passThrough;
            if (parent.targetStatus.getIndex() != status.getIndex() - 1) {
                throw new IllegalArgumentException("Out of order status: " + String.valueOf(status));
            }
            this.status = status;
            this.parent = parent;
            this.directDependenciesByRadius = new ChunkStatus[] { parent.targetStatus };
        }
        
        public Builder addRequirement(final ChunkStatus status, final int radius) {
            if (status.isOrAfter(this.status)) {
                throw new IllegalArgumentException("Status " + String.valueOf(status) + " can not be required by " + String.valueOf(this.status));
            }
            final ChunkStatus[] chunkStatuss = this.directDependenciesByRadius;
            final int i = radius + 1;
            if (i > chunkStatuss.length) {
                Arrays.fill(this.directDependenciesByRadius = new ChunkStatus[i], status);
            }
            for (int i2 = 0; i2 < Math.min(i, chunkStatuss.length); ++i2) {
                this.directDependenciesByRadius[i2] = ChunkStatus.max(chunkStatuss[i2], status);
            }
            return this;
        }
        
        public Builder blockStateWriteRadius(final int blockStateWriteRadius) {
            this.blockStateWriteRadius = blockStateWriteRadius;
            return this;
        }
        
        public Builder setTask(final ChunkStatusTask task) {
            this.task = task;
            return this;
        }
        
        public ChunkStep build() {
            return new ChunkStep(this.status, new ChunkDependencies(ImmutableList.copyOf(this.directDependenciesByRadius)), new ChunkDependencies(ImmutableList.copyOf(this.buildAccumulatedDependencies())), this.blockStateWriteRadius, this.task);
        }
        
        private ChunkStatus[] buildAccumulatedDependencies() {
            if (this.parent == null) {
                return this.directDependenciesByRadius;
            }
            final int radiusOfParent = this.getRadiusOfParent(this.parent.targetStatus);
            final ChunkDependencies chunkDependencies = this.parent.accumulatedDependencies;
            final ChunkStatus[] chunkStatuss = new ChunkStatus[Math.max(radiusOfParent + chunkDependencies.size(), this.directDependenciesByRadius.length)];
            for (int i = 0; i < chunkStatuss.length; ++i) {
                final int i2 = i - radiusOfParent;
                if (i2 < 0 || i2 >= chunkDependencies.size()) {
                    chunkStatuss[i] = this.directDependenciesByRadius[i];
                }
                else if (i >= this.directDependenciesByRadius.length) {
                    chunkStatuss[i] = chunkDependencies.get(i2);
                }
                else {
                    chunkStatuss[i] = ChunkStatus.max(this.directDependenciesByRadius[i], chunkDependencies.get(i2));
                }
            }
            return chunkStatuss;
        }
        
        private int getRadiusOfParent(final ChunkStatus status) {
            for (int i = this.directDependenciesByRadius.length - 1; i >= 0; --i) {
                if (this.directDependenciesByRadius[i].isOrAfter(status)) {
                    return i;
                }
            }
            return 0;
        }
    }
}
