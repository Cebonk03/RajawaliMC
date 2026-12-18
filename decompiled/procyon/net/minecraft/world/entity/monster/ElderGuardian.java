// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.entity.monster;

import net.minecraft.server.network.ServerGamePacketListenerImpl;
import net.minecraft.server.level.ServerPlayer;
import java.util.List;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientboundGameEventPacket;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.effect.MobEffectUtil;
import org.bukkit.entity.Player;
import io.papermc.paper.event.entity.ElderGuardianAppearanceEvent;
import org.bukkit.event.entity.EntityPotionEffectEvent;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.level.Level;
import net.minecraft.world.entity.EntityType;

public class ElderGuardian extends Guardian
{
    public static final float ELDER_SIZE_SCALE;
    private static final int EFFECT_INTERVAL = 1200;
    private static final int EFFECT_RADIUS = 50;
    private static final int EFFECT_DURATION = 6000;
    private static final int EFFECT_AMPLIFIER = 2;
    private static final int EFFECT_DISPLAY_LIMIT = 1200;
    
    public ElderGuardian(final EntityType<? extends ElderGuardian> type, final Level level) {
        super(type, level);
        this.setPersistenceRequired();
        if (super.randomStrollGoal != null) {
            super.randomStrollGoal.setInterval(400);
        }
    }
    
    public static AttributeSupplier.Builder createAttributes() {
        return Guardian.createAttributes().add(Attributes.MOVEMENT_SPEED, 0.30000001192092896).add(Attributes.ATTACK_DAMAGE, 8.0).add(Attributes.MAX_HEALTH, 80.0);
    }
    
    @Override
    public int getAttackDuration() {
        return 60;
    }
    
    @Override
    public SoundEvent getAmbientSound() {
        return this.isInWater() ? SoundEvents.ELDER_GUARDIAN_AMBIENT : SoundEvents.ELDER_GUARDIAN_AMBIENT_LAND;
    }
    
    @Override
    public SoundEvent getHurtSound(final DamageSource damageSource) {
        return this.isInWater() ? SoundEvents.ELDER_GUARDIAN_HURT : SoundEvents.ELDER_GUARDIAN_HURT_LAND;
    }
    
    @Override
    public SoundEvent getDeathSound() {
        return this.isInWater() ? SoundEvents.ELDER_GUARDIAN_DEATH : SoundEvents.ELDER_GUARDIAN_DEATH_LAND;
    }
    
    @Override
    protected SoundEvent getFlopSound() {
        return SoundEvents.ELDER_GUARDIAN_FLOP;
    }
    
    @Override
    protected void customServerAiStep(final ServerLevel level) {
        super.customServerAiStep(level);
        if ((super.tickCount + this.getId()) % 1200 == 0) {
            final MobEffectInstance mobEffectInstance = new MobEffectInstance(MobEffects.MINING_FATIGUE, 6000, 2);
            final List<ServerPlayer> list = MobEffectUtil.addEffectToPlayersAround(level, this, this.position(), 50.0, mobEffectInstance, 1200, EntityPotionEffectEvent.Cause.ATTACK, player -> new ElderGuardianAppearanceEvent((org.bukkit.entity.ElderGuardian)this.getBukkitEntity(), player.getBukkitEntity()).callEvent());
            list.forEach(serverPlayer -> {
                final ServerGamePacketListenerImpl connection = serverPlayer.connection;
                new ClientboundGameEventPacket(ClientboundGameEventPacket.GUARDIAN_ELDER_EFFECT, this.isSilent() ? 0.0f : 1.0f);
                final ClientboundGameEventPacket packet;
                connection.send(packet);
                return;
            });
        }
        if (!this.hasHome()) {
            this.setHomeTo(this.blockPosition(), 16);
        }
    }
    
    static {
        ELDER_SIZE_SCALE = EntityType.ELDER_GUARDIAN.getWidth() / EntityType.GUARDIAN.getWidth();
    }
}
