// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.entity.decoration;

import net.minecraft.network.syncher.SyncedDataHolder;
import net.minecraft.network.syncher.EntityDataSerializers;
import com.mojang.serialization.DataResult;
import java.util.function.ToIntFunction;
import java.util.Arrays;
import net.minecraft.world.entity.player.PlayerModelPart;
import java.util.List;
import net.minecraft.core.component.DataComponentGetter;
import net.minecraft.world.entity.Entity;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.component.DataComponentType;
import java.util.function.Consumer;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.network.chat.ComponentSerialization;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;
import net.minecraft.world.entity.EntityType;
import com.mojang.serialization.Codec;
import net.minecraft.world.entity.Pose;
import java.util.Set;
import net.minecraft.network.chat.Component;
import java.util.Optional;
import net.minecraft.world.item.component.ResolvableProfile;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.world.entity.Avatar;

public class Mannequin extends Avatar
{
    protected static final EntityDataAccessor<ResolvableProfile> DATA_PROFILE;
    private static final EntityDataAccessor<Boolean> DATA_IMMOVABLE;
    private static final EntityDataAccessor<Optional<Component>> DATA_DESCRIPTION;
    public static final byte ALL_LAYERS;
    public static final Set<Pose> VALID_POSES;
    public static final Codec<Pose> POSE_CODEC;
    private static final Codec<Byte> LAYERS_CODEC;
    public static final ResolvableProfile DEFAULT_PROFILE;
    public static final Component DEFAULT_DESCRIPTION;
    protected static EntityType.EntityFactory<Mannequin> constructor;
    private static final String PROFILE_FIELD = "profile";
    private static final String HIDDEN_LAYERS_FIELD = "hidden_layers";
    private static final String MAIN_HAND_FIELD = "main_hand";
    private static final String POSE_FIELD = "pose";
    private static final String IMMOVABLE_FIELD = "immovable";
    private static final String DESCRIPTION_FIELD = "description";
    private static final String HIDE_DESCRIPTION_FIELD = "hide_description";
    private Component description;
    private boolean hideDescription;
    
    public Mannequin(final EntityType<Mannequin> type, final Level level) {
        super(type, level);
        this.description = Mannequin.DEFAULT_DESCRIPTION;
        this.hideDescription = false;
        super.entityData.set(Avatar.DATA_PLAYER_MODE_CUSTOMISATION, Mannequin.ALL_LAYERS);
    }
    
    protected Mannequin(final Level level) {
        this(EntityType.MANNEQUIN, level);
    }
    
    public static Mannequin create(final EntityType<Mannequin> type, final Level level) {
        return Mannequin.constructor.create(type, level);
    }
    
    @Override
    protected void defineSynchedData(final SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(Mannequin.DATA_PROFILE, Mannequin.DEFAULT_PROFILE);
        builder.define(Mannequin.DATA_IMMOVABLE, false);
        builder.define(Mannequin.DATA_DESCRIPTION, Optional.of(Mannequin.DEFAULT_DESCRIPTION));
    }
    
    public ResolvableProfile getProfile() {
        return super.entityData.get(Mannequin.DATA_PROFILE);
    }
    
    public void setProfile(final ResolvableProfile profile) {
        super.entityData.set(Mannequin.DATA_PROFILE, profile);
    }
    
    public boolean getImmovable() {
        return super.entityData.get(Mannequin.DATA_IMMOVABLE);
    }
    
    public void setImmovable(final boolean immovable) {
        super.entityData.set(Mannequin.DATA_IMMOVABLE, immovable);
    }
    
    public Component getDescription() {
        return super.entityData.get(Mannequin.DATA_DESCRIPTION).orElse(null);
    }
    
    public void setDescription(final Component description) {
        this.description = description;
        this.updateDescription();
    }
    
    public void setHideDescription(final boolean hideDescription) {
        this.hideDescription = hideDescription;
        this.updateDescription();
    }
    
    private void updateDescription() {
        super.entityData.set(Mannequin.DATA_DESCRIPTION, this.hideDescription ? Optional.empty() : Optional.of(this.description));
    }
    
    @Override
    protected boolean isImmobile() {
        return this.getImmovable() || super.isImmobile();
    }
    
    @Override
    public boolean isEffectiveAi() {
        return !this.getImmovable() && super.isEffectiveAi();
    }
    
