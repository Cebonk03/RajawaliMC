// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.block.entity;

import net.minecraft.world.level.block.state.StateHolder;
import net.minecraft.network.protocol.Packet;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.SharedConstants;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureProcessor;
import net.minecraft.world.level.levelgen.structure.templatesystem.BlockRotProcessor;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructurePlaceSettings;
import net.minecraft.util.Util;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplate;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplateManager;
import net.minecraft.IdentifierException;
import net.minecraft.world.level.block.Block;
import java.util.List;
import net.minecraft.server.level.ServerLevel;
import java.util.Iterator;
import java.util.function.Consumer;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import java.util.Optional;
import net.minecraft.world.level.Level;
import java.util.function.Function;
import java.util.Objects;
import java.util.stream.Stream;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.util.StringUtil;
import net.minecraft.world.entity.player.Player;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.core.HolderLookup;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.util.Mth;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.level.block.StructureBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.StructureMode;
import net.minecraft.resources.Identifier;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.core.Vec3i;
import net.minecraft.core.BlockPos;

public class StructureBlockEntity extends BlockEntity implements BoundingBoxRenderable
{
    private static final int SCAN_CORNER_BLOCKS_RANGE = 5;
    public static final int MAX_OFFSET_PER_AXIS = 48;
    public static final int MAX_SIZE_PER_AXIS = 48;
    public static final String AUTHOR_TAG = "author";
    private static final String DEFAULT_AUTHOR = "";
    private static final String DEFAULT_METADATA = "";
    private static final BlockPos DEFAULT_POS;
    private static final Vec3i DEFAULT_SIZE;
    private static final Rotation DEFAULT_ROTATION;
    private static final Mirror DEFAULT_MIRROR;
    private static final boolean DEFAULT_IGNORE_ENTITIES = true;
    private static final boolean DEFAULT_STRICT = false;
    private static final boolean DEFAULT_POWERED = false;
    private static final boolean DEFAULT_SHOW_AIR = false;
    private static final boolean DEFAULT_SHOW_BOUNDING_BOX = true;
    private static final float DEFAULT_INTEGRITY = 1.0f;
    private static final long DEFAULT_SEED = 0L;
    private Identifier structureName;
    public String author;
    public String metaData;
    public BlockPos structurePos;
    public Vec3i structureSize;
    public Mirror mirror;
    public Rotation rotation;
    public StructureMode mode;
    public boolean ignoreEntities;
    private boolean strict;
    private boolean powered;
    public boolean showAir;
    public boolean showBoundingBox;
    public float integrity;
    public long seed;
    
    public StructureBlockEntity(final BlockPos pos, final BlockState blockState) {
        super(BlockEntityType.STRUCTURE_BLOCK, pos, blockState);
        this.author = "";
        this.metaData = "";
        this.structurePos = StructureBlockEntity.DEFAULT_POS;
        this.structureSize = StructureBlockEntity.DEFAULT_SIZE;
        this.mirror = Mirror.NONE;
        this.rotation = Rotation.NONE;
        this.ignoreEntities = true;
        this.strict = false;
        this.powered = false;
        this.showAir = false;
        this.showBoundingBox = true;
        this.integrity = 1.0f;
        this.seed = 0L;
        this.mode = blockState.getValue(StructureBlock.MODE);
    }
    
    @Override
    protected void saveAdditional(final ValueOutput output) {
        super.saveAdditional(output);
        output.putString("name", this.getStructureName());
        output.putString("author", this.author);
        output.putString("metadata", this.metaData);
        output.putInt("posX", this.structurePos.getX());
        output.putInt("posY", this.structurePos.getY());
        output.putInt("posZ", this.structurePos.getZ());
        output.putInt("sizeX", this.structureSize.getX());
        output.putInt("sizeY", this.structureSize.getY());
        output.putInt("sizeZ", this.structureSize.getZ());
        output.store("rotation", Rotation.LEGACY_CODEC, this.rotation);
        output.store("mirror", Mirror.LEGACY_CODEC, this.mirror);
        output.store("mode", StructureMode.LEGACY_CODEC, this.mode);
        output.putBoolean("ignoreEntities", this.ignoreEntities);
        output.putBoolean("strict", this.strict);
        output.putBoolean("powered", this.powered);
        output.putBoolean("showair", this.showAir);
        output.putBoolean("showboundingbox", this.showBoundingBox);
        output.putFloat("integrity", this.integrity);
        output.putLong("seed", this.seed);
    }
    
