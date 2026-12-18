// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.entity;

import net.minecraft.util.FormattedCharSequence;
import java.util.List;
import net.minecraft.commands.CommandSourceStack;
import java.util.Optional;
import net.minecraft.network.chat.ComponentUtils;
import net.minecraft.server.permissions.PermissionSet;
import net.minecraft.server.permissions.LevelBasedPermissionSet;
import net.minecraft.network.chat.ComponentSerialization;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.util.ARGB;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.util.ByIdMap;
import java.util.function.IntFunction;
import com.mojang.serialization.Codec;
import net.minecraft.util.StringRepresentable;
import net.minecraft.network.syncher.SyncedDataHolder;
import net.minecraft.network.syncher.EntityDataSerializers;
import com.mojang.logging.LogUtils;
import net.minecraft.world.level.material.PushReaction;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.util.Brightness;
import net.minecraft.util.Mth;
import net.minecraft.world.level.storage.ValueInput;
import org.joml.Quaternionf;
import org.joml.Vector3f;
import com.mojang.math.Transformation;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import it.unimi.dsi.fastutil.ints.IntSet;
import org.joml.Quaternionfc;
import org.joml.Vector3fc;
import net.minecraft.network.syncher.EntityDataAccessor;
import org.slf4j.Logger;

public abstract class Display extends Entity
{
    static final Logger LOGGER;
    public static final int NO_BRIGHTNESS_OVERRIDE = -1;
    public static final EntityDataAccessor<Integer> DATA_TRANSFORMATION_INTERPOLATION_START_DELTA_TICKS_ID;
    public static final EntityDataAccessor<Integer> DATA_TRANSFORMATION_INTERPOLATION_DURATION_ID;
    public static final EntityDataAccessor<Integer> DATA_POS_ROT_INTERPOLATION_DURATION_ID;
    public static final EntityDataAccessor<Vector3fc> DATA_TRANSLATION_ID;
    public static final EntityDataAccessor<Vector3fc> DATA_SCALE_ID;
    public static final EntityDataAccessor<Quaternionfc> DATA_LEFT_ROTATION_ID;
    public static final EntityDataAccessor<Quaternionfc> DATA_RIGHT_ROTATION_ID;
    public static final EntityDataAccessor<Byte> DATA_BILLBOARD_RENDER_CONSTRAINTS_ID;
    public static final EntityDataAccessor<Integer> DATA_BRIGHTNESS_OVERRIDE_ID;
    public static final EntityDataAccessor<Float> DATA_VIEW_RANGE_ID;
    public static final EntityDataAccessor<Float> DATA_SHADOW_RADIUS_ID;
    public static final EntityDataAccessor<Float> DATA_SHADOW_STRENGTH_ID;
    public static final EntityDataAccessor<Float> DATA_WIDTH_ID;
    public static final EntityDataAccessor<Float> DATA_HEIGHT_ID;
    public static final EntityDataAccessor<Integer> DATA_GLOW_COLOR_OVERRIDE_ID;
    private static final IntSet RENDER_STATE_IDS;
    private static final int INITIAL_TRANSFORMATION_INTERPOLATION_DURATION = 0;
    private static final int INITIAL_TRANSFORMATION_START_INTERPOLATION = 0;
    private static final int INITIAL_POS_ROT_INTERPOLATION_DURATION = 0;
    private static final float INITIAL_SHADOW_RADIUS = 0.0f;
    private static final float INITIAL_SHADOW_STRENGTH = 1.0f;
    private static final float INITIAL_VIEW_RANGE = 1.0f;
    private static final float INITIAL_WIDTH = 0.0f;
    private static final float INITIAL_HEIGHT = 0.0f;
    private static final int NO_GLOW_COLOR_OVERRIDE = -1;
    public static final String TAG_POS_ROT_INTERPOLATION_DURATION = "teleport_duration";
    public static final String TAG_TRANSFORMATION_INTERPOLATION_DURATION = "interpolation_duration";
    public static final String TAG_TRANSFORMATION_START_INTERPOLATION = "start_interpolation";
    public static final String TAG_TRANSFORMATION = "transformation";
    public static final String TAG_BILLBOARD = "billboard";
    public static final String TAG_BRIGHTNESS = "brightness";
    public static final String TAG_VIEW_RANGE = "view_range";
    public static final String TAG_SHADOW_RADIUS = "shadow_radius";
    public static final String TAG_SHADOW_STRENGTH = "shadow_strength";
    public static final String TAG_WIDTH = "width";
    public static final String TAG_HEIGHT = "height";
    public static final String TAG_GLOW_COLOR_OVERRIDE = "glow_color_override";
    private long interpolationStartClientTick;
    private int interpolationDuration;
    private float lastProgress;
    private AABB cullingBoundingBox;
    private boolean noCulling;
    protected boolean updateRenderState;
    private boolean updateStartTick;
    private boolean updateInterpolationDuration;
    private RenderState renderState;
    private final InterpolationHandler interpolation;
    
    public Display(final EntityType<?> type, final Level level) {
        super(type, level);
        this.interpolationStartClientTick = -2147483648L;
        this.noCulling = true;
        this.interpolation = new InterpolationHandler(this, 0);
        super.noPhysics = true;
        this.cullingBoundingBox = this.getBoundingBox();
    }
    