    @Override
    protected void addAdditionalSaveData(final ValueOutput output) {
        super.addAdditionalSaveData(output);
        output.store("profile", ResolvableProfile.CODEC, this.getProfile());
        output.store("hidden_layers", Mannequin.LAYERS_CODEC, (Byte)super.entityData.get((EntityDataAccessor<T>)Avatar.DATA_PLAYER_MODE_CUSTOMISATION));
        output.store("main_hand", HumanoidArm.CODEC, this.getMainArm());
        output.store("pose", Mannequin.POSE_CODEC, this.getPose());
        output.putBoolean("immovable", this.getImmovable());
        final Component description = this.getDescription();
        if (description != null) {
            if (!description.equals(Mannequin.DEFAULT_DESCRIPTION)) {
                output.store("description", ComponentSerialization.CODEC, description);
            }
        }
        else {
            output.putBoolean("hide_description", true);
        }
    }
    
    @Override
    protected void readAdditionalSaveData(final ValueInput input) {
        super.readAdditionalSaveData(input);
        input.read("profile", ResolvableProfile.CODEC).ifPresent(this::setProfile);
        super.entityData.set(Avatar.DATA_PLAYER_MODE_CUSTOMISATION, input.read("hidden_layers", Mannequin.LAYERS_CODEC).orElse(Mannequin.ALL_LAYERS));
        this.setMainArm(input.read("main_hand", HumanoidArm.CODEC).orElse(Avatar.DEFAULT_MAIN_HAND));
        this.setPose(input.read("pose", Mannequin.POSE_CODEC).orElse(Pose.STANDING));
        this.setImmovable(input.getBooleanOr("immovable", false));
        this.setHideDescription(input.getBooleanOr("hide_description", false));
        this.setDescription(input.read("description", ComponentSerialization.CODEC).orElse(Mannequin.DEFAULT_DESCRIPTION));
    }
    
    @Override
    public <T> T get(final DataComponentType<? extends T> component) {
        return (component == DataComponents.PROFILE) ? Entity.castComponentValue((DataComponentType<T>)component, this.getProfile()) : super.get(component);
    }
    
    @Override
    protected void applyImplicitComponents(final DataComponentGetter componentGetter) {
        this.applyImplicitComponentIfPresent(componentGetter, DataComponents.PROFILE);
        super.applyImplicitComponents(componentGetter);
    }
    
    @Override
    protected <T> boolean applyImplicitComponent(final DataComponentType<T> component, final T value) {
        if (component == DataComponents.PROFILE) {
            this.setProfile(Entity.castComponentValue(DataComponents.PROFILE, value));
            return true;
        }
        return super.applyImplicitComponent(component, value);
    }
    
    static {
        DATA_PROFILE = SynchedEntityData.defineId(Mannequin.class, EntityDataSerializers.RESOLVABLE_PROFILE);
        DATA_IMMOVABLE = SynchedEntityData.defineId(Mannequin.class, EntityDataSerializers.BOOLEAN);
        DATA_DESCRIPTION = SynchedEntityData.defineId(Mannequin.class, EntityDataSerializers.OPTIONAL_COMPONENT);
        ALL_LAYERS = (byte)Arrays.stream(PlayerModelPart.values()).mapToInt(PlayerModelPart::getMask).reduce(0, (i, i1) -> i | i1);
        VALID_POSES = Set.of(Pose.STANDING, Pose.CROUCHING, Pose.SWIMMING, Pose.FALL_FLYING, Pose.SLEEPING);
        POSE_CODEC = Pose.CODEC.validate(pose -> Mannequin.VALID_POSES.contains(pose) ? DataResult.success(pose) : DataResult.error(() -> "Invalid pose: " + pose.getSerializedName()));
        LAYERS_CODEC = PlayerModelPart.CODEC.listOf().xmap(list -> Byte.valueOf((byte)list.stream().mapToInt(PlayerModelPart::getMask).reduce(Mannequin.ALL_LAYERS, (i, i1) -> i & ~i1)), _byte -> Arrays.stream(PlayerModelPart.values()).filter(playerModelPart -> (_byte & playerModelPart.getMask()) == 0x0).toList());
        DEFAULT_PROFILE = ResolvableProfile.Static.EMPTY;
        DEFAULT_DESCRIPTION = Component.translatable("entity.minecraft.mannequin.label");
        Mannequin.constructor = Mannequin::new;
    }
}
