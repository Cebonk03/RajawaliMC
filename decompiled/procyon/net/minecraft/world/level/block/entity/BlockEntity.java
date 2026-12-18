// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.block.entity;

import com.mojang.logging.LogUtils;
import net.minecraft.world.level.LevelAccessor;
import org.bukkit.craftbukkit.block.CraftBlock;
import com.universeprojects.config.UniverseConfig;
import org.bukkit.inventory.InventoryHolder;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.network.chat.ComponentSerialization;
import net.minecraft.network.chat.Component;
import java.util.function.Predicate;
import net.minecraft.core.component.PatchedDataComponentMap;
import net.minecraft.core.component.DataComponents;
import java.util.HashSet;
import net.minecraft.core.component.DataComponentType;
import java.util.Set;
import net.minecraft.core.component.DataComponentPatch;
import net.minecraft.world.item.ItemStack;
import net.minecraft.core.component.DataComponentGetter;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.level.LevelHeightAccessor;
import net.minecraft.CrashReportDetail;
import net.minecraft.CrashReportCategory;
import net.minecraft.world.Containers;
import net.minecraft.world.Container;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.Packet;
import net.minecraft.world.level.storage.TagValueInput;
import net.minecraft.world.level.storage.TagValueOutput;
import net.minecraft.util.ProblemReporter;
import net.minecraft.core.HolderLookup;
import net.minecraft.world.level.storage.ValueOutput;
import java.util.Optional;
import java.util.function.Consumer;
import java.util.Objects;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.core.SectionPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.block.Block;
import net.minecraft.core.component.DataComponentMap;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import org.slf4j.Logger;
import com.mojang.serialization.Codec;
import org.bukkit.craftbukkit.persistence.CraftPersistentDataContainer;
import org.bukkit.craftbukkit.persistence.CraftPersistentDataTypeRegistry;
import net.minecraft.util.debug.DebugValueSource;

public abstract class BlockEntity implements DebugValueSource
{
    static boolean ignoreBlockEntityUpdates;
    private static final CraftPersistentDataTypeRegistry DATA_TYPE_REGISTRY;
    public final CraftPersistentDataContainer persistentDataContainer;
    private static final Codec<BlockEntityType<?>> TYPE_CODEC;
    private static final Logger LOGGER;
    private final BlockEntityType<?> type;
    protected Level level;
    protected final BlockPos worldPosition;
    protected boolean remove;
    private BlockState blockState;
    private DataComponentMap components;
    public Block block;
    public boolean isValid;
    public boolean hasLevel;
    
    public BlockEntity(final BlockEntityType<?> type, final BlockPos pos, final BlockState blockState) {
        this.components = DataComponentMap.EMPTY;
        this.type = type;
        this.worldPosition = pos.immutable();
        this.validateBlockState(blockState);
        this.blockState = blockState;
        this.block = (Block)blockState.owner;
        this.isValid = type.isValid(blockState);
        this.persistentDataContainer = new CraftPersistentDataContainer(BlockEntity.DATA_TYPE_REGISTRY);
    }
    
    private void validateBlockState(final BlockState state) {
        if (!this.isValidBlockState(state)) {
            throw new IllegalStateException("Invalid block entity " + this.getNameForReporting() + " state at " + String.valueOf(this.worldPosition) + ", got " + String.valueOf(state));
        }
    }
    
    public boolean isValidBlockState(final BlockState state) {
        return this.type.isValid(state);
    }
    
    public static BlockPos getPosFromTag(final ChunkPos chunkPos, final CompoundTag tag) {
        int intOr = tag.getIntOr("x", 0);
        final int intOr2 = tag.getIntOr("y", 0);
        int intOr3 = tag.getIntOr("z", 0);
        if (chunkPos != null) {
            final int sectionPosCoord = SectionPos.blockToSectionCoord(intOr);
            final int sectionPosCoord2 = SectionPos.blockToSectionCoord(intOr3);
            if (sectionPosCoord != chunkPos.x || sectionPosCoord2 != chunkPos.z) {
                BlockEntity.LOGGER.warn("Block entity {} found in a wrong chunk, expected position from chunk {}", tag, chunkPos);
                intOr = chunkPos.getBlockX(SectionPos.sectionRelative(intOr));
                intOr3 = chunkPos.getBlockZ(SectionPos.sectionRelative(intOr3));
            }
        }
        return new BlockPos(intOr, intOr2, intOr3);
    }
    