    @Override
    public void onSyncedDataUpdated(final EntityDataAccessor<?> key) {
        super.onSyncedDataUpdated(key);
        if (Display.DATA_HEIGHT_ID.equals(key) || Display.DATA_WIDTH_ID.equals(key)) {
            this.updateCulling();
        }
        if (Display.DATA_TRANSFORMATION_INTERPOLATION_START_DELTA_TICKS_ID.equals(key)) {
            this.updateStartTick = true;
        }
        if (Display.DATA_POS_ROT_INTERPOLATION_DURATION_ID.equals(key)) {
            this.interpolation.setInterpolationLength(this.getPosRotInterpolationDuration());
        }
        if (Display.DATA_TRANSFORMATION_INTERPOLATION_DURATION_ID.equals(key)) {
            this.updateInterpolationDuration = true;
        }
        if (Display.RENDER_STATE_IDS.contains(key.id())) {
            this.updateRenderState = true;
        }
    }
    
    @Override
    public final boolean hurtServer(final ServerLevel level, final DamageSource damageSource, final float amount) {
        return false;
    }
    
    public static Transformation createTransformation(final SynchedEntityData synchedEntityData) {
        final Vector3fc vector3fc = synchedEntityData.get(Display.DATA_TRANSLATION_ID);
        final Quaternionfc quaternionfc = synchedEntityData.get(Display.DATA_LEFT_ROTATION_ID);
        final Vector3fc vector3fc2 = synchedEntityData.get(Display.DATA_SCALE_ID);
        final Quaternionfc quaternionfc2 = synchedEntityData.get(Display.DATA_RIGHT_ROTATION_ID);
        return new Transformation(vector3fc, quaternionfc, vector3fc2, quaternionfc2);
    }
    
    @Override
    public void tick() {
        final Entity vehicle = this.getVehicle();
        if (vehicle != null && vehicle.isRemoved()) {
            this.stopRiding();
        }
        if (this.level().isClientSide()) {
            if (this.updateStartTick) {
                this.updateStartTick = false;
                final int transformationInterpolationDelay = this.getTransformationInterpolationDelay();
                this.interpolationStartClientTick = super.tickCount + transformationInterpolationDelay;
            }
            if (this.updateInterpolationDuration) {
                this.updateInterpolationDuration = false;
                this.interpolationDuration = this.getTransformationInterpolationDuration();
            }
            if (this.updateRenderState) {
                this.updateRenderState = false;
                final boolean flag = this.interpolationDuration != 0;
                if (flag && this.renderState != null) {
                    this.renderState = this.createInterpolatedRenderState(this.renderState, this.lastProgress);
                }
                else {
                    this.renderState = this.createFreshRenderState();
                }
                this.updateRenderSubState(flag, this.lastProgress);
            }
            this.interpolation.interpolate();
        }
    }
    
    @Override
    public InterpolationHandler getInterpolation() {
        return this.interpolation;
    }
    
    protected abstract void updateRenderSubState(final boolean p0, final float p1);
    
    @Override
    protected void defineSynchedData(final SynchedEntityData.Builder builder) {
        builder.define(Display.DATA_POS_ROT_INTERPOLATION_DURATION_ID, 0);
        builder.define(Display.DATA_TRANSFORMATION_INTERPOLATION_START_DELTA_TICKS_ID, 0);
        builder.define(Display.DATA_TRANSFORMATION_INTERPOLATION_DURATION_ID, 0);
        builder.define((EntityDataAccessor<Vector3f>)Display.DATA_TRANSLATION_ID, new Vector3f());
        builder.define((EntityDataAccessor<Vector3f>)Display.DATA_SCALE_ID, new Vector3f(1.0f, 1.0f, 1.0f));
        builder.define((EntityDataAccessor<Quaternionf>)Display.DATA_RIGHT_ROTATION_ID, new Quaternionf());
        builder.define((EntityDataAccessor<Quaternionf>)Display.DATA_LEFT_ROTATION_ID, new Quaternionf());
        builder.define(Display.DATA_BILLBOARD_RENDER_CONSTRAINTS_ID, BillboardConstraints.FIXED.getId());
        builder.define(Display.DATA_BRIGHTNESS_OVERRIDE_ID, -1);
        builder.define(Display.DATA_VIEW_RANGE_ID, 1.0f);
        builder.define(Display.DATA_SHADOW_RADIUS_ID, 0.0f);
        builder.define(Display.DATA_SHADOW_STRENGTH_ID, 1.0f);
        builder.define(Display.DATA_WIDTH_ID, 0.0f);
        builder.define(Display.DATA_HEIGHT_ID, 0.0f);
        builder.define(Display.DATA_GLOW_COLOR_OVERRIDE_ID, -1);
    }
    
