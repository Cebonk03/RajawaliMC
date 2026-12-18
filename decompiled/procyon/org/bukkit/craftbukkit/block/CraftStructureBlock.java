// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.craftbukkit.block;

import net.minecraft.world.level.block.state.StateHolder;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.level.block.StructureBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.properties.StructureMode;
import org.bukkit.block.structure.UsageMode;
import net.minecraft.world.level.block.Rotation;
import org.bukkit.block.structure.StructureRotation;
import org.bukkit.block.structure.Mirror;
import net.minecraft.core.Vec3i;
import org.bukkit.craftbukkit.util.CraftBlockVector;
import org.bukkit.util.BlockVector;
import org.bukkit.craftbukkit.entity.CraftLivingEntity;
import org.bukkit.entity.LivingEntity;
import com.google.common.base.Preconditions;
import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.block.Structure;
import net.minecraft.world.level.block.entity.StructureBlockEntity;

public class CraftStructureBlock extends CraftBlockEntityState<StructureBlockEntity> implements Structure
{
    private static final int MAX_SIZE = 48;
    
    public CraftStructureBlock(final World world, final StructureBlockEntity blockEntity) {
        super(world, blockEntity);
    }
    
    protected CraftStructureBlock(final CraftStructureBlock state, final Location location) {
        super(state, location);
    }
    
    @Override
    public String getStructureName() {
        return this.getSnapshot().getStructureName();
    }
    
    @Override
    public void setStructureName(final String name) {
        Preconditions.checkArgument(name != null, (Object)"Structure name cannot be null");
        this.getSnapshot().setStructureName(name);
    }
    
    @Override
    public String getAuthor() {
        return this.getSnapshot().author;
    }
    
    @Override
    public void setAuthor(final String author) {
        Preconditions.checkArgument(author != null, (Object)"Author name cannot be null");
        Preconditions.checkArgument(!author.isEmpty(), (Object)"Author name cannot be empty");
        this.getSnapshot().author = author;
    }
    
    @Override
    public void setAuthor(final LivingEntity entity) {
        Preconditions.checkArgument(entity != null, (Object)"Structure Block author entity cannot be null");
        this.getSnapshot().createdBy(((CraftLivingEntity)entity).getHandle());
    }
    
    @Override
    public BlockVector getRelativePosition() {
        return CraftBlockVector.toBukkit(this.getSnapshot().structurePos);
    }
    
    @Override
    public void setRelativePosition(final BlockVector vector) {
        Preconditions.checkArgument(isBetween(vector.getBlockX(), -48, 48), "Structure Size (X) must be between -%s and %s but got %s", (Object)48, 48, vector.getBlockX());
        Preconditions.checkArgument(isBetween(vector.getBlockY(), -48, 48), "Structure Size (Y) must be between -%s and %s but got %s", (Object)48, 48, vector.getBlockY());
        Preconditions.checkArgument(isBetween(vector.getBlockZ(), -48, 48), "Structure Size (Z) must be between -%s and %s but got %s", (Object)48, 48, vector.getBlockZ());
        this.getSnapshot().structurePos = CraftBlockVector.toBlockPosition(vector);
    }
    
    @Override
    public BlockVector getStructureSize() {
        return CraftBlockVector.toBukkit(this.getSnapshot().structureSize);
    }
    
    @Override
    public void setStructureSize(final BlockVector vector) {
        Preconditions.checkArgument(isBetween(vector.getBlockX(), 0, 48), "Structure Size (X) must be between %s and %s but got %s", (Object)0, 48, vector.getBlockX());
        Preconditions.checkArgument(isBetween(vector.getBlockY(), 0, 48), "Structure Size (Y) must be between %s and %s but got %s", (Object)0, 48, vector.getBlockY());
        Preconditions.checkArgument(isBetween(vector.getBlockZ(), 0, 48), "Structure Size (Z) must be between %s and %s but got %s", (Object)0, 48, vector.getBlockZ());
        this.getSnapshot().structureSize = CraftBlockVector.toBlockPosition(vector);
    }
    
