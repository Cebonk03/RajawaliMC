// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.craftbukkit.structure;

import com.mojang.logging.LogUtils;
import io.papermc.paper.persistence.PersistentDataContainerView;
import org.bukkit.persistence.PersistentDataContainer;
import java.util.stream.Collector;
import java.util.stream.Collectors;
import org.bukkit.structure.Palette;
import java.util.Iterator;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EntitySpawnReason;
import org.bukkit.Bukkit;
import net.minecraft.world.level.storage.TagValueInput;
import net.minecraft.util.ProblemReporter;
import java.util.ArrayList;
import org.bukkit.entity.Entity;
import net.minecraft.core.Vec3i;
import net.minecraft.world.level.Level;
import java.util.List;
import net.minecraft.world.level.block.Blocks;
import org.bukkit.craftbukkit.util.CraftLocation;
import org.bukkit.craftbukkit.CraftWorld;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.core.BlockPos;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.ServerLevelAccessor;
import org.bukkit.craftbukkit.util.CraftStructureTransformer;
import net.minecraft.world.level.ChunkPos;
import org.bukkit.craftbukkit.util.TransformerGeneratorAccess;
import org.bukkit.craftbukkit.CraftRegionAccessor;
import org.bukkit.craftbukkit.util.CraftBlockVector;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureProcessor;
import net.minecraft.world.level.levelgen.structure.templatesystem.BlockRotProcessor;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructurePlaceSettings;
import org.bukkit.craftbukkit.util.RandomSourceWrapper;
import org.bukkit.World;
import org.bukkit.RegionAccessor;
import org.bukkit.util.BlockVector;
import com.google.common.base.Preconditions;
import org.bukkit.util.EntityTransformer;
import org.bukkit.util.BlockTransformer;
import java.util.Collection;
import java.util.Collections;
import java.util.Random;
import org.bukkit.block.structure.Mirror;
import org.bukkit.block.structure.StructureRotation;
import org.bukkit.Location;
import net.minecraft.core.RegistryAccess;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplate;
import org.slf4j.Logger;
import org.bukkit.structure.Structure;

public class CraftStructure implements Structure
{
    private static final Logger LOGGER;
    private final StructureTemplate structure;
    private final RegistryAccess registry;
    
    public CraftStructure(final StructureTemplate structure, final RegistryAccess registry) {
        this.structure = structure;
        this.registry = registry;
    }
    
    @Override
    public void place(final Location location, final boolean includeEntities, final StructureRotation structureRotation, final Mirror mirror, final int palette, final float integrity, final Random random) {
        this.place(location, includeEntities, structureRotation, mirror, palette, integrity, random, (Collection<BlockTransformer>)Collections.emptyList(), (Collection<EntityTransformer>)Collections.emptyList());
    }
    
    @Override
    public void place(final Location location, final boolean includeEntities, final StructureRotation structureRotation, final Mirror mirror, final int palette, final float integrity, final Random random, final Collection<BlockTransformer> blockTransformers, final Collection<EntityTransformer> entityTransformers) {
        Preconditions.checkArgument(location != null, (Object)"Location cannot be null");
        location.checkFinite();
        final World world = location.getWorld();
        Preconditions.checkArgument(world != null, (Object)"The World of Location cannot be null");
        final BlockVector blockVector = new BlockVector(location.getBlockX(), location.getBlockY(), location.getBlockZ());
        this.place(world, blockVector, includeEntities, structureRotation, mirror, palette, integrity, random, blockTransformers, entityTransformers);
    }
    
    @Override
    public void place(final RegionAccessor regionAccessor, final BlockVector location, final boolean includeEntities, final StructureRotation structureRotation, final Mirror mirror, final int palette, final float integrity, final Random random) {
        this.place(regionAccessor, location, includeEntities, structureRotation, mirror, palette, integrity, random, (Collection<BlockTransformer>)Collections.emptyList(), (Collection<EntityTransformer>)Collections.emptyList());
    }
    