    @Override
    protected void readAdditionalSaveData(final ValueInput input) {
        this.setTransformation(input.read("transformation", Transformation.EXTENDED_CODEC).orElse(Transformation.identity()));
        this.setTransformationInterpolationDuration(input.getIntOr("interpolation_duration", 0));
        this.setTransformationInterpolationDelay(input.getIntOr("start_interpolation", 0));
        final int intOr = input.getIntOr("teleport_duration", 0);
        this.setPosRotInterpolationDuration(Mth.clamp(intOr, 0, 59));
        this.setBillboardConstraints(input.read("billboard", BillboardConstraints.CODEC).orElse(BillboardConstraints.FIXED));
        this.setViewRange(input.getFloatOr("view_range", 1.0f));
        this.setShadowRadius(input.getFloatOr("shadow_radius", 0.0f));
        this.setShadowStrength(input.getFloatOr("shadow_strength", 1.0f));
        this.setWidth(input.getFloatOr("width", 0.0f));
        this.setHeight(input.getFloatOr("height", 0.0f));
        this.setGlowColorOverride(input.getIntOr("glow_color_override", -1));
        this.setBrightnessOverride(input.read("brightness", Brightness.CODEC).orElse(null));
    }
    
    public void setTransformation(final Transformation transformation) {
        super.entityData.set(Display.DATA_TRANSLATION_ID, transformation.getTranslation());
        super.entityData.set(Display.DATA_LEFT_ROTATION_ID, transformation.getLeftRotation());
        super.entityData.set(Display.DATA_SCALE_ID, transformation.getScale());
        super.entityData.set(Display.DATA_RIGHT_ROTATION_ID, transformation.getRightRotation());
    }
    
    @Override
    protected void addAdditionalSaveData(final ValueOutput output) {
        output.store("transformation", Transformation.EXTENDED_CODEC, createTransformation(super.entityData));
        output.store("billboard", BillboardConstraints.CODEC, this.getBillboardConstraints());
        output.putInt("interpolation_duration", this.getTransformationInterpolationDuration());
        output.putInt("teleport_duration", this.getPosRotInterpolationDuration());
        output.putFloat("view_range", this.getViewRange());
        output.putFloat("shadow_radius", this.getShadowRadius());
        output.putFloat("shadow_strength", this.getShadowStrength());
        output.putFloat("width", this.getWidth());
        output.putFloat("height", this.getHeight());
        output.putInt("glow_color_override", this.getGlowColorOverride());
        output.storeNullable("brightness", Brightness.CODEC, this.getBrightnessOverride());
    }
    
    public AABB getBoundingBoxForCulling() {
        return this.cullingBoundingBox;
    }
    
    public boolean affectedByCulling() {
        return !this.noCulling;
    }
    
    @Override
    public PushReaction getPistonPushReaction() {
        return PushReaction.IGNORE;
    }
    
    @Override
    public boolean isIgnoringBlockTriggers() {
        return true;
    }
    
    public RenderState renderState() {
        return this.renderState;
    }
    
    public void setTransformationInterpolationDuration(final int transformationInterpolationDuration) {
        super.entityData.set(Display.DATA_TRANSFORMATION_INTERPOLATION_DURATION_ID, transformationInterpolationDuration);
    }
    
    public int getTransformationInterpolationDuration() {
        return super.entityData.get(Display.DATA_TRANSFORMATION_INTERPOLATION_DURATION_ID);
    }
    
    public void setTransformationInterpolationDelay(final int transformationInterpolationDelay) {
        super.entityData.set(Display.DATA_TRANSFORMATION_INTERPOLATION_START_DELTA_TICKS_ID, transformationInterpolationDelay, true);
    }
    
    public int getTransformationInterpolationDelay() {
        return super.entityData.get(Display.DATA_TRANSFORMATION_INTERPOLATION_START_DELTA_TICKS_ID);
    }
    
    private void setPosRotInterpolationDuration(final int posRotInterpolationDuration) {
        super.entityData.set(Display.DATA_POS_ROT_INTERPOLATION_DURATION_ID, posRotInterpolationDuration);
    }
    
    private int getPosRotInterpolationDuration() {
        return super.entityData.get(Display.DATA_POS_ROT_INTERPOLATION_DURATION_ID);
    }
    
    public void setBillboardConstraints(final BillboardConstraints billboardConstraints) {
        super.entityData.set(Display.DATA_BILLBOARD_RENDER_CONSTRAINTS_ID, billboardConstraints.getId());
    }
    
    public BillboardConstraints getBillboardConstraints() {
        return BillboardConstraints.BY_ID.apply(super.entityData.get(Display.DATA_BILLBOARD_RENDER_CONSTRAINTS_ID));
    }
    
    public void setBrightnessOverride(final Brightness brightnessOverride) {
        super.entityData.set(Display.DATA_BRIGHTNESS_OVERRIDE_ID, (brightnessOverride != null) ? brightnessOverride.pack() : -1);
    }
    
    public Brightness getBrightnessOverride() {
        final int i = super.entityData.get(Display.DATA_BRIGHTNESS_OVERRIDE_ID);
        return (i != -1) ? Brightness.unpack(i) : null;
    }
    
    private int getPackedBrightnessOverride() {
        return super.entityData.get(Display.DATA_BRIGHTNESS_OVERRIDE_ID);
    }
    
    public void setViewRange(final float viewRange) {
        super.entityData.set(Display.DATA_VIEW_RANGE_ID, viewRange);
    }
    
