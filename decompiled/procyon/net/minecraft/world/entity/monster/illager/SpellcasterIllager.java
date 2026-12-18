// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.entity.monster.illager;

import org.bukkit.craftbukkit.event.CraftEventFactory;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Entity;
import java.util.EnumSet;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.util.ByIdMap;
import java.util.function.IntFunction;
import net.minecraft.network.syncher.SyncedDataHolder;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.world.entity.ai.navigation.PathNavigation;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ColorParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.util.Mth;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.world.level.Level;
import net.minecraft.world.entity.EntityType;
import net.minecraft.network.syncher.EntityDataAccessor;

public abstract class SpellcasterIllager extends AbstractIllager
{
    public static final EntityDataAccessor<Byte> DATA_SPELL_CASTING_ID;
    private static final int DEFAULT_SPELLCASTING_TICKS = 0;
    protected int spellCastingTickCount;
    private IllagerSpell currentSpell;
    
    protected SpellcasterIllager(final EntityType<? extends SpellcasterIllager> type, final Level level) {
        super(type, level);
        this.spellCastingTickCount = 0;
        this.currentSpell = IllagerSpell.NONE;
    }
    
    @Override
    protected void defineSynchedData(final SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(SpellcasterIllager.DATA_SPELL_CASTING_ID, (Byte)0);
    }
    
    @Override
    protected void readAdditionalSaveData(final ValueInput input) {
        super.readAdditionalSaveData(input);
        this.spellCastingTickCount = input.getIntOr("SpellTicks", 0);
    }
    
    @Override
    protected void addAdditionalSaveData(final ValueOutput output) {
        super.addAdditionalSaveData(output);
        output.putInt("SpellTicks", this.spellCastingTickCount);
    }
    
    @Override
    public IllagerArmPose getArmPose() {
        if (this.isCastingSpell()) {
            return IllagerArmPose.SPELLCASTING;
        }
        return this.isCelebrating() ? IllagerArmPose.CELEBRATING : IllagerArmPose.CROSSED;
    }
    
    public boolean isCastingSpell() {
        return this.level().isClientSide() ? (super.entityData.get(SpellcasterIllager.DATA_SPELL_CASTING_ID) > 0) : (this.spellCastingTickCount > 0);
    }
    
    public void setIsCastingSpell(final IllagerSpell currentSpell) {
        this.currentSpell = currentSpell;
        super.entityData.set(SpellcasterIllager.DATA_SPELL_CASTING_ID, (byte)currentSpell.id);
    }
    
    public IllagerSpell getCurrentSpell() {
        return this.level().isClientSide() ? IllagerSpell.byId(super.entityData.get(SpellcasterIllager.DATA_SPELL_CASTING_ID)) : this.currentSpell;
    }
    
    @Override
    protected void customServerAiStep(final ServerLevel level) {
        super.customServerAiStep(level);
        if (this.spellCastingTickCount > 0) {
            --this.spellCastingTickCount;
        }
    }
    
    @Override
    public void tick() {
        super.tick();
        if (this.level().isClientSide() && this.isCastingSpell()) {
            final IllagerSpell currentSpell = this.getCurrentSpell();
            final float f = (float)currentSpell.spellColor[0];
            final float f2 = (float)currentSpell.spellColor[1];
            final float f3 = (float)currentSpell.spellColor[2];
            final float f4 = super.yBodyRot * 0.017453292f + Mth.cos(super.tickCount * 0.6662f) * 0.25f;
            final float cos = Mth.cos(f4);
            final float sin = Mth.sin(f4);
            final double d = 0.6 * this.getScale();
            final double d2 = 1.8 * this.getScale();
            this.level().addParticle(ColorParticleOption.create(ParticleTypes.ENTITY_EFFECT, f, f2, f3), this.getX() + cos * d, this.getY() + d2, this.getZ() + sin * d, 0.0, 0.0, 0.0);
            this.level().addParticle(ColorParticleOption.create(ParticleTypes.ENTITY_EFFECT, f, f2, f3), this.getX() - cos * d, this.getY() + d2, this.getZ() - sin * d, 0.0, 0.0, 0.0);
        }
    }
    
    protected int getSpellCastingTime() {
        return this.spellCastingTickCount;
    }
    
