// 
// Decompiled by Procyon v0.6.0
// 

package io.papermc.paper.registry.data;

import io.papermc.paper.registry.PaperRegistryBuilder;
import org.bukkit.craftbukkit.damage.CraftDamageEffect;
import org.bukkit.damage.DamageEffect;
import org.bukkit.craftbukkit.damage.CraftDamageType;
import io.papermc.paper.registry.data.util.Checks;
import net.minecraft.world.damagesource.DamageType;
import io.papermc.paper.registry.data.util.Conversions;
import net.minecraft.world.damagesource.DeathMessageType;
import net.minecraft.world.damagesource.DamageEffects;
import net.minecraft.world.damagesource.DamageScaling;

public class PaperDamageTypeRegistryEntry implements DamageTypeRegistryEntry
{
    protected String messageId;
    protected DamageScaling scaling;
    protected Float exhaustion;
    protected DamageEffects effects;
    protected DeathMessageType deathMessageType;
    protected final Conversions conversions;
    
    public PaperDamageTypeRegistryEntry(final Conversions conversions, final DamageType internal) {
        this.effects = DamageEffects.HURT;
        this.deathMessageType = DeathMessageType.DEFAULT;
        this.conversions = conversions;
        if (internal == null) {
            return;
        }
        this.messageId = internal.msgId();
        this.scaling = internal.scaling();
        this.exhaustion = internal.exhaustion();
        this.effects = internal.effects();
        this.deathMessageType = internal.deathMessageType();
    }
    
    @Override
    public String messageId() {
        return Checks.asConfigured(this.messageId, "messageId");
    }
    
    @Override
    public org.bukkit.damage.DamageScaling damageScaling() {
        return CraftDamageType.damageScalingToBukkit(Checks.asConfigured(this.scaling, "scaling"));
    }
    
    @Override
    public float exhaustion() {
        return Checks.asConfigured(this.exhaustion, "exhaustion");
    }
    
    @Override
    public DamageEffect damageEffect() {
        return CraftDamageEffect.toBukkit(this.effects);
    }
    
    @Override
    public org.bukkit.damage.DeathMessageType deathMessageType() {
        return CraftDamageType.deathMessageTypeToBukkit(this.deathMessageType);
    }
    
    public static final class PaperBuilder extends PaperDamageTypeRegistryEntry implements Builder, PaperRegistryBuilder<DamageType, org.bukkit.damage.DamageType>
    {
        public PaperBuilder(final Conversions conversions, final DamageType internal) {
            super(conversions, internal);
        }
        
        @Override
        public Builder messageId(final String messageId) {
            super.messageId = Checks.asArgument(messageId, "messageId");
            return this;
        }
        
        @Override
        public Builder damageScaling(final org.bukkit.damage.DamageScaling scaling) {
            super.scaling = CraftDamageType.damageScalingToNMS(Checks.asArgument(scaling, "scaling"));
            return this;
        }
        
        @Override
        public Builder exhaustion(final float exhaustion) {
            super.exhaustion = exhaustion;
            return this;
        }
        
        @Override
        public Builder damageEffect(final DamageEffect effect) {
            super.effects = Checks.asArgument(effect, "effects").getHandle();
            return this;
        }
        
        @Override
        public Builder deathMessageType(final org.bukkit.damage.DeathMessageType deathMessageType) {
            super.deathMessageType = CraftDamageType.deathMessageTypeToNMS(Checks.asArgument(deathMessageType, "deathMessageType"));
            return this;
        }
        
        @Override
        public DamageType build() {
            return new DamageType(Checks.asConfigured(super.messageId, "messageId"), Checks.asConfigured(super.scaling, "scaling"), Checks.asConfigured(super.exhaustion, "exhaustion"), super.effects, super.deathMessageType);
        }
    }
}