    public float getViewRange() {
        return super.entityData.get(Display.DATA_VIEW_RANGE_ID);
    }
    
    public void setShadowRadius(final float shadowRadius) {
        super.entityData.set(Display.DATA_SHADOW_RADIUS_ID, shadowRadius);
    }
    
    public float getShadowRadius() {
        return super.entityData.get(Display.DATA_SHADOW_RADIUS_ID);
    }
    
    public void setShadowStrength(final float shadowStrength) {
        super.entityData.set(Display.DATA_SHADOW_STRENGTH_ID, shadowStrength);
    }
    
    public float getShadowStrength() {
        return super.entityData.get(Display.DATA_SHADOW_STRENGTH_ID);
    }
    
    public void setWidth(final float width) {
        super.entityData.set(Display.DATA_WIDTH_ID, width);
    }
    
    public float getWidth() {
        return super.entityData.get(Display.DATA_WIDTH_ID);
    }
    
    public void setHeight(final float height) {
        super.entityData.set(Display.DATA_HEIGHT_ID, height);
    }
    
    public int getGlowColorOverride() {
        return super.entityData.get(Display.DATA_GLOW_COLOR_OVERRIDE_ID);
    }
    
    public void setGlowColorOverride(final int glowColorOverride) {
        super.entityData.set(Display.DATA_GLOW_COLOR_OVERRIDE_ID, glowColorOverride);
    }
    
    public float calculateInterpolationProgress(final float partialTick) {
        final int i = this.interpolationDuration;
        if (i <= 0) {
            return 1.0f;
        }
        final float f = (float)(super.tickCount - this.interpolationStartClientTick);
        final float f2 = f + partialTick;
        final float f3 = Mth.clamp(Mth.inverseLerp(f2, 0.0f, (float)i), 0.0f, 1.0f);
        return this.lastProgress = f3;
    }
    
    public float getHeight() {
        return super.entityData.get(Display.DATA_HEIGHT_ID);
    }
    
    @Override
    public void setPos(final double x, final double y, final double z) {
        super.setPos(x, y, z);
        this.updateCulling();
    }
    
    private void updateCulling() {
        final float width = this.getWidth();
        final float height = this.getHeight();
        this.noCulling = (width == 0.0f || height == 0.0f);
        final float f = width / 2.0f;
        final double x = this.getX();
        final double y = this.getY();
        final double z = this.getZ();
        this.cullingBoundingBox = new AABB(x - f, y, z - f, x + f, y + height, z + f);
    }
    
    @Override
    public boolean shouldRenderAtSqrDistance(final double distance) {
        return distance < Mth.square(this.getViewRange() * 64.0 * getViewScale());
    }
    
    @Override
    public int getTeamColor() {
        final int glowColorOverride = this.getGlowColorOverride();
        return (glowColorOverride != -1) ? glowColorOverride : super.getTeamColor();
    }
    
    private RenderState createFreshRenderState() {
        return new RenderState(GenericInterpolator.constant(createTransformation(super.entityData)), this.getBillboardConstraints(), this.getPackedBrightnessOverride(), FloatInterpolator.constant(this.getShadowRadius()), FloatInterpolator.constant(this.getShadowStrength()), this.getGlowColorOverride());
    }
    
    private RenderState createInterpolatedRenderState(final RenderState renderState, final float partialTick) {
        final Transformation transformation = renderState.transformation.get(partialTick);
        final float f = renderState.shadowRadius.get(partialTick);
        final float f2 = renderState.shadowStrength.get(partialTick);
        return new RenderState(new TransformationInterpolator(transformation, createTransformation(super.entityData)), this.getBillboardConstraints(), this.getPackedBrightnessOverride(), new LinearFloatInterpolator(f, this.getShadowRadius()), new LinearFloatInterpolator(f2, this.getShadowStrength()), this.getGlowColorOverride());
    }
    