    public Level getLevel() {
        return this.level;
    }
    
    public void setLevel(final Level level) {
        this.level = level;
        this.hasLevel = true;
    }
    
    public boolean hasLevel() {
        return this.hasLevel;
    }
    
    protected void loadAdditional(final ValueInput input) {
        this.persistentDataContainer.clear();
        final Optional<CompoundTag> read = input.read("PublicBukkitValues", CompoundTag.CODEC);
        final CraftPersistentDataContainer persistentDataContainer = this.persistentDataContainer;
        Objects.requireNonNull(persistentDataContainer);
        read.ifPresent(persistentDataContainer::putAll);
    }
    
    public final void loadWithComponents(final ValueInput input) {
        this.loadAdditional(input);
        this.components = input.read("components", DataComponentMap.CODEC).orElse(DataComponentMap.EMPTY);
    }
    
    public final void loadCustomOnly(final ValueInput input) {
        this.loadAdditional(input);
    }
    
    protected void saveAdditional(final ValueOutput output) {
    }
    
    public final CompoundTag saveWithFullMetadata(final HolderLookup.Provider registries) {
        CompoundTag var4;
        try (final ProblemReporter.ScopedCollector scopedCollector = new ProblemReporter.ScopedCollector(this.problemPath(), BlockEntity.LOGGER)) {
            final TagValueOutput tagValueOutput = TagValueOutput.createWithContext(scopedCollector, registries);
            this.saveWithFullMetadata(tagValueOutput);
            var4 = tagValueOutput.buildResult();
        }
        return var4;
    }
    
    public void saveWithFullMetadata(final ValueOutput output) {
        this.saveWithoutMetadata(output);
        this.saveMetadata(output);
    }
    
    public void saveWithId(final ValueOutput output) {
        this.saveWithoutMetadata(output);
        this.saveId(output);
    }
    
    public final CompoundTag saveWithoutMetadata(final HolderLookup.Provider registries) {
        CompoundTag var4;
        try (final ProblemReporter.ScopedCollector scopedCollector = new ProblemReporter.ScopedCollector(this.problemPath(), BlockEntity.LOGGER)) {
            final TagValueOutput tagValueOutput = TagValueOutput.createWithContext(scopedCollector, registries);
            this.saveWithoutMetadata(tagValueOutput);
            var4 = tagValueOutput.buildResult();
        }
        return var4;
    }
    
    public void saveWithoutMetadata(final ValueOutput output) {
        this.saveAdditional(output);
        output.store("components", DataComponentMap.CODEC, this.components);
        if (!this.persistentDataContainer.isEmpty()) {
            output.store("PublicBukkitValues", CompoundTag.CODEC, this.persistentDataContainer.toTagCompound());
        }
    }
    
    public final CompoundTag saveCustomOnly(final HolderLookup.Provider registries) {
        CompoundTag var4;
        try (final ProblemReporter.ScopedCollector scopedCollector = new ProblemReporter.ScopedCollector(this.problemPath(), BlockEntity.LOGGER)) {
            final TagValueOutput tagValueOutput = TagValueOutput.createWithContext(scopedCollector, registries);
            this.saveCustomOnly(tagValueOutput);
            var4 = tagValueOutput.buildResult();
        }
        return var4;
    }
    
    public void saveCustomOnly(final ValueOutput output) {
        this.saveAdditional(output);
        if (!this.persistentDataContainer.isEmpty()) {
            output.store("PublicBukkitValues", CompoundTag.CODEC, this.persistentDataContainer.toTagCompound());
        }
    }
    
    public void saveId(final ValueOutput output) {
        addEntityType(output, this.getType());
    }
    
    public static void addEntityType(final ValueOutput output, final BlockEntityType<?> entityType) {
        output.store("id", BlockEntity.TYPE_CODEC, entityType);
    }
    
