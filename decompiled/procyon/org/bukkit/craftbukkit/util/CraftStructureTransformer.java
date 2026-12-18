// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.craftbukkit.util;

import net.minecraft.core.BlockPos;
import java.util.Objects;
import org.bukkit.block.BlockState;
import net.minecraft.world.level.LevelAccessor;
import org.bukkit.craftbukkit.block.CraftBlockState;
import org.bukkit.craftbukkit.entity.CraftEntity;
import org.bukkit.generator.LimitedRegion;
import net.minecraft.world.entity.Entity;
import java.util.Collection;
import org.bukkit.event.Event;
import org.bukkit.World;
import org.bukkit.craftbukkit.generator.structure.CraftStructure;
import org.bukkit.Bukkit;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.minecraft.world.level.StructureManager;
import net.minecraft.world.level.WorldGenLevel;
import org.bukkit.event.world.AsyncStructureGenerateEvent;
import org.bukkit.util.EntityTransformer;
import org.bukkit.util.BlockTransformer;
import org.bukkit.craftbukkit.generator.CraftLimitedRegion;

public class CraftStructureTransformer
{
    private CraftLimitedRegion limitedRegion;
    private BlockTransformer[] blockTransformers;
    private EntityTransformer[] entityTransformers;
    
    public CraftStructureTransformer(final AsyncStructureGenerateEvent.Cause cause, final WorldGenLevel generatoraccessseed, final StructureManager structuremanager, final Structure structure, final BoundingBox structureboundingbox, final ChunkPos chunkcoordintpair, final ChunkPos chunkPos) {
        final AsyncStructureGenerateEvent event = new AsyncStructureGenerateEvent(structuremanager.level.getMinecraftWorld().getWorld(), !Bukkit.isPrimaryThread(), cause, CraftStructure.minecraftToBukkit(structure), new org.bukkit.util.BoundingBox(structureboundingbox.minX(), structureboundingbox.minY(), structureboundingbox.minZ(), structureboundingbox.maxX(), structureboundingbox.maxY(), structureboundingbox.maxZ()), chunkPos.x, chunkPos.z, chunkcoordintpair.x, chunkcoordintpair.z);
        Bukkit.getPluginManager().callEvent(event);
        this.blockTransformers = event.getBlockTransformers().values().toArray(BlockTransformer[]::new);
        this.entityTransformers = event.getEntityTransformers().values().toArray(EntityTransformer[]::new);
        this.limitedRegion = new CraftLimitedRegion(generatoraccessseed, chunkcoordintpair);
    }
    
    public CraftStructureTransformer(final WorldGenLevel generatoraccessseed, final ChunkPos chunkcoordintpair, final Collection<BlockTransformer> blockTransformers, final Collection<EntityTransformer> entityTransformers) {
        this.blockTransformers = blockTransformers.toArray(BlockTransformer[]::new);
        this.entityTransformers = entityTransformers.toArray(EntityTransformer[]::new);
        this.limitedRegion = new CraftLimitedRegion(generatoraccessseed, chunkcoordintpair);
    }
    
    public boolean transformEntity(final Entity entity) {
        final EntityTransformer[] transformers = this.entityTransformers;
        if (transformers == null || transformers.length == 0) {
            return true;
        }
        final CraftLimitedRegion region = this.limitedRegion;
        if (region == null) {
            return true;
        }
        entity.generation = true;
        final CraftEntity craftEntity = entity.getBukkitEntity();
        final int x = entity.getBlockX();
        final int y = entity.getBlockY();
        final int z = entity.getBlockZ();
        boolean allowedToSpawn = true;
        for (final EntityTransformer transformer : transformers) {
            allowedToSpawn = transformer.transform(region, x, y, z, craftEntity, allowedToSpawn);
        }
        return allowedToSpawn;
    }
    
    public boolean canTransformBlocks() {
        return this.blockTransformers != null && this.blockTransformers.length != 0 && this.limitedRegion != null;
    }
    
    public CraftBlockState transformCraftState(final CraftBlockState originalState) {
        final CraftLimitedRegion region = this.limitedRegion;
        if (region == null) {
            return originalState;
        }
        originalState.setWorldHandle(region.getHandle());
        final BlockPos position = originalState.getPosition();
        BlockState blockState = originalState.copy();
        final CraftTransformationState transformationState = new CraftTransformationState(originalState, region.getBlockState(position.getX(), position.getY(), position.getZ()));
        for (final BlockTransformer transformer : this.blockTransformers) {
            blockState = Objects.requireNonNull(transformer.transform(region, position.getX(), position.getY(), position.getZ(), blockState, transformationState), "BlockState can't be null");
            transformationState.destroyCopies();
        }
        return (CraftBlockState)blockState;
    }
    
    public void discard() {
        this.limitedRegion.saveEntities();
        this.limitedRegion.breakLink();
        this.limitedRegion = null;
        this.blockTransformers = null;
        this.entityTransformers = null;
    }
    
    private static class CraftTransformationState implements BlockTransformer.TransformationState
    {
        private final BlockState original;
        private final BlockState world;
        private BlockState originalCopy;
        private BlockState worldCopy;
        
        private CraftTransformationState(final BlockState original, final BlockState world) {
            this.original = original;
            this.world = world;
        }
        
        @Override
        public BlockState getOriginal() {
            if (this.originalCopy != null) {
                return this.originalCopy;
            }
            return this.originalCopy = this.original.copy();
        }
        
        @Override
        public BlockState getWorld() {
            if (this.worldCopy != null) {
                return this.worldCopy;
            }
            return this.worldCopy = this.world.copy();
        }
        
        private void destroyCopies() {
            this.originalCopy = null;
            this.worldCopy = null;
        }
    }
}