    static {
        LOGGER = LogUtils.getLogger();
        DATA_TRANSFORMATION_INTERPOLATION_START_DELTA_TICKS_ID = SynchedEntityData.defineId(Display.class, EntityDataSerializers.INT);
        DATA_TRANSFORMATION_INTERPOLATION_DURATION_ID = SynchedEntityData.defineId(Display.class, EntityDataSerializers.INT);
        DATA_POS_ROT_INTERPOLATION_DURATION_ID = SynchedEntityData.defineId(Display.class, EntityDataSerializers.INT);
        DATA_TRANSLATION_ID = SynchedEntityData.defineId(Display.class, EntityDataSerializers.VECTOR3);
        DATA_SCALE_ID = SynchedEntityData.defineId(Display.class, EntityDataSerializers.VECTOR3);
        DATA_LEFT_ROTATION_ID = SynchedEntityData.defineId(Display.class, EntityDataSerializers.QUATERNION);
        DATA_RIGHT_ROTATION_ID = SynchedEntityData.defineId(Display.class, EntityDataSerializers.QUATERNION);
        DATA_BILLBOARD_RENDER_CONSTRAINTS_ID = SynchedEntityData.defineId(Display.class, EntityDataSerializers.BYTE);
        DATA_BRIGHTNESS_OVERRIDE_ID = SynchedEntityData.defineId(Display.class, EntityDataSerializers.INT);
        DATA_VIEW_RANGE_ID = SynchedEntityData.defineId(Display.class, EntityDataSerializers.FLOAT);
        DATA_SHADOW_RADIUS_ID = SynchedEntityData.defineId(Display.class, EntityDataSerializers.FLOAT);
        DATA_SHADOW_STRENGTH_ID = SynchedEntityData.defineId(Display.class, EntityDataSerializers.FLOAT);
        DATA_WIDTH_ID = SynchedEntityData.defineId(Display.class, EntityDataSerializers.FLOAT);
        DATA_HEIGHT_ID = SynchedEntityData.defineId(Display.class, EntityDataSerializers.FLOAT);
        DATA_GLOW_COLOR_OVERRIDE_ID = SynchedEntityData.defineId(Display.class, EntityDataSerializers.INT);
        RENDER_STATE_IDS = IntSet.of(new int[] { Display.DATA_TRANSLATION_ID.id(), Display.DATA_SCALE_ID.id(), Display.DATA_LEFT_ROTATION_ID.id(), Display.DATA_RIGHT_ROTATION_ID.id(), Display.DATA_BILLBOARD_RENDER_CONSTRAINTS_ID.id(), Display.DATA_BRIGHTNESS_OVERRIDE_ID.id(), Display.DATA_SHADOW_RADIUS_ID.id(), Display.DATA_SHADOW_STRENGTH_ID.id() });
    }
    
    public enum BillboardConstraints implements StringRepresentable
    {
        FIXED((byte)0, "fixed"), 
        VERTICAL((byte)1, "vertical"), 
        HORIZONTAL((byte)2, "horizontal"), 
        CENTER((byte)3, "center");
        
        public static final Codec<BillboardConstraints> CODEC;
        public static final IntFunction<BillboardConstraints> BY_ID;
        private final byte id;
        private final String name;
        
        private BillboardConstraints(final byte id, final String name) {
            this.name = name;
            this.id = id;
        }
        
        @Override
        public String getSerializedName() {
            return this.name;
        }
        
        byte getId() {
            return this.id;
        }
        
        static {
            CODEC = StringRepresentable.fromEnum(BillboardConstraints::values);
            BY_ID = ByIdMap.continuous(BillboardConstraints::getId, values(), ByIdMap.OutOfBoundsStrategy.ZERO);
        }
    }
    
    public static class BlockDisplay extends Display
    {
        public static final String TAG_BLOCK_STATE = "block_state";
        public static final EntityDataAccessor<BlockState> DATA_BLOCK_STATE_ID;
        private BlockRenderState blockRenderState;
        
        public BlockDisplay(final EntityType<?> type, final Level level) {
            super(type, level);
        }
        
        @Override
        protected void defineSynchedData(final SynchedEntityData.Builder builder) {
            super.defineSynchedData(builder);
            builder.define(BlockDisplay.DATA_BLOCK_STATE_ID, Blocks.AIR.defaultBlockState());
        }
        
        @Override
        public void onSyncedDataUpdated(final EntityDataAccessor<?> key) {
            super.onSyncedDataUpdated(key);
            if (key.equals(BlockDisplay.DATA_BLOCK_STATE_ID)) {
                super.updateRenderState = true;
            }
        }
        
        public BlockState getBlockState() {
            return super.entityData.get(BlockDisplay.DATA_BLOCK_STATE_ID);
        }
        
        public void setBlockState(final BlockState state) {
            super.entityData.set(BlockDisplay.DATA_BLOCK_STATE_ID, state);
        }
        
        @Override
        protected void readAdditionalSaveData(final ValueInput input) {
            super.readAdditionalSaveData(input);
            this.setBlockState(input.read("block_state", BlockState.CODEC).orElse(Blocks.AIR.defaultBlockState()));
        }
        
        @Override
        protected void addAdditionalSaveData(final ValueOutput output) {
            super.addAdditionalSaveData(output);
            output.store("block_state", BlockState.CODEC, this.getBlockState());
        }
        
        public BlockRenderState blockRenderState() {
            return this.blockRenderState;
        }
        
        @Override
        protected void updateRenderSubState(final boolean interpolate, final float partialTick) {
            this.blockRenderState = new BlockRenderState(this.getBlockState());
        }
        
        static {
            DATA_BLOCK_STATE_ID = SynchedEntityData.defineId(BlockDisplay.class, EntityDataSerializers.BLOCK_STATE);
        }
        
        record BlockRenderState(BlockState blockState) {}
    }
    
    record ColorInterpolator(int previous, int current) implements IntInterpolator {
        @Override
        public int get(final float partialTick) {
            return ARGB.srgbLerp(partialTick, this.previous, this.current);
        }
    }
    
    @FunctionalInterface
    public interface FloatInterpolator
    {
        default FloatInterpolator constant(final float value) {
            return partialTick -> value;
        }
        
        float get(final float p0);
    }
    
    @FunctionalInterface
    public interface GenericInterpolator<T>
    {
        default <T> GenericInterpolator<T> constant(final T value) {
            return (GenericInterpolator<T>)(partialTick -> value);
        }
        