    private void saveMetadata(final ValueOutput output) {
        this.saveId(output);
        output.putInt("x", this.worldPosition.getX());
        output.putInt("y", this.worldPosition.getY());
        output.putInt("z", this.worldPosition.getZ());
    }
    
    public static BlockEntity loadStatic(final BlockPos pos, final BlockState state, final CompoundTag tag, final HolderLookup.Provider registries) {
        final BlockEntityType<?> blockEntityType = tag.read("id", BlockEntity.TYPE_CODEC).orElse(null);
        if (blockEntityType == null) {
            BlockEntity.LOGGER.error("Skipping block entity with invalid type: {}", tag.get("id"));
            return null;
        }
        BlockEntity blockEntity;
        try {
            blockEntity = (BlockEntity)blockEntityType.create(pos, state);
        }
        catch (final Throwable var12) {
            BlockEntity.LOGGER.error("Failed to create block entity {} for block {} at position {} ", blockEntityType, pos, state, var12);
            return null;
        }
        try {
            BlockEntity var13;
            try (final ProblemReporter.ScopedCollector scopedCollector = new ProblemReporter.ScopedCollector(blockEntity.problemPath(), BlockEntity.LOGGER)) {
                blockEntity.loadWithComponents(TagValueInput.create(scopedCollector, registries, tag));
                var13 = blockEntity;
            }
            return var13;
        }
        catch (final Throwable var14) {
            BlockEntity.LOGGER.error("Failed to load data for block entity {} for block {} at position {}", blockEntityType, pos, state, var14);
            return null;
        }
    }
    
    public void setChanged() {
        if (this.level != null) {
            if (BlockEntity.ignoreBlockEntityUpdates) {
                return;
            }
            setChanged(this.level, this.worldPosition, this.blockState);
        }
    }
    
    protected static void setChanged(final Level level, final BlockPos pos, final BlockState state) {
        level.blockEntityChanged(pos);
        if (!state.isAir()) {
            level.updateNeighbourForOutputSignal(pos, state.getBlock());
        }
    }
    
    public BlockPos getBlockPos() {
        return this.worldPosition;
    }
    
    public BlockState getBlockState() {
        return this.blockState;
    }
    
    public Packet<ClientGamePacketListener> getUpdatePacket() {
        return null;
    }
    
    public CompoundTag getUpdateTag(final HolderLookup.Provider registries) {
        return new CompoundTag();
    }
    
    public boolean isRemoved() {
        return this.remove;
    }
    
    public void setRemoved() {
        this.remove = true;
    }
    
    public void clearRemoved() {
        this.remove = false;
    }
    
    public void preRemoveSideEffects(final BlockPos pos, final BlockState state) {
        if (this instanceof final Container container) {
            if (this.level != null) {
                Containers.dropContents(this.level, pos, container);
            }
        }
    }
    
    public boolean triggerEvent(final int id, final int type) {
        return false;
    }
    
    public void fillCrashReportCategory(final CrashReportCategory category) {
        category.setDetail("Name", this::getNameForReporting);
        final String name = "Cached block";
        final BlockState blockState = this.getBlockState();
        Objects.requireNonNull(blockState);
        category.setDetail(name, (CrashReportDetail<String>)blockState::toString);
        if (this.level == null) {
            category.setDetail("Block location", () -> String.valueOf(this.worldPosition) + " (world missing)");
        }
        else {
            final String name2 = "Actual block";
            final BlockState blockState2 = this.level.getBlockState(this.worldPosition);
            Objects.requireNonNull(blockState2);
            category.setDetail(name2, (CrashReportDetail<String>)blockState2::toString);
            CrashReportCategory.populateBlockLocationDetails(category, this.level, this.worldPosition);
        }
    }
    
    public String getNameForReporting() {
        return String.valueOf(BuiltInRegistries.BLOCK_ENTITY_TYPE.getKey(this.getType())) + " // " + this.getClass().getCanonicalName();
    }
    
    public BlockEntityType<?> getType() {
        return this.type;
    }
    