    protected abstract SoundEvent getCastingSoundEvent();
    
    static {
        DATA_SPELL_CASTING_ID = SynchedEntityData.defineId(SpellcasterIllager.class, EntityDataSerializers.BYTE);
    }
    
    public enum IllagerSpell
    {
        NONE(0, 0.0, 0.0, 0.0), 
        SUMMON_VEX(1, 0.7, 0.7, 0.8), 
        FANGS(2, 0.4, 0.3, 0.35), 
        WOLOLO(3, 0.7, 0.5, 0.2), 
        DISAPPEAR(4, 0.3, 0.3, 0.8), 
        BLINDNESS(5, 0.1, 0.1, 0.2);
        
        private static final IntFunction<IllagerSpell> BY_ID;
        final int id;
        final double[] spellColor;
        
        private IllagerSpell(final int id, final double red, final double green, final double blue) {
            this.id = id;
            this.spellColor = new double[] { red, green, blue };
        }
        
        public static IllagerSpell byId(final int id) {
            return IllagerSpell.BY_ID.apply(id);
        }
        
        static {
            BY_ID = ByIdMap.continuous(illagerSpell -> illagerSpell.id, values(), ByIdMap.OutOfBoundsStrategy.ZERO);
        }
    }
    
    protected class SpellcasterCastingSpellGoal extends Goal
    {
        public SpellcasterCastingSpellGoal() {
            this.setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK));
        }
        
        @Override
        public boolean canUse() {
            return SpellcasterIllager.this.getSpellCastingTime() > 0;
        }
        
        @Override
        public void start() {
            super.start();
            SpellcasterIllager.this.navigation.stop();
        }
        
        @Override
        public void stop() {
            super.stop();
            SpellcasterIllager.this.setIsCastingSpell(IllagerSpell.NONE);
        }
        
        @Override
        public void tick() {
            if (SpellcasterIllager.this.getTarget() != null) {
                SpellcasterIllager.this.getLookControl().setLookAt(SpellcasterIllager.this.getTarget(), (float)SpellcasterIllager.this.getMaxHeadYRot(), (float)SpellcasterIllager.this.getMaxHeadXRot());
            }
        }
    }
    
    protected abstract class SpellcasterUseSpellGoal extends Goal
    {
        protected int attackWarmupDelay;
        protected int nextAttackTickCount;
        
        @Override
        public boolean canUse() {
            final LivingEntity target = SpellcasterIllager.this.getTarget();
            return target != null && target.isAlive() && !SpellcasterIllager.this.isCastingSpell() && SpellcasterIllager.this.tickCount >= this.nextAttackTickCount;
        }
        
        @Override
        public boolean canContinueToUse() {
            final LivingEntity target = SpellcasterIllager.this.getTarget();
            return target != null && target.isAlive() && this.attackWarmupDelay > 0;
        }
        
        @Override
        public void start() {
            this.attackWarmupDelay = this.adjustedTickDelay(this.getCastWarmupTime());
            SpellcasterIllager.this.spellCastingTickCount = this.getCastingTime();
            this.nextAttackTickCount = SpellcasterIllager.this.tickCount + this.getCastingInterval();
            final SoundEvent spellPrepareSound = this.getSpellPrepareSound();
            if (spellPrepareSound != null) {
                SpellcasterIllager.this.playSound(spellPrepareSound, 1.0f, 1.0f);
            }
            SpellcasterIllager.this.setIsCastingSpell(this.getSpell());
        }
        
        @Override
        public void tick() {
            --this.attackWarmupDelay;
            if (this.attackWarmupDelay == 0) {
                if (!CraftEventFactory.handleEntitySpellCastEvent(SpellcasterIllager.this, this.getSpell())) {
                    return;
                }
                this.performSpellCasting();
                SpellcasterIllager.this.playSound(SpellcasterIllager.this.getCastingSoundEvent(), 1.0f, 1.0f);
            }
        }
        
        protected abstract void performSpellCasting();
        
        protected int getCastWarmupTime() {
            return 20;
        }
        
        protected abstract int getCastingTime();
        
        protected abstract int getCastingInterval();
        
        protected abstract SoundEvent getSpellPrepareSound();
        
        protected abstract IllagerSpell getSpell();
    }
}