        T get(final float p0);
    }
    
    @FunctionalInterface
    public interface IntInterpolator
    {
        default IntInterpolator constant(final int value) {
            return partialTick -> value;
        }
        
        int get(final float p0);
    }
    
    public static class ItemDisplay extends Display
    {
        private static final String TAG_ITEM = "item";
        private static final String TAG_ITEM_DISPLAY = "item_display";
        public static final EntityDataAccessor<ItemStack> DATA_ITEM_STACK_ID;
        public static final EntityDataAccessor<Byte> DATA_ITEM_DISPLAY_ID;
        private final SlotAccess slot;
        private ItemRenderState itemRenderState;
        
        public ItemDisplay(final EntityType<?> type, final Level level) {
            super(type, level);
            this.slot = SlotAccess.of(this::getItemStack, this::setItemStack);
        }
        
        @Override
        protected void defineSynchedData(final SynchedEntityData.Builder builder) {
            super.defineSynchedData(builder);
            builder.define(ItemDisplay.DATA_ITEM_STACK_ID, ItemStack.EMPTY);
            builder.define(ItemDisplay.DATA_ITEM_DISPLAY_ID, ItemDisplayContext.NONE.getId());
        }
        
        @Override
        public void onSyncedDataUpdated(final EntityDataAccessor<?> key) {
            super.onSyncedDataUpdated(key);
            if (ItemDisplay.DATA_ITEM_STACK_ID.equals(key) || ItemDisplay.DATA_ITEM_DISPLAY_ID.equals(key)) {
                super.updateRenderState = true;
            }
        }
        
        public ItemStack getItemStack() {
            return super.entityData.get(ItemDisplay.DATA_ITEM_STACK_ID);
        }
        
        public void setItemStack(final ItemStack stack) {
            super.entityData.set(ItemDisplay.DATA_ITEM_STACK_ID, stack);
        }
        
        public void setItemTransform(final ItemDisplayContext itemTransform) {
            super.entityData.set(ItemDisplay.DATA_ITEM_DISPLAY_ID, itemTransform.getId());
        }
        
        public ItemDisplayContext getItemTransform() {
            return ItemDisplayContext.BY_ID.apply(super.entityData.get(ItemDisplay.DATA_ITEM_DISPLAY_ID));
        }
        
        @Override
        protected void readAdditionalSaveData(final ValueInput input) {
            super.readAdditionalSaveData(input);
            this.setItemStack(input.read("item", ItemStack.CODEC).orElse(ItemStack.EMPTY));
            this.setItemTransform(input.read("item_display", ItemDisplayContext.CODEC).orElse(ItemDisplayContext.NONE));
        }
        
        @Override
        protected void addAdditionalSaveData(final ValueOutput output) {
            super.addAdditionalSaveData(output);
            final ItemStack itemStack = this.getItemStack();
            if (!itemStack.isEmpty()) {
                output.store("item", ItemStack.CODEC, itemStack);
            }
            output.store("item_display", ItemDisplayContext.CODEC, this.getItemTransform());
        }
        
        @Override
        public SlotAccess getSlot(final int slot) {
            return (slot == 0) ? this.slot : null;
        }
        
        public ItemRenderState itemRenderState() {
            return this.itemRenderState;
        }
        
        @Override
        protected void updateRenderSubState(final boolean interpolate, final float partialTick) {
            final ItemStack itemStack = this.getItemStack();
            itemStack.setEntityRepresentation(this);
            this.itemRenderState = new ItemRenderState(itemStack, this.getItemTransform());
        }
        
        static {
            DATA_ITEM_STACK_ID = SynchedEntityData.defineId(ItemDisplay.class, EntityDataSerializers.ITEM_STACK);
            DATA_ITEM_DISPLAY_ID = SynchedEntityData.defineId(ItemDisplay.class, EntityDataSerializers.BYTE);
        }
        
        record ItemRenderState(ItemStack itemStack, ItemDisplayContext itemTransform) {}
    }
    
    record LinearFloatInterpolator(float previous, float current) implements FloatInterpolator {
        @Override
        public float get(final float partialTick) {
            return Mth.lerp(partialTick, this.previous, this.current);
        }
    }
    
    record LinearIntInterpolator(int previous, int current) implements IntInterpolator {
        @Override
        public int get(final float partialTick) {
            return Mth.lerpInt(partialTick, this.previous, this.current);
        }
    }
    
    record RenderState(GenericInterpolator<Transformation> transformation, BillboardConstraints billboardConstraints, int brightnessOverride, FloatInterpolator shadowRadius, FloatInterpolator shadowStrength, int glowColorOverride) {}
    