    @Override
    public void place(final RegionAccessor regionAccessor, final BlockVector location, final boolean includeEntities, final StructureRotation structureRotation, final Mirror mirror, final int palette, final float integrity, final Random random, final Collection<BlockTransformer> blockTransformers, final Collection<EntityTransformer> entityTransformers) {
        Preconditions.checkArgument(location != null, (Object)"Location cannot be null");
        Preconditions.checkArgument(regionAccessor != null, (Object)"RegionAccessor cannot be null");
        Preconditions.checkArgument(blockTransformers != null, (Object)"BlockTransformers cannot be null");
        Preconditions.checkArgument(entityTransformers != null, (Object)"EntityTransformers cannot be null");
        location.checkFinite();
        Preconditions.checkArgument(integrity >= 0.0f && integrity <= 1.0f, "Integrity value (%S) must be between 0 and 1 inclusive", (Object)integrity);
        final RandomSource randomSource = new RandomSourceWrapper(random);
        final StructurePlaceSettings definedstructureinfo = new StructurePlaceSettings().setMirror(net.minecraft.world.level.block.Mirror.valueOf(mirror.name())).setRotation(Rotation.valueOf(structureRotation.name())).setIgnoreEntities(!includeEntities).addProcessor(new BlockRotProcessor(integrity)).setRandom(randomSource);
        definedstructureinfo.palette = palette;
        final BlockPos pos = CraftBlockVector.toBlockPosition(location);
        final WorldGenLevel handle = ((CraftRegionAccessor)regionAccessor).getHandle();
        final TransformerGeneratorAccess access = new TransformerGeneratorAccess();
        access.setDelegate(handle);
        access.setStructureTransformer(new CraftStructureTransformer(handle, new ChunkPos(pos), blockTransformers, entityTransformers));
        this.structure.placeInWorld(access, pos, pos, definedstructureinfo, randomSource, 2);
        access.getStructureTransformer().discard();
    }
    
    @Override
    public void fill(final Location corner1, final Location corner2, final boolean includeEntities) {
        Preconditions.checkArgument(corner1 != null, (Object)"Location corner1 cannot be null");
        Preconditions.checkArgument(corner2 != null, (Object)"Location corner2 cannot be null");
        final World world = corner1.getWorld();
        Preconditions.checkArgument(world != null, (Object)"World of corner1 Location cannot be null");
        final Location origin = new Location(world, Math.min(corner1.getBlockX(), corner2.getBlockX()), Math.min(corner1.getBlockY(), corner2.getBlockY()), Math.min(corner1.getBlockZ(), corner2.getBlockZ()));
        final BlockVector size = new BlockVector(Math.abs(corner1.getBlockX() - corner2.getBlockX()), Math.abs(corner1.getBlockY() - corner2.getBlockY()), Math.abs(corner1.getBlockZ() - corner2.getBlockZ()));
        this.fill(origin, size, includeEntities);
    }
    
    @Override
    public void fill(final Location origin, final BlockVector size, final boolean includeEntities) {
        Preconditions.checkArgument(origin != null, (Object)"Location origin cannot be null");
        final World world = origin.getWorld();
        Preconditions.checkArgument(world != null, (Object)"World of Location origin cannot be null");
        Preconditions.checkArgument(size != null, (Object)"BlockVector size cannot be null");
        Preconditions.checkArgument(size.getBlockX() >= 1 && size.getBlockY() >= 1 && size.getBlockZ() >= 1, "Size must be at least 1x1x1 but was %sx%sx%s", (Object)size.getBlockX(), size.getBlockY(), size.getBlockZ());
        this.structure.fillFromWorld(((CraftWorld)world).getHandle(), CraftLocation.toBlockPosition(origin), CraftBlockVector.toBlockPosition(size), includeEntities, List.of(Blocks.STRUCTURE_VOID));
    }
    
    @Override
    public BlockVector getSize() {
        return CraftBlockVector.toBukkit(this.structure.getSize());
    }
    
    @Override
    public List<Entity> getEntities() {
        final List<Entity> entities = new ArrayList<Entity>();
        for (final StructureTemplate.StructureEntityInfo entity : this.structure.entityInfoList) {
            try (final ProblemReporter.ScopedCollector problemReporter = new ProblemReporter.ScopedCollector(() -> "entity@" + String.valueOf(entity.pos), CraftStructure.LOGGER)) {
                EntityType.create(TagValueInput.createGlobal(problemReporter, entity.nbt), Bukkit.getServer().getWorlds().get(0).getHandle(), EntitySpawnReason.STRUCTURE).ifPresent(dummyEntity -> {
                    dummyEntity.setPos(entity.pos.x, entity.pos.y, entity.pos.z);
                    entities.add(dummyEntity.getBukkitEntity());
                    return;
                });
            }
        }
        return Collections.unmodifiableList((List<? extends Entity>)entities);
    }
    
    @Override
    public int getEntityCount() {
        return this.structure.entityInfoList.size();
    }
    
    @Override
    public List<Palette> getPalettes() {
        return this.structure.palettes.stream().map(palette -> new CraftPalette(palette, this.registry)).collect((Collector<? super Object, ?, List<Palette>>)Collectors.toList());
    }
    
    @Override
    public int getPaletteCount() {
        return this.structure.palettes.size();
    }
    
    @Override
    public PersistentDataContainer getPersistentDataContainer() {
        return this.getHandle().persistentDataContainer;
    }
    
    public StructureTemplate getHandle() {
        return this.structure;
    }
    
    static {
        LOGGER = LogUtils.getLogger();
    }
}