    @Deprecated
    public void setBlockState(final BlockState blockState) {
        this.validateBlockState(blockState);
        this.blockState = blockState;
        this.block = (Block)blockState.owner;
        this.isValid = this.type.isValid(blockState);
    }
    
    protected void applyImplicitComponents(final DataComponentGetter componentGetter) {
    }
    
    public final void applyComponentsFromItemStack(final ItemStack stack) {
        this.applyComponents(stack.getPrototype(), stack.getComponentsPatch());
    }
    
    public final void applyComponents(final DataComponentMap components, final DataComponentPatch patch) {
        this.applyComponentsSet(components, patch);
    }
    
    public final Set<DataComponentType<?>> applyComponentsSet(final DataComponentMap components, final DataComponentPatch patch) {
        final Set<DataComponentType<?>> set = new HashSet<DataComponentType<?>>();
        set.add(DataComponents.BLOCK_ENTITY_DATA);
        set.add(DataComponents.BLOCK_STATE);
        final DataComponentMap dataComponentMap = PatchedDataComponentMap.fromPatch(components, patch);
        this.applyImplicitComponents(new DataComponentGetter(this) {
            @Override
            public <T> T get(final DataComponentType<? extends T> component) {
                set.add(component);
                return dataComponentMap.get(component);
            }
            
            @Override
            public <T> T getOrDefault(final DataComponentType<? extends T> component, final T defaultValue) {
                set.add(component);
                return dataComponentMap.getOrDefault(component, defaultValue);
            }
        });
        final Set<DataComponentType<?>> obj = set;
        Objects.requireNonNull((HashSet)obj);
        final DataComponentPatch dataComponentPatch = patch.forget((Predicate<DataComponentType<?>>)obj::contains);
        this.components = dataComponentPatch.split().added();
        set.remove(DataComponents.BLOCK_ENTITY_DATA);
        return set;
    }
    
    protected void collectImplicitComponents(final DataComponentMap.Builder components) {
    }
    
    @Deprecated
    public void removeComponentsFromTag(final ValueOutput output) {
    }
    
    public final DataComponentMap collectComponents() {
        final DataComponentMap.Builder builder = DataComponentMap.builder();
        builder.addAll(this.components);
        this.collectImplicitComponents(builder);
        return builder.build();
    }
    
    public DataComponentMap components() {
        return this.components;
    }
    
    public void setComponents(final DataComponentMap components) {
        this.components = components;
    }
    
    public static Component parseCustomNameSafe(final ValueInput input, final String customName) {
        return input.read(customName, ComponentSerialization.CODEC).orElse(null);
    }
    
    public ProblemReporter.PathElement problemPath() {
        return new BlockEntityPathElement(this);
    }
    
    @Override
    public void registerDebugValues(final ServerLevel level, final Registration registrar) {
    }
    
    public InventoryHolder getOwner() {
        return this.getOwner(!UniverseConfig.disableBlockSnapshotCreation);
    }
    
    public InventoryHolder getOwner(final boolean useSnapshot) {
        if (this.level == null) {
            return null;
        }
        final org.bukkit.block.Block block = CraftBlock.at(this.level, this.worldPosition);
        final org.bukkit.block.BlockState state = block.getState(useSnapshot);
        InventoryHolder inventoryHolder2;
        if (state instanceof final InventoryHolder inventoryHolder3) {
            final InventoryHolder inventoryHolder = inventoryHolder2 = inventoryHolder3;
        }
        else {
            inventoryHolder2 = null;
        }
        return inventoryHolder2;
    }
    
    public CompoundTag sanitizeSentNbt(final CompoundTag tag) {
        tag.remove("PublicBukkitValues");
        return tag;
    }
    
    static {
        DATA_TYPE_REGISTRY = new CraftPersistentDataTypeRegistry();
        TYPE_CODEC = BuiltInRegistries.BLOCK_ENTITY_TYPE.byNameCodec();
        LOGGER = LogUtils.getLogger();
    }
    
    record BlockEntityPathElement(BlockEntity blockEntity) implements ProblemReporter.PathElement {
        @Override
        public String get() {
            return this.blockEntity.getNameForReporting() + "@" + String.valueOf(this.blockEntity.getBlockPos());
        }
    }
}
