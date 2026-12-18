// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.craftbukkit.inventory;

import net.minecraft.core.component.DataComponents;
import com.google.common.collect.Sets;
import org.bukkit.inventory.meta.Repairable;
import org.bukkit.inventory.meta.Damageable;
import org.bukkit.inventory.meta.ItemMeta;
import net.minecraft.world.item.DyeColor;
import com.google.common.base.Preconditions;
import org.bukkit.World;
import net.minecraft.core.component.PatchedDataComponentMap;
import org.bukkit.craftbukkit.block.data.CraftBlockData;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.core.BlockPos;
import org.bukkit.craftbukkit.block.CraftBlockEntityState;
import com.google.common.collect.ImmutableMap;
import net.minecraft.nbt.Tag;
import java.util.Optional;
import com.mojang.serialization.DynamicOps;
import net.minecraft.nbt.NbtOps;
import net.minecraft.core.component.TypedDataComponent;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.core.HolderLookup;
import net.minecraft.world.level.storage.TagValueOutput;
import org.bukkit.craftbukkit.CraftRegistry;
import net.minecraft.util.ProblemReporter;
import org.bukkit.util.BlockVector;
import org.bukkit.block.BlockState;
import java.util.Map;
import java.util.Iterator;
import java.util.Objects;
import org.bukkit.craftbukkit.block.CraftBlockStates;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.component.DataComponentPatch;
import net.minecraft.core.component.DataComponentMap;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.item.component.TypedEntityData;
import org.bukkit.Material;
import java.util.Set;
import org.bukkit.configuration.serialization.DelegateDeserialization;
import org.bukkit.inventory.meta.BlockStateMeta;

@DelegateDeserialization(SerializableMeta.class)
public class CraftMetaBlockState extends CraftMetaItem implements BlockStateMeta
{
    private static final Set<Material> SHULKER_BOX_MATERIALS;
    static final ItemMetaKeyType<TypedEntityData<BlockEntityType<?>>> BLOCK_ENTITY_TAG;
    static final ItemMetaKey BLOCK_ENTITY_TAG_CUSTOM_DATA;
    static final ItemMetaKey BLOCK_ENTITY_COMPONENTS;
    private static final CompoundTag EMPTY_TAG;
    final Material material;
    DataComponentMap components;
    CompoundTag blockEntityTag;
    private CompoundTag internalTag;
    
    private Material materialForBlockEntityType() {
        return this.material;
    }
    
    CraftMetaBlockState(final CraftMetaItem meta, final Material material) {
        super(meta);
        this.components = ((this.components != null) ? this.components : DataComponentMap.EMPTY);
        this.blockEntityTag = ((this.blockEntityTag != null) ? this.blockEntityTag : CraftMetaBlockState.EMPTY_TAG);
        this.material = material;
        if (meta instanceof final CraftMetaBlockState metaBlockState) {
            if (metaBlockState.material == material) {
                this.components = metaBlockState.components;
                this.blockEntityTag = metaBlockState.blockEntityTag;
                return;
            }
        }
        this.components = DataComponentMap.EMPTY;
        this.blockEntityTag = CraftMetaBlockState.EMPTY_TAG;
    }
    
    CraftMetaBlockState(final DataComponentPatch tag, final Material material, final Set<DataComponentType<?>> extraHandledDcts) {
        super(tag, extraHandledDcts);
        this.components = ((this.components != null) ? this.components : DataComponentMap.EMPTY);
        this.blockEntityTag = ((this.blockEntityTag != null) ? this.blockEntityTag : CraftMetaBlockState.EMPTY_TAG);
        this.material = material;
        this.updateBlockState(tag);
    }
    
    private void updateBlockState(final DataComponentPatch tag) {
        CraftMetaItem.getOrEmpty(tag, CraftMetaBlockState.BLOCK_ENTITY_TAG).ifPresent(nbt -> this.blockEntityTag = nbt.copyTagWithBlockEntityId());
        if (!tag.isEmpty()) {
            final DataComponentMap.Builder map = DataComponentMap.builder();
            final BlockEntity dummyBlockEntity = Objects.requireNonNull(CraftBlockStates.createNewBlockEntity(this.materialForBlockEntityType()));
            final Set<DataComponentType<?>> applied = dummyBlockEntity.applyComponentsSet(DataComponentMap.EMPTY, DataComponentPatch.EMPTY);
            for (final DataComponentType<?> seen : applied) {
                super.unhandledTags.clear(seen);
            }
            if (!applied.isEmpty()) {
                for (final DataComponentType type : applied) {
                    if (CraftMetaItem.DEFAULT_HANDLED_DCTS.contains(type)) {
                        continue;
                    }
                    CraftMetaItem.getOrEmpty(tag, (DataComponentType<Object>)type).ifPresent(value -> map.set(type, value));
                }
            }
            this.components = map.build();
        }
    }
    