    public static class TextDisplay extends Display
    {
        public static final String TAG_TEXT = "text";
        private static final String TAG_LINE_WIDTH = "line_width";
        private static final String TAG_TEXT_OPACITY = "text_opacity";
        private static final String TAG_BACKGROUND_COLOR = "background";
        private static final String TAG_SHADOW = "shadow";
        private static final String TAG_SEE_THROUGH = "see_through";
        private static final String TAG_USE_DEFAULT_BACKGROUND = "default_background";
        private static final String TAG_ALIGNMENT = "alignment";
        public static final byte FLAG_SHADOW = 1;
        public static final byte FLAG_SEE_THROUGH = 2;
        public static final byte FLAG_USE_DEFAULT_BACKGROUND = 4;
        public static final byte FLAG_ALIGN_LEFT = 8;
        public static final byte FLAG_ALIGN_RIGHT = 16;
        private static final byte INITIAL_TEXT_OPACITY = -1;
        public static final int INITIAL_BACKGROUND = 1073741824;
        private static final int INITIAL_LINE_WIDTH = 200;
        public static final EntityDataAccessor<Component> DATA_TEXT_ID;
        public static final EntityDataAccessor<Integer> DATA_LINE_WIDTH_ID;
        public static final EntityDataAccessor<Integer> DATA_BACKGROUND_COLOR_ID;
        public static final EntityDataAccessor<Byte> DATA_TEXT_OPACITY_ID;
        public static final EntityDataAccessor<Byte> DATA_STYLE_FLAGS_ID;
        private static final IntSet TEXT_RENDER_STATE_IDS;
        private CachedInfo clientDisplayCache;
        private TextRenderState textRenderState;
        
        public TextDisplay(final EntityType<?> type, final Level level) {
            super(type, level);
        }
        
        @Override
        protected void defineSynchedData(final SynchedEntityData.Builder builder) {
            super.defineSynchedData(builder);
            builder.define(TextDisplay.DATA_TEXT_ID, Component.empty());
            builder.define(TextDisplay.DATA_LINE_WIDTH_ID, 200);
            builder.define(TextDisplay.DATA_BACKGROUND_COLOR_ID, 1073741824);
            builder.define(TextDisplay.DATA_TEXT_OPACITY_ID, (Byte)(-1));
            builder.define(TextDisplay.DATA_STYLE_FLAGS_ID, (Byte)0);
        }
        
        @Override
        public void onSyncedDataUpdated(final EntityDataAccessor<?> key) {
            super.onSyncedDataUpdated(key);
            if (TextDisplay.TEXT_RENDER_STATE_IDS.contains(key.id())) {
                super.updateRenderState = true;
            }
        }
        
        public Component getText() {
            return super.entityData.get(TextDisplay.DATA_TEXT_ID);
        }
        
        public void setText(final Component text) {
            super.entityData.set(TextDisplay.DATA_TEXT_ID, text);
        }
        
        public int getLineWidth() {
            return super.entityData.get(TextDisplay.DATA_LINE_WIDTH_ID);
        }
        
        private void setLineWidth(final int lineWidth) {
            super.entityData.set(TextDisplay.DATA_LINE_WIDTH_ID, lineWidth);
        }
        
        public byte getTextOpacity() {
            return super.entityData.get(TextDisplay.DATA_TEXT_OPACITY_ID);
        }
        
        public void setTextOpacity(final byte textOpacity) {
            super.entityData.set(TextDisplay.DATA_TEXT_OPACITY_ID, textOpacity);
        }
        
        public int getBackgroundColor() {
            return super.entityData.get(TextDisplay.DATA_BACKGROUND_COLOR_ID);
        }
        
        private void setBackgroundColor(final int backgroundColor) {
            super.entityData.set(TextDisplay.DATA_BACKGROUND_COLOR_ID, backgroundColor);
        }
        
        public byte getFlags() {
            return super.entityData.get(TextDisplay.DATA_STYLE_FLAGS_ID);
        }
        
        public void setFlags(final byte flags) {
            super.entityData.set(TextDisplay.DATA_STYLE_FLAGS_ID, flags);
        }
        
        private static byte loadFlag(final byte flags, final ValueInput input, final String key, final byte mask) {
            return input.getBooleanOr(key, false) ? ((byte)(flags | mask)) : flags;
        }
        
        @Override
        protected void readAdditionalSaveData(final ValueInput input) {
            super.readAdditionalSaveData(input);
            this.setLineWidth(input.getIntOr("line_width", 200));
            this.setTextOpacity(input.getByteOr("text_opacity", (byte)(-1)));
            this.setBackgroundColor(input.getIntOr("background", 1073741824));
            byte b = loadFlag((byte)0, input, "shadow", (byte)1);
            b = loadFlag(b, input, "see_through", (byte)2);
            b = loadFlag(b, input, "default_background", (byte)4);
            final Optional<Align> optional = input.read("alignment", Align.CODEC);
            if (optional.isPresent()) {
                b = switch (optional.get().ordinal()) {
                    default -> throw new MatchException(null, null);
                    case 0 -> b;
                    case 1 -> (byte)(b | 0x8);
                    case 2 -> (byte)(b | 0x10);
                };
            }
            this.setFlags(b);
            final Optional<Component> optional2 = input.read("text", ComponentSerialization.CODEC);
            if (optional2.isPresent()) {
                try {
                    final Level level = this.level();
                    if (level instanceof final ServerLevel serverLevel) {
                        final CommandSourceStack commandSourceStack = this.createCommandSourceStackForNameResolution(serverLevel).withPermission(LevelBasedPermissionSet.GAMEMASTER);
                        final Component component = ComponentUtils.updateForEntity(commandSourceStack, optional2.get(), this, 0);
                        this.setText(component);
                    }
                    else {
                        this.setText(Component.empty());
                    }
                }
                catch (final Exception var8) {
                    Display.LOGGER.warn("Failed to parse display entity text {}", optional2, var8);
                }
            }
        }
        
