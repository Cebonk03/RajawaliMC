// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.entity.decoration.painting;

import net.minecraft.network.syncher.SyncedDataHolder;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.world.item.ItemStack;
import net.minecraft.network.protocol.game.ClientboundAddEntityPacket;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.Packet;
import net.minecraft.server.level.ServerEntity;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.item.Items;
import net.minecraft.world.entity.player.Player;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.level.gamerules.GameRules;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.core.Vec3i;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import java.util.List;
import net.minecraft.util.Util;
import java.util.function.ToIntFunction;
import java.util.function.Consumer;
import java.util.Objects;
import net.minecraft.tags.PaintingVariantTags;
import java.util.ArrayList;
import java.util.Optional;
import net.minecraft.core.Direction;
import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponentGetter;
import net.minecraft.world.entity.Entity;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.entity.variant.VariantUtils;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.world.level.Level;
import net.minecraft.world.entity.EntityType;
import net.minecraft.core.Holder;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.world.entity.decoration.HangingEntity;

public class Painting extends HangingEntity
{
    public static final EntityDataAccessor<Holder<PaintingVariant>> DATA_PAINTING_VARIANT_ID;
    public static final float DEPTH = 0.0625f;
    
    public Painting(final EntityType<? extends Painting> type, final Level level) {
        super(type, level);
    }
    
    @Override
    protected void defineSynchedData(final SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(Painting.DATA_PAINTING_VARIANT_ID, VariantUtils.getAny(this.registryAccess(), (ResourceKey<? extends Registry<PaintingVariant>>)Registries.PAINTING_VARIANT));
    }
    
    @Override
    public void onSyncedDataUpdated(final EntityDataAccessor<?> key) {
        super.onSyncedDataUpdated(key);
        if (Painting.DATA_PAINTING_VARIANT_ID.equals(key)) {
            this.recalculateBoundingBox();
        }
    }
    
    public void setVariant(final Holder<PaintingVariant> variant) {
        super.entityData.set(Painting.DATA_PAINTING_VARIANT_ID, variant);
    }
    
    public Holder<PaintingVariant> getVariant() {
        return super.entityData.get(Painting.DATA_PAINTING_VARIANT_ID);
    }
    
    @Override
    public <T> T get(final DataComponentType<? extends T> component) {
        return (component == DataComponents.PAINTING_VARIANT) ? Entity.castComponentValue((DataComponentType<T>)component, this.getVariant()) : super.get(component);
    }
    
    @Override
    protected void applyImplicitComponents(final DataComponentGetter componentGetter) {
        this.applyImplicitComponentIfPresent(componentGetter, DataComponents.PAINTING_VARIANT);
        super.applyImplicitComponents(componentGetter);
    }
    
    @Override
    protected <T> boolean applyImplicitComponent(final DataComponentType<T> component, final T value) {
        if (component == DataComponents.PAINTING_VARIANT) {
            this.setVariant(Entity.castComponentValue(DataComponents.PAINTING_VARIANT, value));
            return true;
        }
        return super.applyImplicitComponent(component, value);
    }
    
    public static Optional<Painting> create(final Level level, final BlockPos pos, final Direction direction) {
        final Painting painting = new Painting(level, pos);
        final List<Holder<PaintingVariant>> list = new ArrayList<Holder<PaintingVariant>>();
        final Iterable<Holder<PaintingVariant>> tagOrEmpty = level.registryAccess().lookupOrThrow((ResourceKey<? extends Registry<? extends PaintingVariant>>)Registries.PAINTING_VARIANT).getTagOrEmpty(PaintingVariantTags.PLACEABLE);
        final List<Holder<PaintingVariant>> obj = list;
        Objects.requireNonNull((ArrayList)obj);
        tagOrEmpty.forEach(obj::add);
        if (list.isEmpty()) {
            return Optional.empty();
        }
        painting.setDirection(direction);
        list.removeIf(holder -> {
            painting.setVariant(holder);
            return !painting.survives();
        });
        if (list.isEmpty()) {
            return Optional.empty();
        }
        final int i = list.stream().mapToInt((ToIntFunction<? super Object>)Painting::variantArea).max().orElse(0);
        list.removeIf(holder -> variantArea(holder) < i);
        final Optional<Holder<PaintingVariant>> randomSafe = Util.getRandomSafe(list, painting.random);
        if (randomSafe.isEmpty()) {
            return Optional.empty();
        }
        painting.setVariant(randomSafe.get());
        painting.setDirection(direction);
        return Optional.of(painting);
    }
    