    @Override
    public void setMirror(final Mirror mirror) {
        Preconditions.checkArgument(mirror != null, (Object)"Mirror cannot be null");
        this.getSnapshot().mirror = net.minecraft.world.level.block.Mirror.valueOf(mirror.name());
    }
    
    @Override
    public Mirror getMirror() {
        return Mirror.valueOf(this.getSnapshot().mirror.name());
    }
    
    @Override
    public void setRotation(final StructureRotation rotation) {
        Preconditions.checkArgument(rotation != null, (Object)"StructureRotation cannot be null");
        this.getSnapshot().rotation = Rotation.valueOf(rotation.name());
    }
    
    @Override
    public StructureRotation getRotation() {
        return StructureRotation.valueOf(this.getSnapshot().rotation.name());
    }
    
    @Override
    public void setUsageMode(final UsageMode mode) {
        Preconditions.checkArgument(mode != null, (Object)"UsageMode cannot be null");
        this.getSnapshot().mode = StructureMode.valueOf(mode.name());
    }
    
    @Override
    public UsageMode getUsageMode() {
        return UsageMode.valueOf(this.getSnapshot().getMode().name());
    }
    
    @Override
    public void setIgnoreEntities(final boolean flag) {
        this.getSnapshot().ignoreEntities = flag;
    }
    
    @Override
    public boolean isIgnoreEntities() {
        return this.getSnapshot().ignoreEntities;
    }
    
    @Override
    public void setShowAir(final boolean showAir) {
        this.getSnapshot().showAir = showAir;
    }
    
    @Override
    public boolean isShowAir() {
        return this.getSnapshot().showAir;
    }
    
    @Override
    public void setBoundingBoxVisible(final boolean showBoundingBox) {
        this.getSnapshot().showBoundingBox = showBoundingBox;
    }
    
    @Override
    public boolean isBoundingBoxVisible() {
        return this.getSnapshot().showBoundingBox;
    }
    
    @Override
    public void setIntegrity(final float integrity) {
        Preconditions.checkArgument(isBetween(integrity, 0.0f, 1.0f), "Integrity must be between 0.0f and 1.0f but got %s", (Object)integrity);
        this.getSnapshot().integrity = integrity;
    }
    
    @Override
    public float getIntegrity() {
        return this.getSnapshot().integrity;
    }
    
    @Override
    public void setSeed(final long seed) {
        this.getSnapshot().seed = seed;
    }
    
    @Override
    public long getSeed() {
        return this.getSnapshot().seed;
    }
    
    @Override
    public void setMetadata(final String metadata) {
        Preconditions.checkArgument(metadata != null, (Object)"Structure metadata cannot be null");
        if (this.getUsageMode() == UsageMode.DATA) {
            this.getSnapshot().metaData = metadata;
        }
    }
    
    @Override
    public String getMetadata() {
        return this.getSnapshot().metaData;
    }
    
    @Override
    protected void applyTo(final StructureBlockEntity blockEntity) {
        super.applyTo(blockEntity);
        final LevelAccessor access = this.getWorldHandle();
        if (access instanceof Level) {
            blockEntity.setMode(blockEntity.getMode());
        }
        else if (access != null) {
            final net.minecraft.world.level.block.state.BlockState state = access.getBlockState(this.getPosition());
            if (state.is(Blocks.STRUCTURE_BLOCK)) {
                access.setBlock(this.getPosition(), ((StateHolder<O, net.minecraft.world.level.block.state.BlockState>)state).setValue(StructureBlock.MODE, blockEntity.getMode()), 2);
            }
        }
    }
    
    @Override
    public CraftStructureBlock copy() {
        return new CraftStructureBlock(this, null);
    }
    
    @Override
    public CraftStructureBlock copy(final Location location) {
        return new CraftStructureBlock(this, location);
    }
    
    private static boolean isBetween(final int num, final int min, final int max) {
        return num >= min && num <= max;
    }
    
    private static boolean isBetween(final float num, final float min, final float max) {
        return num >= min && num <= max;
    }
}
