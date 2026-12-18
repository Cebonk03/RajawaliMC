// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.damagesource;

import net.minecraft.resources.ResourceKey;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.player.Player;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import org.bukkit.craftbukkit.block.CraftBlock;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.LevelAccessor;
import org.bukkit.block.BlockState;
import org.bukkit.block.Block;
import org.bukkit.event.entity.EntityDamageEvent;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.entity.Entity;
import net.minecraft.core.Holder;

public class DamageSource
{
    private final Holder<DamageType> type;
    private final Entity causingEntity;
    private final Entity directEntity;
    private final Vec3 damageSourcePosition;
    private EntityDamageEvent.DamageCause knownCause;
    private Entity eventEntityDamager;
    private Block eventBlockDamager;
    private BlockState fromBlockSnapshot;
    private boolean critical;
    
    public DamageSource knownCause(final EntityDamageEvent.DamageCause cause) {
        final DamageSource damageSource = this.copy();
        damageSource.knownCause = cause;
        return damageSource;
    }
    
    public EntityDamageEvent.DamageCause knownCause() {
        return this.knownCause;
    }
    
    public Entity eventEntityDamager() {
        return this.eventEntityDamager;
    }
    
    public DamageSource eventEntityDamager(final Entity entity) {
        if (this.directEntity != null) {
            throw new IllegalStateException("Cannot set an event damager when a direct entity is already set (report a bug to Paper)");
        }
        final DamageSource damageSource = this.copy();
        damageSource.eventEntityDamager = entity;
        return damageSource;
    }
    
    public Block eventBlockDamager() {
        return this.eventBlockDamager;
    }
    
    public DamageSource eventBlockDamager(final LevelAccessor level, final BlockPos pos) {
        if (pos == null) {
            return this;
        }
        final DamageSource damageSource = this.copy();
        damageSource.eventBlockDamager = CraftBlock.at(level, pos);
        return damageSource;
    }
    
    public BlockState causingBlockSnapshot() {
        return this.fromBlockSnapshot;
    }
    
    public DamageSource causingBlockSnapshot(final BlockState blockState) {
        if (this.eventBlockDamager != null) {
            throw new IllegalStateException("Cannot set a block snapshot when an event block damager is already set (report a bug to Paper)");
        }
        final DamageSource damageSource = this.copy();
        damageSource.fromBlockSnapshot = blockState;
        return damageSource;
    }
    
    public boolean isCritical() {
        return this.critical;
    }
    
    public DamageSource critical() {
        final DamageSource damageSource = this.copy();
        damageSource.critical = true;
        return damageSource;
    }
    
    private DamageSource copy() {
        final DamageSource damageSource = new DamageSource(this.type, this.directEntity, this.causingEntity, this.damageSourcePosition);
        damageSource.knownCause = this.knownCause;
        damageSource.eventEntityDamager = this.eventEntityDamager;
        damageSource.eventBlockDamager = this.eventBlockDamager;
        damageSource.fromBlockSnapshot = this.fromBlockSnapshot;
        damageSource.critical = this.critical;
        return damageSource;
    }
    
    @Override
    public String toString() {
        return "DamageSource (" + this.type().msgId();
    }
    
    public float getFoodExhaustion() {
        return this.type().exhaustion();
    }
    
    public boolean isDirect() {
        return this.causingEntity == this.directEntity;
    }
    
    public DamageSource(final Holder<DamageType> type, final Entity directEntity, final Entity causingEntity, final Vec3 damageSourcePosition) {
        this.eventEntityDamager = null;
        this.type = type;
        this.causingEntity = causingEntity;
        this.directEntity = directEntity;
        this.damageSourcePosition = damageSourcePosition;
    }
    
    public DamageSource(final Holder<DamageType> type, final Entity directEntity, final Entity causingEntity) {
        this(type, directEntity, causingEntity, null);
    }
    
    public DamageSource(final Holder<DamageType> type, final Vec3 damageSourcePosition) {
        this(type, null, null, damageSourcePosition);
    }
    
    public DamageSource(final Holder<DamageType> type, final Entity entity) {
        this(type, entity, entity);
    }
    
    public DamageSource(final Holder<DamageType> type) {
        this(type, null, null, null);
    }
    
    public Entity getDirectEntity() {
        return this.directEntity;
    }
    
    public Entity getEntity() {
        return this.causingEntity;
    }
    
    public ItemStack getWeaponItem() {
        return (this.directEntity != null) ? this.directEntity.getWeaponItem() : null;
    }
    
    public Component getLocalizedDeathMessage(final LivingEntity livingEntity) {
        final String string = "death.attack." + this.type().msgId();
        if (this.causingEntity == null && this.directEntity == null) {
            final LivingEntity killCredit = livingEntity.getKillCredit();
            final String string2 = string + ".player";
            return (killCredit != null) ? Component.translatable(string2, livingEntity.getDisplayName(), killCredit.getDisplayName()) : Component.translatable(string, livingEntity.getDisplayName());
        }
        final Component component = (this.causingEntity == null) ? this.directEntity.getDisplayName() : this.causingEntity.getDisplayName();
        final Entity causingEntity = this.causingEntity;
        ItemStack itemStack2;
        if (causingEntity instanceof final LivingEntity livingEntity2) {
            itemStack2 = livingEntity2.getMainHandItem();
        }
        else {
            itemStack2 = ItemStack.EMPTY;
        }
        final ItemStack itemStack = itemStack2;
        return (!itemStack.isEmpty() && itemStack.has(DataComponents.CUSTOM_NAME)) ? Component.translatable(string + ".item", livingEntity.getDisplayName(), component, itemStack.getDisplayName()) : Component.translatable(string, livingEntity.getDisplayName(), component);
    }
    
    public String getMsgId() {
        return this.type().msgId();
    }
    
    public boolean scalesWithDifficulty() {
        return switch (this.type().scaling()) {
            default -> throw new MatchException(null, null);
            case NEVER -> false;
            case WHEN_CAUSED_BY_LIVING_NON_PLAYER -> this.causingEntity instanceof LivingEntity && !(this.causingEntity instanceof Player);
            case ALWAYS -> true;
        };
    }
    
    public boolean isCreativePlayer() {
        final Entity entity = this.getEntity();
        if (entity instanceof final Player player) {
            if (player.getAbilities().instabuild) {
                return true;
            }
        }
        return false;
    }
    
    public Vec3 getSourcePosition() {
        if (this.damageSourcePosition != null) {
            return this.damageSourcePosition;
        }
        return (this.directEntity != null) ? this.directEntity.position() : null;
    }
    
    public Vec3 sourcePositionRaw() {
        return this.damageSourcePosition;
    }
    
    public boolean is(final TagKey<DamageType> damageTypeKey) {
        return this.type.is(damageTypeKey);
    }
    
    public boolean is(final ResourceKey<DamageType> damageTypeKey) {
        return this.type.is(damageTypeKey);
    }
    
    public DamageType type() {
        return this.type.value();
    }
    
    public Holder<DamageType> typeHolder() {
        return this.type;
    }
}
