// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.chunk.status;

import java.util.function.UnaryOperator;
import java.util.Collection;
import java.util.ArrayList;
import java.util.List;
import com.google.common.collect.ImmutableList;

record ChunkPyramid(ImmutableList<ChunkStep> steps) {
    public static final ChunkPyramid GENERATION_PYRAMID;
    public static final ChunkPyramid LOADING_PYRAMID;
    
    public ChunkStep getStepTo(final ChunkStatus status) {
        return this.steps.get(status.getIndex());
    }
    
    static {
        GENERATION_PYRAMID = new Builder().step(ChunkStatus.EMPTY, builder -> builder).step(ChunkStatus.STRUCTURE_STARTS, builder -> builder.setTask(ChunkStatusTasks::generateStructureStarts)).step(ChunkStatus.STRUCTURE_REFERENCES, builder -> builder.addRequirement(ChunkStatus.STRUCTURE_STARTS, 8).setTask(ChunkStatusTasks::generateStructureReferences)).step(ChunkStatus.BIOMES, builder -> builder.addRequirement(ChunkStatus.STRUCTURE_STARTS, 8).setTask(ChunkStatusTasks::generateBiomes)).step(ChunkStatus.NOISE, builder -> builder.addRequirement(ChunkStatus.STRUCTURE_STARTS, 8).addRequirement(ChunkStatus.BIOMES, 1).blockStateWriteRadius(0).setTask(ChunkStatusTasks::generateNoise)).step(ChunkStatus.SURFACE, builder -> builder.addRequirement(ChunkStatus.STRUCTURE_STARTS, 8).addRequirement(ChunkStatus.BIOMES, 1).blockStateWriteRadius(0).setTask(ChunkStatusTasks::generateSurface)).step(ChunkStatus.CARVERS, builder -> builder.addRequirement(ChunkStatus.STRUCTURE_STARTS, 8).blockStateWriteRadius(0).setTask(ChunkStatusTasks::generateCarvers)).step(ChunkStatus.FEATURES, builder -> builder.addRequirement(ChunkStatus.STRUCTURE_STARTS, 8).addRequirement(ChunkStatus.CARVERS, 1).blockStateWriteRadius(1).setTask(ChunkStatusTasks::generateFeatures)).step(ChunkStatus.INITIALIZE_LIGHT, builder -> builder.setTask(ChunkStatusTasks::initializeLight)).step(ChunkStatus.LIGHT, builder -> builder.addRequirement(ChunkStatus.INITIALIZE_LIGHT, 1).setTask(ChunkStatusTasks::light)).step(ChunkStatus.SPAWN, builder -> builder.addRequirement(ChunkStatus.BIOMES, 1).setTask(ChunkStatusTasks::generateSpawn)).step(ChunkStatus.FULL, builder -> builder.setTask(ChunkStatusTasks::full)).build();
        LOADING_PYRAMID = new Builder().step(ChunkStatus.EMPTY, builder -> builder).step(ChunkStatus.STRUCTURE_STARTS, builder -> builder.setTask(ChunkStatusTasks::loadStructureStarts)).step(ChunkStatus.STRUCTURE_REFERENCES, builder -> builder).step(ChunkStatus.BIOMES, builder -> builder).step(ChunkStatus.NOISE, builder -> builder).step(ChunkStatus.SURFACE, builder -> builder).step(ChunkStatus.CARVERS, builder -> builder).step(ChunkStatus.FEATURES, builder -> builder).step(ChunkStatus.INITIALIZE_LIGHT, builder -> builder.setTask(ChunkStatusTasks::initializeLight)).step(ChunkStatus.LIGHT, builder -> builder.setTask(ChunkStatusTasks::light)).step(ChunkStatus.SPAWN, builder -> builder).step(ChunkStatus.FULL, builder -> builder.setTask(ChunkStatusTasks::full)).build();
    }
    
    public static class Builder
    {
        private final List<ChunkStep> steps;
        
        public Builder() {
            this.steps = new ArrayList<ChunkStep>();
        }
        
        public ChunkPyramid build() {
            return new ChunkPyramid(ImmutableList.copyOf((Collection<? extends ChunkStep>)this.steps));
        }
        
        public Builder step(final ChunkStatus status, final UnaryOperator<ChunkStep.Builder> task) {
            ChunkStep.Builder builder;
            if (this.steps.isEmpty()) {
                builder = new ChunkStep.Builder(status);
            }
            else {
                builder = new ChunkStep.Builder(status, this.steps.getLast());
            }
            this.steps.add(task.apply(builder).build());
            return this;
        }
    }
}