        private static void storeFlag(final byte flags, final ValueOutput output, final String key, final byte mask) {
            output.putBoolean(key, (flags & mask) != 0x0);
        }
        
        @Override
        protected void addAdditionalSaveData(final ValueOutput output) {
            super.addAdditionalSaveData(output);
            output.store("text", ComponentSerialization.CODEC, this.getText());
            output.putInt("line_width", this.getLineWidth());
            output.putInt("background", this.getBackgroundColor());
            output.putByte("text_opacity", this.getTextOpacity());
            final byte flags = this.getFlags();
            storeFlag(flags, output, "shadow", (byte)1);
            storeFlag(flags, output, "see_through", (byte)2);
            storeFlag(flags, output, "default_background", (byte)4);
            output.store("alignment", Align.CODEC, getAlign(flags));
        }
        
        @Override
        protected void updateRenderSubState(final boolean interpolate, final float partialTick) {
            if (interpolate && this.textRenderState != null) {
                this.textRenderState = this.createInterpolatedTextRenderState(this.textRenderState, partialTick);
            }
            else {
                this.textRenderState = this.createFreshTextRenderState();
            }
            this.clientDisplayCache = null;
        }
        
        public TextRenderState textRenderState() {
            return this.textRenderState;
        }
        
        private TextRenderState createFreshTextRenderState() {
            return new TextRenderState(this.getText(), this.getLineWidth(), IntInterpolator.constant(this.getTextOpacity()), IntInterpolator.constant(this.getBackgroundColor()), this.getFlags());
        }
        
        private TextRenderState createInterpolatedTextRenderState(final TextRenderState renderState, final float partialTick) {
            final int i = renderState.backgroundColor.get(partialTick);
            final int i2 = renderState.textOpacity.get(partialTick);
            return new TextRenderState(this.getText(), this.getLineWidth(), new LinearIntInterpolator(i2, this.getTextOpacity()), new ColorInterpolator(i, this.getBackgroundColor()), this.getFlags());
        }
        
        public CachedInfo cacheDisplay(final LineSplitter splitter) {
            if (this.clientDisplayCache == null) {
                if (this.textRenderState != null) {
                    this.clientDisplayCache = splitter.split(this.textRenderState.text(), this.textRenderState.lineWidth());
                }
                else {
                    this.clientDisplayCache = new CachedInfo(List.of(), 0);
                }
            }
            return this.clientDisplayCache;
        }
        
        public static Align getAlign(final byte flags) {
            if ((flags & 0x8) != 0x0) {
                return Align.LEFT;
            }
            return ((flags & 0x10) != 0x0) ? Align.RIGHT : Align.CENTER;
        }
        
        static {
            DATA_TEXT_ID = SynchedEntityData.defineId(TextDisplay.class, EntityDataSerializers.COMPONENT);
            DATA_LINE_WIDTH_ID = SynchedEntityData.defineId(TextDisplay.class, EntityDataSerializers.INT);
            DATA_BACKGROUND_COLOR_ID = SynchedEntityData.defineId(TextDisplay.class, EntityDataSerializers.INT);
            DATA_TEXT_OPACITY_ID = SynchedEntityData.defineId(TextDisplay.class, EntityDataSerializers.BYTE);
            DATA_STYLE_FLAGS_ID = SynchedEntityData.defineId(TextDisplay.class, EntityDataSerializers.BYTE);
            TEXT_RENDER_STATE_IDS = IntSet.of(new int[] { TextDisplay.DATA_TEXT_ID.id(), TextDisplay.DATA_LINE_WIDTH_ID.id(), TextDisplay.DATA_BACKGROUND_COLOR_ID.id(), TextDisplay.DATA_TEXT_OPACITY_ID.id(), TextDisplay.DATA_STYLE_FLAGS_ID.id() });
        }
        
        public enum Align implements StringRepresentable
        {
            CENTER("center"), 
            LEFT("left"), 
            RIGHT("right");
            
            public static final Codec<Align> CODEC;
            private final String name;
            
            private Align(final String name) {
                this.name = name;
            }
            
            @Override
            public String getSerializedName() {
                return this.name;
            }
            
            static {
                CODEC = StringRepresentable.fromEnum(Align::values);
            }
        }
        
        record CachedInfo(List<CachedLine> lines, int width) {}
        
        record CachedLine(FormattedCharSequence contents, int width) {}
        
        record TextRenderState(Component text, int lineWidth, IntInterpolator textOpacity, IntInterpolator backgroundColor, byte flags) {}
        
        @FunctionalInterface
        public interface LineSplitter
        {
            CachedInfo split(final Component p0, final int p1);
        }
    }
    
    record TransformationInterpolator(Transformation previous, Transformation current) implements GenericInterpolator<Transformation> {
        @Override
        public Transformation get(final float partialTick) {
            return (partialTick >= 1.0) ? this.current : this.previous.slerp(this.current, partialTick);
        }
    }
}
