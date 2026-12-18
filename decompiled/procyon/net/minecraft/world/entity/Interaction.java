// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.entity;

import java.util.function.BiFunction;
import com.mojang.datafixers.kinds.Applicative;
import net.minecraft.core.UUIDUtil;
import com.mojang.datafixers.kinds.App;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.mojang.serialization.Codec;
import java.util.UUID;
import net.minecraft.network.syncher.SyncedDataHolder;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.InteractionHand;
import net.minecraft.server.level.ServerLevel;
import org.bukkit.event.entity.EntityDamageEvent;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.advancements.CriteriaTriggers;
import net.minecraft.server.level.ServerPlayer;
import org.bukkit.craftbukkit.event.CraftEventFactory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.material.PushReaction;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.world.level.Level;
import net.minecraft.network.syncher.EntityDataAccessor;

public class Interaction extends Entity implements Attackable, Targeting
{
    public static final EntityDataAccessor<Float> DATA_WIDTH_ID;
    public static final EntityDataAccessor<Float> DATA_HEIGHT_ID;
    public static final EntityDataAccessor<Boolean> DATA_RESPONSE_ID;
    private static final String TAG_WIDTH = "width";
    private static final String TAG_HEIGHT = "height";
    private static final String TAG_ATTACK = "attack";
    private static final String TAG_INTERACTION = "interaction";
    private static final String TAG_RESPONSE = "response";
    private static final float DEFAULT_WIDTH = 1.0f;
    private static final float DEFAULT_HEIGHT = 1.0f;
    private static final boolean DEFAULT_RESPONSE = false;
    public PlayerAction attack;
    public PlayerAction interaction;
    
    public Interaction(final EntityType<?> type, final Level level) {
        super(type, level);
        super.noPhysics = true;
    }
    
    @Override
    protected void defineSynchedData(final SynchedEntityData.Builder builder) {
        builder.define(Interaction.DATA_WIDTH_ID, 1.0f);
        builder.define(Interaction.DATA_HEIGHT_ID, 1.0f);
        builder.define(Interaction.DATA_RESPONSE_ID, false);
    }
    
    @Override
    protected void readAdditionalSaveData(final ValueInput input) {
        this.setWidth(input.getFloatOr("width", 1.0f));
        this.setHeight(input.getFloatOr("height", 1.0f));
        this.attack = input.read("attack", PlayerAction.CODEC).orElse(null);
        this.interaction = input.read("interaction", PlayerAction.CODEC).orElse(null);
        this.setResponse(input.getBooleanOr("response", false));
        this.setBoundingBox(this.makeBoundingBox());
    }
    
    @Override
    protected void addAdditionalSaveData(final ValueOutput output) {
        output.putFloat("width", this.getWidth());
        output.putFloat("height", this.getHeight());
        output.storeNullable("attack", PlayerAction.CODEC, this.attack);
        output.storeNullable("interaction", PlayerAction.CODEC, this.interaction);
        output.putBoolean("response", this.getResponse());
    }
    
    @Override
    public void onSyncedDataUpdated(final EntityDataAccessor<?> key) {
        super.onSyncedDataUpdated(key);
        if (Interaction.DATA_HEIGHT_ID.equals(key) || Interaction.DATA_WIDTH_ID.equals(key)) {
            this.refreshDimensions();
        }
    }
    
    @Override
    public boolean canBeHitByProjectile() {
        return false;
    }
    
    @Override
    public boolean isPickable() {
        return true;
    }
    
    @Override
    public PushReaction getPistonPushReaction() {
        return PushReaction.IGNORE;
    }
    
    @Override
    public boolean isIgnoringBlockTriggers() {
        return true;
    }
    
    @Override
    public boolean skipAttackInteraction(final Entity entity) {
        if (!(entity instanceof Player)) {
            return false;
        }
        final Player player = (Player)entity;
        final DamageSource source = player.damageSources().generic().eventEntityDamager(entity);
        final EntityDamageEvent event = CraftEventFactory.callNonLivingEntityDamageEvent(this, source, 1.0, false);
        if (event.isCancelled()) {
            return true;
        }
        this.attack = new PlayerAction(player.getUUID(), this.level().getGameTime());
        if (player instanceof final ServerPlayer serverPlayer) {
            CriteriaTriggers.PLAYER_HURT_ENTITY.trigger(serverPlayer, this, source, 1.0f, (float)event.getFinalDamage(), false);
        }
        return !this.getResponse();
    }
    
    @Override
    public final boolean hurtServer(final ServerLevel level, final DamageSource damageSource, final float amount) {
        return false;
    }
    
    @Override
    public InteractionResult interact(final Player player, final InteractionHand hand) {
        if (this.level().isClientSide()) {
            return this.getResponse() ? InteractionResult.SUCCESS : InteractionResult.CONSUME;
        }
        this.interaction = new PlayerAction(player.getUUID(), this.level().getGameTime());
        return InteractionResult.CONSUME;
    }
    
    @Override
    public void tick() {
    }
    
    @Override
    public LivingEntity getLastAttacker() {
        return (this.attack != null) ? this.level().getPlayerByUUID(this.attack.player()) : null;
    }
    
    @Override
    public LivingEntity getTarget() {
        return (this.interaction != null) ? this.level().getPlayerByUUID(this.interaction.player()) : null;
    }
    
    public void setWidth(final float width) {
        super.entityData.set(Interaction.DATA_WIDTH_ID, width);
    }
    
    public float getWidth() {
        return super.entityData.get(Interaction.DATA_WIDTH_ID);
    }
    
    public void setHeight(final float height) {
        super.entityData.set(Interaction.DATA_HEIGHT_ID, height);
    }
    
    public float getHeight() {
        return super.entityData.get(Interaction.DATA_HEIGHT_ID);
    }
    
    public void setResponse(final boolean response) {
        super.entityData.set(Interaction.DATA_RESPONSE_ID, response);
    }
    
    public boolean getResponse() {
        return super.entityData.get(Interaction.DATA_RESPONSE_ID);
    }
    
    private EntityDimensions getDimensions() {
        return EntityDimensions.scalable(this.getWidth(), this.getHeight());
    }
    
    @Override
    public EntityDimensions getDimensions(final Pose pose) {
        return this.getDimensions();
    }
    
    @Override
    protected AABB makeBoundingBox(final Vec3 position) {
        return this.getDimensions().makeBoundingBox(position);
    }
    
    static {
        DATA_WIDTH_ID = SynchedEntityData.defineId(Interaction.class, EntityDataSerializers.FLOAT);
        DATA_HEIGHT_ID = SynchedEntityData.defineId(Interaction.class, EntityDataSerializers.FLOAT);
        DATA_RESPONSE_ID = SynchedEntityData.defineId(Interaction.class, EntityDataSerializers.BOOLEAN);
    }
    
    record PlayerAction(UUID player, long timestamp) {
        public static final Codec<PlayerAction> CODEC;
        
        static {
            CODEC = RecordCodecBuilder.create(instance -> instance.group(UUIDUtil.CODEC.fieldOf("player").forGetter(PlayerAction::player), Codec.LONG.fieldOf("timestamp").forGetter(PlayerAction::timestamp)).apply(instance, PlayerAction::new));
        }
    }
}
