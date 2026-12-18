// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.entity;

import net.minecraft.network.syncher.SyncedDataHolder;
import net.minecraft.network.syncher.EntityDataSerializers;
import com.google.common.collect.ImmutableMap;
import com.universeprojects.util.PlayerPoseDimensions;
import net.minecraft.world.entity.player.PlayerModelPart;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.world.level.Level;
import net.minecraft.network.syncher.EntityDataAccessor;
import java.util.Map;
import net.minecraft.world.phys.Vec3;

public class Avatar extends LivingEntity
{
    public static final HumanoidArm DEFAULT_MAIN_HAND;
    public static final int DEFAULT_MODEL_CUSTOMIZATION = 0;
    public static final float DEFAULT_EYE_HEIGHT = 1.62f;
    public static final Vec3 DEFAULT_VEHICLE_ATTACHMENT;
    private static final float CROUCH_BB_HEIGHT = 1.5f;
    private static final float SWIMMING_BB_WIDTH = 0.6f;
    public static final float SWIMMING_BB_HEIGHT = 0.6f;
    public static final EntityDimensions STANDING_DIMENSIONS;
    protected static final Map<Pose, EntityDimensions> POSES;
    protected static final EntityDataAccessor<HumanoidArm> DATA_PLAYER_MAIN_HAND;
    public static final EntityDataAccessor<Byte> DATA_PLAYER_MODE_CUSTOMISATION;
    
    protected Avatar(final EntityType<? extends LivingEntity> type, final Level level) {
        super(type, level);
    }
    
    @Override
    protected void defineSynchedData(final SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(Avatar.DATA_PLAYER_MAIN_HAND, Avatar.DEFAULT_MAIN_HAND);
        builder.define(Avatar.DATA_PLAYER_MODE_CUSTOMISATION, (Byte)0);
    }
    
    @Override
    public HumanoidArm getMainArm() {
        return super.entityData.get(Avatar.DATA_PLAYER_MAIN_HAND);
    }
    
    public void setMainArm(final HumanoidArm arm) {
        super.entityData.set(Avatar.DATA_PLAYER_MAIN_HAND, arm);
    }
    
    public boolean isModelPartShown(final PlayerModelPart modelPart) {
        return (this.getEntityData().get(Avatar.DATA_PLAYER_MODE_CUSTOMISATION) & modelPart.getMask()) == modelPart.getMask();
    }
    
    public EntityDimensions getDefaultDimensions(final Pose pose) {
        return PlayerPoseDimensions.DIMENSIONS_LOOKUP[pose.ordinal()];
    }
    
    static {
        DEFAULT_MAIN_HAND = HumanoidArm.RIGHT;
        DEFAULT_VEHICLE_ATTACHMENT = new Vec3(0.0, 0.6, 0.0);
        STANDING_DIMENSIONS = EntityDimensions.scalable(0.6f, 1.8f).withEyeHeight(1.62f).withAttachments(EntityAttachments.builder().attach(EntityAttachment.VEHICLE, Avatar.DEFAULT_VEHICLE_ATTACHMENT));
        POSES = ImmutableMap.builder().put(Pose.STANDING, Avatar.STANDING_DIMENSIONS).put(Pose.SLEEPING, LivingEntity.SLEEPING_DIMENSIONS).put(Pose.FALL_FLYING, EntityDimensions.scalable(0.6f, 0.6f).withEyeHeight(0.4f)).put(Pose.SWIMMING, EntityDimensions.scalable(0.6f, 0.6f).withEyeHeight(0.4f)).put(Pose.SPIN_ATTACK, EntityDimensions.scalable(0.6f, 0.6f).withEyeHeight(0.4f)).put(Pose.CROUCHING, EntityDimensions.scalable(0.6f, 1.5f).withEyeHeight(1.27f).withAttachments(EntityAttachments.builder().attach(EntityAttachment.VEHICLE, Avatar.DEFAULT_VEHICLE_ATTACHMENT))).put(Pose.DYING, EntityDimensions.fixed(0.2f, 0.2f).withEyeHeight(1.62f)).build();
        DATA_PLAYER_MAIN_HAND = SynchedEntityData.defineId(Avatar.class, EntityDataSerializers.HUMANOID_ARM);
        DATA_PLAYER_MODE_CUSTOMISATION = SynchedEntityData.defineId(Avatar.class, EntityDataSerializers.BYTE);
    }
}