    private static int variantArea(final Holder<PaintingVariant> variant) {
        return variant.value().area();
    }
    
    private Painting(final Level level, final BlockPos pos) {
        super(EntityType.PAINTING, level, pos);
    }
    
    public Painting(final Level level, final BlockPos pos, final Direction direction, final Holder<PaintingVariant> variant) {
        this(level, pos);
        this.setVariant(variant);
        this.setDirection(direction);
    }
    
    @Override
    protected void addAdditionalSaveData(final ValueOutput output) {
        output.store("facing", Direction.LEGACY_ID_CODEC_2D, this.getDirection());
        super.addAdditionalSaveData(output);
        VariantUtils.writeVariant(output, this.getVariant());
    }
    
    @Override
    protected void readAdditionalSaveData(final ValueInput input) {
        final Direction direction = input.read("facing", Direction.LEGACY_ID_CODEC_2D).orElse(Direction.SOUTH);
        super.readAdditionalSaveData(input);
        this.setDirection(direction);
        VariantUtils.readVariant(input, (ResourceKey<? extends Registry<Object>>)Registries.PAINTING_VARIANT).ifPresent(this::setVariant);
    }
    
    @Override
    protected AABB calculateBoundingBox(final BlockPos pos, final Direction direction) {
        final PaintingVariant variant = this.getVariant().value();
        return calculateBoundingBoxStatic(pos, direction, variant.width(), variant.height());
    }
    
    public static AABB calculateBoundingBoxStatic(final BlockPos pos, final Direction direction, final int width, final int height) {
        final float f = 0.46875f;
        final Vec3 vec3 = Vec3.atCenterOf(pos).relative(direction, -0.46875);
        final double d = offsetForPaintingSize(width);
        final double d2 = offsetForPaintingSize(height);
        final Direction counterClockWise = direction.getCounterClockWise();
        final Vec3 vec4 = vec3.relative(counterClockWise, d).relative(Direction.UP, d2);
        final Direction.Axis axis = direction.getAxis();
        final double d3 = (axis == Direction.Axis.X) ? 0.0625 : width;
        final double d4 = height;
        final double d5 = (axis == Direction.Axis.Z) ? 0.0625 : width;
        return AABB.ofSize(vec4, d3, d4, d5);
    }
    
    private static double offsetForPaintingSize(final int size) {
        return (size % 2 == 0) ? 0.5 : 0.0;
    }
    
    @Override
    public void dropItem(final ServerLevel level, final Entity entity) {
        if (level.getGameRules().get(GameRules.ENTITY_DROPS)) {
            this.playSound(SoundEvents.PAINTING_BREAK, 1.0f, 1.0f);
            if (entity instanceof final Player player) {
                if (player.hasInfiniteMaterials()) {
                    return;
                }
            }
            this.spawnAtLocation(level, Items.PAINTING);
        }
    }
    
    @Override
    public void playPlacementSound() {
        this.playSound(SoundEvents.PAINTING_PLACE, 1.0f, 1.0f);
    }
    
    @Override
    public void snapTo(final double x, final double y, final double z, final float yRot, final float xRot) {
        this.setPos(x, y, z);
    }
    
    @Override
    public Vec3 trackingPosition() {
        return Vec3.atLowerCornerOf(super.pos);
    }
    
    @Override
    public Packet<ClientGamePacketListener> getAddEntityPacket(final ServerEntity entity) {
        return new ClientboundAddEntityPacket(this, this.getDirection().get3DDataValue(), this.getPos());
    }
    
    @Override
    public void recreateFromPacket(final ClientboundAddEntityPacket packet) {
        super.recreateFromPacket(packet);
        this.setDirection(Direction.from3DDataValue(packet.getData()));
    }
    
    @Override
    public ItemStack getPickResult() {
        return new ItemStack(Items.PAINTING);
    }
    
    static {
        DATA_PAINTING_VARIANT_ID = SynchedEntityData.defineId(Painting.class, EntityDataSerializers.PAINTING_VARIANT);
    }
}