    CraftMetaBlockState(final Map<String, Object> map) {
        super(map);
        this.components = ((this.components != null) ? this.components : DataComponentMap.EMPTY);
        this.blockEntityTag = ((this.blockEntityTag != null) ? this.blockEntityTag : CraftMetaBlockState.EMPTY_TAG);
        final String blockMaterial = SerializableMeta.getString(map, "blockMaterial", true);
        final Material material = Material.getMaterial(blockMaterial);
        this.material = ((material != null) ? material : Material.AIR);
        if (this.internalTag != null) {
            this.setBlockState(getBlockState(this.material, this.internalTag));
            this.internalTag = null;
        }
        final BlockVector legacyPosition = SerializableMeta.getObject(BlockVector.class, map, "blockPosition", true);
        if (legacyPosition != null) {
            final CompoundTag blockEntityTag = this.blockEntityTag.copy();
            try (final ProblemReporter.ScopedCollector problemReporter = new ProblemReporter.ScopedCollector(() -> "blockEntityTag", CraftMetaItem.LOGGER)) {
                final TagValueOutput output = TagValueOutput.createWrappingWithContext(problemReporter, CraftRegistry.getMinecraftRegistry(), blockEntityTag);
                if (blockEntityTag.isEmpty()) {
                    BlockEntity.addEntityType(output, Objects.requireNonNull(CraftBlockStates.getBlockEntityType(this.materialForBlockEntityType())));
                }
                output.putInt("x", legacyPosition.getBlockX());
                output.putInt("y", legacyPosition.getBlockY());
                output.putInt("z", legacyPosition.getBlockZ());
            }
            this.blockEntityTag = blockEntityTag;
        }
    }
    
    @Override
    void applyToItem(final Applicator tag) {
        super.applyToItem(tag);
        final CompoundTag nbt = this.blockEntityTag.copy();
        if (!nbt.isEmpty()) {
            if (nbt.getString("id").isEmpty()) {
                try (final ProblemReporter.ScopedCollector problemReporter = new ProblemReporter.ScopedCollector(() -> "CraftMetaBlockState#apply", CraftMetaItem.LOGGER)) {
                    BlockEntity.addEntityType(TagValueOutput.createWrappingWithContext(problemReporter, CraftRegistry.getMinecraftRegistry(), nbt), Objects.requireNonNull(CraftBlockStates.getBlockEntityType(this.materialForBlockEntityType())));
                }
            }
            tag.put(CraftMetaBlockState.BLOCK_ENTITY_TAG, TypedEntityData.decodeBlockEntity(nbt));
        }
        for (final TypedDataComponent<?> component : this.components) {
            if (CraftMetaItem.DEFAULT_HANDLED_DCTS.contains(component.type())) {
                continue;
            }
            tag.builder.set(component);
        }
    }
    
    @Override
    void deserializeInternal(final CompoundTag tag, final Object context) {
        super.deserializeInternal(tag, context);
        final Optional<CompoundTag> blockEntityTag = tag.getCompound(CraftMetaBlockState.BLOCK_ENTITY_TAG.NBT);
        if (blockEntityTag.isPresent()) {
            this.internalTag = blockEntityTag.get();
            return;
        }
        tag.getCompound(CraftMetaBlockState.BLOCK_ENTITY_TAG_CUSTOM_DATA.NBT).ifPresent(blockEntityCustomTag -> this.blockEntityTag = blockEntityCustomTag.copy());
        tag.getCompound(CraftMetaBlockState.BLOCK_ENTITY_COMPONENTS.NBT).ifPresent(components -> this.components = DataComponentMap.CODEC.parse(CraftRegistry.getMinecraftRegistry().createSerializationContext((DynamicOps<Object>)NbtOps.INSTANCE), components).getOrThrow());
    }
    