    @Override
    protected void loadAdditional(final ValueInput input) {
        super.loadAdditional(input);
        this.setStructureName(input.getStringOr("name", ""));
        this.author = input.getStringOr("author", "");
        this.metaData = input.getStringOr("metadata", "");
        final int i = Mth.clamp(input.getIntOr("posX", StructureBlockEntity.DEFAULT_POS.getX()), -48, 48);
        final int i2 = Mth.clamp(input.getIntOr("posY", StructureBlockEntity.DEFAULT_POS.getY()), -48, 48);
        final int i3 = Mth.clamp(input.getIntOr("posZ", StructureBlockEntity.DEFAULT_POS.getZ()), -48, 48);
        this.structurePos = new BlockPos(i, i2, i3);
        final int i4 = Mth.clamp(input.getIntOr("sizeX", StructureBlockEntity.DEFAULT_SIZE.getX()), 0, 48);
        final int i5 = Mth.clamp(input.getIntOr("sizeY", StructureBlockEntity.DEFAULT_SIZE.getY()), 0, 48);
        final int i6 = Mth.clamp(input.getIntOr("sizeZ", StructureBlockEntity.DEFAULT_SIZE.getZ()), 0, 48);
        this.structureSize = new Vec3i(i4, i5, i6);
        this.rotation = input.read("rotation", Rotation.LEGACY_CODEC).orElse(StructureBlockEntity.DEFAULT_ROTATION);
        this.mirror = input.read("mirror", Mirror.LEGACY_CODEC).orElse(StructureBlockEntity.DEFAULT_MIRROR);
        this.mode = input.read("mode", StructureMode.LEGACY_CODEC).orElse(StructureMode.DATA);
        this.ignoreEntities = input.getBooleanOr("ignoreEntities", true);
        this.strict = input.getBooleanOr("strict", false);
        this.powered = input.getBooleanOr("powered", false);
        this.showAir = input.getBooleanOr("showair", false);
        this.showBoundingBox = input.getBooleanOr("showboundingbox", true);
        this.integrity = input.getFloatOr("integrity", 1.0f);
        this.seed = input.getLongOr("seed", 0L);
        this.updateBlockState();
    }
    
    private void updateBlockState() {
        if (super.level != null) {
            final BlockPos blockPos = this.getBlockPos();
            final BlockState blockState = super.level.getBlockState(blockPos);
            if (blockState.is(Blocks.STRUCTURE_BLOCK)) {
                super.level.setBlock(blockPos, ((StateHolder<O, BlockState>)blockState).setValue(StructureBlock.MODE, this.mode), 2);
            }
        }
    }
    