    @Override
    void serializeInternal(final Map<String, Tag> internalTags) {
        if (!this.blockEntityTag.isEmpty()) {
            internalTags.put(CraftMetaBlockState.BLOCK_ENTITY_TAG_CUSTOM_DATA.NBT, this.blockEntityTag);
        }
        if (!this.components.isEmpty()) {
            final Tag componentsTag = DataComponentMap.CODEC.encodeStart((DynamicOps<Tag>)CraftRegistry.getMinecraftRegistry().createSerializationContext((DynamicOps<Object>)NbtOps.INSTANCE), this.components).getOrThrow();
            internalTags.put(CraftMetaBlockState.BLOCK_ENTITY_COMPONENTS.NBT, componentsTag);
        }
    }
    
    @Override
    ImmutableMap.Builder<String, Object> serialize(final ImmutableMap.Builder<String, Object> builder) {
        super.serialize(builder);
        builder.put("blockMaterial", this.material.name());
        return builder;
    }
    
    @Override
    int applyHash() {
        int hash;
        final int original = hash = super.applyHash();
        hash = 61 * hash + this.blockEntityTag.hashCode();
        hash = 61 * hash + this.components.hashCode();
        return (original != hash) ? (CraftMetaBlockState.class.hashCode() ^ hash) : hash;
    }
    
    public boolean equalsCommon(final CraftMetaItem meta) {
        if (!super.equalsCommon(meta)) {
            return false;
        }
        if (meta instanceof final CraftMetaBlockState other) {
            return Objects.equals(this.blockEntityTag, other.blockEntityTag) && Objects.equals(this.components, other.components);
        }
        return true;
    }
    
    boolean isBlockStateEmpty() {
        return this.blockEntityTag == null;
    }
    
    @Override
    boolean notUncommon(final CraftMetaItem meta) {
        return super.notUncommon(meta) && (meta instanceof CraftMetaBlockState || (this.blockEntityTag.isEmpty() && this.components.isEmpty()));
    }
    
    @Override
    boolean isEmpty() {
        return super.isEmpty() && this.blockEntityTag.isEmpty() && this.components.isEmpty();
    }
    
    @Override
    public CraftMetaBlockState clone() {
        final CraftMetaBlockState meta = (CraftMetaBlockState)super.clone();
        meta.blockEntityTag = this.blockEntityTag;
        meta.components = this.components;
        return meta;
    }
    
    @Override
    public boolean hasBlockState() {
        return !this.blockEntityTag.isEmpty() || !this.components.isEmpty();
    }
    
    @Override
    public void clearBlockState() {
        this.blockEntityTag = CraftMetaBlockState.EMPTY_TAG;
        this.components = DataComponentMap.EMPTY;
    }
    
    @Override
    public CraftBlockEntityState<?> getBlockState() {
        BlockPos pos = BlockPos.ZERO;
        final Material stateMaterial = this.materialForBlockEntityType();
        if (!this.blockEntityTag.isEmpty()) {
            pos = BlockEntity.getPosFromTag(null, this.blockEntityTag);
        }
        final BlockEntityType<?> type = Objects.requireNonNull(CraftBlockStates.getBlockEntityType(stateMaterial));
        final net.minecraft.world.level.block.state.BlockState nmsBlockState = ((CraftBlockData)this.getBlockData(stateMaterial)).getState();
        final BlockEntity blockEntity = Objects.requireNonNull(type.create(pos, nmsBlockState));
        if (!this.blockEntityTag.isEmpty()) {
            TypedEntityData.decodeBlockEntity(this.blockEntityTag).loadInto(blockEntity, CraftRegistry.getMinecraftRegistry());
        }
        final PatchedDataComponentMap patchedMap = new PatchedDataComponentMap(nmsBlockState.getBlock().asItem().components());
        patchedMap.setAll(this.components);
        final Applicator applicator = new Applicator(this) {};
        super.applyToItem(applicator);
        patchedMap.applyPatch(applicator.build());
        blockEntity.applyComponents(nmsBlockState.getBlock().asItem().components(), patchedMap.asPatch());
        return (CraftBlockEntityState)CraftBlockStates.getBlockState(null, pos, nmsBlockState, blockEntity);
    }
    
    private static CraftBlockEntityState<?> getBlockState(final Material material, final CompoundTag blockEntityTag) {
        BlockPos pos = BlockPos.ZERO;
        final Material stateMaterial = (material != Material.SHIELD) ? material : shieldToBannerHack(blockEntityTag);
        if (blockEntityTag != null) {
            if (material == Material.SHIELD) {
                blockEntityTag.putString("id", "minecraft:banner");
            }
            else if (material == Material.BEE_NEST || material == Material.BEEHIVE) {
                blockEntityTag.putString("id", "minecraft:beehive");
            }
            else if (CraftMetaBlockState.SHULKER_BOX_MATERIALS.contains(material)) {
                blockEntityTag.putString("id", "minecraft:shulker_box");
            }
            pos = BlockEntity.getPosFromTag(null, blockEntityTag);
        }
        return (CraftBlockEntityState)CraftBlockStates.getBlockState(CraftRegistry.getMinecraftRegistry(), pos, stateMaterial, blockEntityTag);
    }
    
    @Override
    public void setBlockState(final BlockState blockState) {
        Preconditions.checkArgument(blockState != null, (Object)"blockState must not be null");
        final Material stateMaterial = (this.material != Material.SHIELD) ? this.material : shieldToBannerHack(null);
        final Class<?> blockStateType = CraftBlockStates.getBlockStateType(stateMaterial);
        Preconditions.checkArgument(blockStateType == blockState.getClass() && blockState instanceof CraftBlockEntityState, "Invalid blockState for %s", this.material);
        final CraftBlockEntityState<?> craftBlockState = (CraftBlockEntityState<?>)blockState;
        final CompoundTag data = craftBlockState.getSnapshotCustomNbtOnly();
        final PatchedDataComponentMap patchedMap = new PatchedDataComponentMap(craftBlockState.getHandle().getBlock().asItem().components());
        final DataComponentMap map = craftBlockState.collectComponents();
        patchedMap.setAll(map);
        if (!data.isEmpty()) {
            patchedMap.set(CraftMetaBlockState.BLOCK_ENTITY_TAG.TYPE, TypedEntityData.decodeBlockEntity(data));
        }
        final DataComponentPatch patch = patchedMap.asPatch();
        this.updateFromPatch(patch, null);
        this.blockEntityTag = CraftMetaBlockState.EMPTY_TAG;
        this.components = DataComponentMap.EMPTY;
        this.updateBlockState(patch);
    }
    
    private static Material shieldToBannerHack(final CompoundTag tag) {
        if (tag != null) {
            final Optional<String> baseColor = tag.getCompound("components").flatMap(components -> components.getString("minecraft:base_color"));
            if (baseColor.isPresent()) {
                final org.bukkit.DyeColor color = org.bukkit.DyeColor.getByWoolData((byte)DyeColor.byName(baseColor.get(), DyeColor.WHITE).getId());
                return CraftMetaShield.shieldToBannerHack(color);
            }
        }
        return Material.WHITE_BANNER;
    }
    
    static {
        SHULKER_BOX_MATERIALS = Sets.newHashSet(Material.SHULKER_BOX, Material.WHITE_SHULKER_BOX, Material.ORANGE_SHULKER_BOX, Material.MAGENTA_SHULKER_BOX, Material.LIGHT_BLUE_SHULKER_BOX, Material.YELLOW_SHULKER_BOX, Material.LIME_SHULKER_BOX, Material.PINK_SHULKER_BOX, Material.GRAY_SHULKER_BOX, Material.LIGHT_GRAY_SHULKER_BOX, Material.CYAN_SHULKER_BOX, Material.PURPLE_SHULKER_BOX, Material.BLUE_SHULKER_BOX, Material.BROWN_SHULKER_BOX, Material.GREEN_SHULKER_BOX, Material.RED_SHULKER_BOX, Material.BLACK_SHULKER_BOX);
        BLOCK_ENTITY_TAG = new ItemMetaKeyType<TypedEntityData<BlockEntityType<?>>>(DataComponents.BLOCK_ENTITY_DATA, "BlockEntityTag");
        BLOCK_ENTITY_TAG_CUSTOM_DATA = new ItemMetaKey("block-entity-tag");
        BLOCK_ENTITY_COMPONENTS = new ItemMetaKey("block-entity-components");
        EMPTY_TAG = new CompoundTag();
    }
}