    @Override
    public ClientboundBlockEntityDataPacket getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }
    
    @Override
    public CompoundTag getUpdateTag(final HolderLookup.Provider registries) {
        return this.saveCustomOnly(registries);
    }
    
    public boolean usedBy(final Player player) {
        if (!player.canUseGameMasterBlocks()) {
            return false;
        }
        if (player.level().isClientSide()) {
            player.openStructureBlock(this);
        }
        return true;
    }
    
    public String getStructureName() {
        return (this.structureName == null) ? "" : this.structureName.toString();
    }
    
    public boolean hasStructureName() {
        return this.structureName != null;
    }
    
    public void setStructureName(final String structureName) {
        this.setStructureName(StringUtil.isNullOrEmpty(structureName) ? null : Identifier.tryParse(structureName));
    }
    
    public void setStructureName(final Identifier structureName) {
        this.structureName = structureName;
    }
    
    public void createdBy(final LivingEntity author) {
        this.author = author.getPlainTextName();
    }
    
    public BlockPos getStructurePos() {
        return this.structurePos;
    }
    
    public void setStructurePos(final BlockPos structurePos) {
        this.structurePos = structurePos;
    }
    
    public Vec3i getStructureSize() {
        return this.structureSize;
    }
    
    public void setStructureSize(final Vec3i structureSize) {
        this.structureSize = structureSize;
    }
    
    public Mirror getMirror() {
        return this.mirror;
    }
    
    public void setMirror(final Mirror mirror) {
        this.mirror = mirror;
    }
    
    public Rotation getRotation() {
        return this.rotation;
    }
    
    public void setRotation(final Rotation rotation) {
        this.rotation = rotation;
    }
    
    public String getMetaData() {
        return this.metaData;
    }
    
    public void setMetaData(final String metaData) {
        this.metaData = metaData;
    }
    
    public StructureMode getMode() {
        return this.mode;
    }
    
    public void setMode(final StructureMode mode) {
        this.mode = mode;
        final BlockState blockState = super.level.getBlockState(this.getBlockPos());
        if (blockState.is(Blocks.STRUCTURE_BLOCK)) {
            super.level.setBlock(this.getBlockPos(), ((StateHolder<O, BlockState>)blockState).setValue(StructureBlock.MODE, mode), 2);
        }
    }
    
    public boolean isIgnoreEntities() {
        return this.ignoreEntities;
    }
    
    public boolean isStrict() {
        return this.strict;
    }
    
    public void setIgnoreEntities(final boolean ignoreEntities) {
        this.ignoreEntities = ignoreEntities;
    }
    
    public void setStrict(final boolean strict) {
        this.strict = strict;
    }
    
    public float getIntegrity() {
        return this.integrity;
    }
    
    public void setIntegrity(final float integrity) {
        this.integrity = integrity;
    }
    
    public long getSeed() {
        return this.seed;
    }
    
    public void setSeed(final long seed) {
        this.seed = seed;
    }
    
    public boolean detectSize() {
        if (this.mode != StructureMode.SAVE) {
            return false;
        }
        final BlockPos blockPos = this.getBlockPos();
        final int i = 80;
        final BlockPos blockPos2 = new BlockPos(blockPos.getX() - 80, super.level.getMinY(), blockPos.getZ() - 80);
        final BlockPos blockPos3 = new BlockPos(blockPos.getX() + 80, super.level.getMaxY(), blockPos.getZ() + 80);
        final Stream<BlockPos> relatedCorners = this.getRelatedCorners(blockPos2, blockPos3);
        return calculateEnclosingBoundingBox(blockPos, relatedCorners).filter(boundingBox -> {
            final int i2 = boundingBox.maxX() - boundingBox.minX();
            final int i3 = boundingBox.maxY() - boundingBox.minY();
            final int i4 = boundingBox.maxZ() - boundingBox.minZ();
            if (i2 > 1 && i3 > 1 && i4 > 1) {
                this.structurePos = new BlockPos(boundingBox.minX() - blockPos.getX() + 1, boundingBox.minY() - blockPos.getY() + 1, boundingBox.minZ() - blockPos.getZ() + 1);
                this.structureSize = new Vec3i(i2 - 1, i3 - 1, i4 - 1);
                this.setChanged();
                final BlockState blockState = super.level.getBlockState(blockPos);
                super.level.sendBlockUpdated(blockPos, blockState, blockState, 3);
                return true;
            }
            else {
                return false;
            }
        }).isPresent();
    }
    
    private Stream<BlockPos> getRelatedCorners(final BlockPos minPos, final BlockPos maxPos) {
        final Stream<BlockPos> filter = BlockPos.betweenClosedStream(minPos, maxPos).filter(pos -> super.level.getBlockState(pos).is(Blocks.STRUCTURE_BLOCK));
        final Level level = super.level;
        Objects.requireNonNull(level);
        return (Stream<BlockPos>)filter.map((Function<? super BlockPos, ?>)level::getBlockEntity).filter(blockEntity -> blockEntity instanceof StructureBlockEntity).map(blockEntity -> blockEntity).filter(blockEntity -> blockEntity.mode == StructureMode.CORNER && Objects.equals(this.structureName, blockEntity.structureName)).map((Function<? super Object, ?>)BlockEntity::getBlockPos);
    }
    
    private static Optional<BoundingBox> calculateEnclosingBoundingBox(final BlockPos pos, final Stream<BlockPos> relatedCorners) {
        final Iterator<BlockPos> iterator = relatedCorners.iterator();
        if (!iterator.hasNext()) {
            return Optional.empty();
        }
        final BlockPos blockPos = iterator.next();
        final BoundingBox boundingBox = new BoundingBox(blockPos);
        if (iterator.hasNext()) {
            final Iterator<BlockPos> iterator2 = iterator;
            final BoundingBox obj = boundingBox;
            Objects.requireNonNull(obj);
            iterator2.forEachRemaining(obj::encapsulate);
        }
        else {
            boundingBox.encapsulate(pos);
        }
        return Optional.of(boundingBox);
    }
    
    public boolean saveStructure() {
        return this.mode == StructureMode.SAVE && this.saveStructure(true);
    }
    
    public boolean saveStructure(final boolean writeToDisk) {
        if (this.structureName != null) {
            final Level level = super.level;
            if (level instanceof final ServerLevel serverLevel) {
                final BlockPos var4 = this.getBlockPos().offset(this.structurePos);
                return saveStructure(serverLevel, this.structureName, var4, this.structureSize, this.ignoreEntities, this.author, writeToDisk, List.of());
            }
        }
        return false;
    }
    
    public static boolean saveStructure(final ServerLevel level, final Identifier structureName, final BlockPos pos, final Vec3i size, final boolean ignoreEntities, final String author, final boolean writeToDisk, final List<Block> ignoredBlocks) {
        final StructureTemplateManager structureManager = level.getStructureManager();
        StructureTemplate structureTemplate;
        try {
            structureTemplate = structureManager.getOrCreate(structureName);
        }
        catch (final IdentifierException var12) {
            return false;
        }
        structureTemplate.fillFromWorld(level, pos, size, !ignoreEntities, Stream.concat(ignoredBlocks.stream(), (Stream<? extends Block>)Stream.of(Blocks.STRUCTURE_VOID)).toList());
        structureTemplate.setAuthor(author);
        if (writeToDisk) {
            try {
                return structureManager.save(structureName);
            }
            catch (final IdentifierException var13) {
                return false;
            }
        }
        return true;
    }
    
    public static RandomSource createRandom(final long seed) {
        return (seed == 0L) ? RandomSource.create(Util.getMillis()) : RandomSource.create(seed);
    }
    
    public boolean placeStructureIfSameSize(final ServerLevel level) {
        if (this.mode != StructureMode.LOAD || this.structureName == null) {
            return false;
        }
        final StructureTemplate structureTemplate = level.getStructureManager().get(this.structureName).orElse(null);
        if (structureTemplate == null) {
            return false;
        }
        if (structureTemplate.getSize().equals(this.structureSize)) {
            this.placeStructure(level, structureTemplate);
            return true;
        }
        this.loadStructureInfo(structureTemplate);
        return false;
    }
    
    public boolean loadStructureInfo(final ServerLevel level) {
        final StructureTemplate structureTemplate = this.getStructureTemplate(level);
        if (structureTemplate == null) {
            return false;
        }
        this.loadStructureInfo(structureTemplate);
        return true;
    }
    
    private void loadStructureInfo(final StructureTemplate structureTemplate) {
        this.author = (StringUtil.isNullOrEmpty(structureTemplate.getAuthor()) ? "" : structureTemplate.getAuthor());
        this.structureSize = structureTemplate.getSize();
        this.setChanged();
    }
    
    public void placeStructure(final ServerLevel level) {
        final StructureTemplate structureTemplate = this.getStructureTemplate(level);
        if (structureTemplate != null) {
            this.placeStructure(level, structureTemplate);
        }
    }
    
    private StructureTemplate getStructureTemplate(final ServerLevel level) {
        return (this.structureName == null) ? null : level.getStructureManager().get(this.structureName).orElse(null);
    }
    
    private void placeStructure(final ServerLevel level, final StructureTemplate structureTemplate) {
        this.loadStructureInfo(structureTemplate);
        final StructurePlaceSettings structurePlaceSettings = new StructurePlaceSettings().setMirror(this.mirror).setRotation(this.rotation).setIgnoreEntities(this.ignoreEntities).setKnownShape(this.strict);
        if (this.integrity < 1.0f) {
            structurePlaceSettings.clearProcessors().addProcessor(new BlockRotProcessor(Mth.clamp(this.integrity, 0.0f, 1.0f))).setRandom(createRandom(this.seed));
        }
        final BlockPos blockPos = this.getBlockPos().offset(this.structurePos);
        if (SharedConstants.DEBUG_STRUCTURE_EDIT_MODE) {
            BlockPos.betweenClosed(blockPos, blockPos.offset(this.structureSize)).forEach(blockPos1 -> level.setBlock(blockPos1, Blocks.STRUCTURE_VOID.defaultBlockState(), 2));
        }
        structureTemplate.placeInWorld(level, blockPos, blockPos, structurePlaceSettings, createRandom(this.seed), 0x2 | (this.strict ? 816 : 0));
    }
    
    public void unloadStructure() {
        if (this.structureName != null) {
            final ServerLevel serverLevel = (ServerLevel)super.level;
            final StructureTemplateManager structureManager = serverLevel.getStructureManager();
            structureManager.remove(this.structureName);
        }
    }
    
    public boolean isStructureLoadable() {
        if (this.mode == StructureMode.LOAD && !super.level.isClientSide() && this.structureName != null) {
            final ServerLevel serverLevel = (ServerLevel)super.level;
            final StructureTemplateManager structureManager = serverLevel.getStructureManager();
            try {
                return structureManager.get(this.structureName).isPresent();
            }
            catch (final IdentifierException var4) {
                return false;
            }
        }
        return false;
    }
    
    public boolean isPowered() {
        return this.powered;
    }
    
    public void setPowered(final boolean powered) {
        this.powered = powered;
    }
    
    public boolean getShowAir() {
        return this.showAir;
    }
    
    public void setShowAir(final boolean showAir) {
        this.showAir = showAir;
    }
    
    public boolean getShowBoundingBox() {
        return this.showBoundingBox;
    }
    
    public void setShowBoundingBox(final boolean showBoundingBox) {
        this.showBoundingBox = showBoundingBox;
    }
    
    @Override
    public Mode renderMode() {
        if (this.mode != StructureMode.SAVE && this.mode != StructureMode.LOAD) {
            return Mode.NONE;
        }
        if (this.mode == StructureMode.SAVE && this.showAir) {
            return Mode.BOX_AND_INVISIBLE_BLOCKS;
        }
        return (this.mode != StructureMode.SAVE && !this.showBoundingBox) ? Mode.NONE : Mode.BOX;
    }
    
    @Override
    public RenderableBox getRenderableBox() {
        final BlockPos structurePos = this.getStructurePos();
        final Vec3i structureSize = this.getStructureSize();
        final int x = structurePos.getX();
        final int z = structurePos.getZ();
        final int y = structurePos.getY();
        final int i = y + structureSize.getY();
        int x2 = 0;
        int i2 = 0;
        switch (this.mirror) {
            case LEFT_RIGHT: {
                x2 = structureSize.getX();
                i2 = -structureSize.getZ();
                break;
            }
            case FRONT_BACK: {
                x2 = -structureSize.getX();
                i2 = structureSize.getZ();
                break;
            }
            default: {
                x2 = structureSize.getX();
                i2 = structureSize.getZ();
                break;
            }
        }
        int i3 = 0;
        int i4 = 0;
        int i5 = 0;
        int i6 = 0;
        switch (this.rotation) {
            case CLOCKWISE_90: {
                i3 = ((i2 < 0) ? x : (x + 1));
                i4 = ((x2 < 0) ? (z + 1) : z);
                i5 = i3 - i2;
                i6 = i4 + x2;
                break;
            }
            case CLOCKWISE_180: {
                i3 = ((x2 < 0) ? x : (x + 1));
                i4 = ((i2 < 0) ? z : (z + 1));
                i5 = i3 - x2;
                i6 = i4 - i2;
                break;
            }
            case COUNTERCLOCKWISE_90: {
                i3 = ((i2 < 0) ? (x + 1) : x);
                i4 = ((x2 < 0) ? z : (z + 1));
                i5 = i3 + i2;
                i6 = i4 - x2;
                break;
            }
            default: {
                i3 = ((x2 < 0) ? (x + 1) : x);
                i4 = ((i2 < 0) ? (z + 1) : z);
                i5 = i3 + x2;
                i6 = i4 + i2;
                break;
            }
        }
        return RenderableBox.fromCorners(i3, y, i4, i5, i, i6);
    }
    
    static {
        DEFAULT_POS = new BlockPos(0, 1, 0);
        DEFAULT_SIZE = Vec3i.ZERO;
        DEFAULT_ROTATION = Rotation.NONE;
        DEFAULT_MIRROR = Mirror.NONE;
    }
    
    public enum UpdateType
    {
        UPDATE_DATA, 
        SAVE_AREA, 
        LOAD_AREA, 
        SCAN_AREA;
    }
}
