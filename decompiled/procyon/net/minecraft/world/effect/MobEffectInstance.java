// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.effect;

import com.mojang.datafixers.util.Function6;
import net.minecraft.util.ExtraCodecs;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.FriendlyByteBuf;
import com.mojang.serialization.MapCodec;
import com.mojang.logging.LogUtils;
import java.util.function.BiFunction;
import com.mojang.datafixers.kinds.Applicative;
import com.mojang.datafixers.kinds.App;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.google.common.collect.ComparisonChain;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import io.papermc.paper.event.entity.EntityEffectTickEvent;
import org.bukkit.craftbukkit.potion.CraftPotionEffectType;
import com.universeprojects.config.UniverseConfig;
import net.minecraft.server.level.ServerLevel;
import it.unimi.dsi.fastutil.ints.Int2IntFunction;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.world.entity.LivingEntity;
import java.util.function.Function;
import java.util.Optional;
import net.minecraft.util.Mth;
import net.minecraft.core.Holder;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import com.mojang.serialization.Codec;
import org.slf4j.Logger;

public class MobEffectInstance implements Comparable<MobEffectInstance>
{
    private static final Logger LOGGER;
    public static final int INFINITE_DURATION = -1;
    public static final int MIN_AMPLIFIER = 0;
    public static final int MAX_AMPLIFIER = 255;
    public static final Codec<MobEffectInstance> CODEC;
    public static final StreamCodec<RegistryFriendlyByteBuf, MobEffectInstance> STREAM_CODEC;
    private final Holder<MobEffect> effect;
    private int duration;
    private int amplifier;
    private boolean ambient;
    private boolean visible;
    private boolean showIcon;
    public MobEffectInstance hiddenEffect;
    private final BlendState blendState;
    
    public MobEffectInstance(final Holder<MobEffect> effect) {
        this(effect, 0, 0);
    }
    
    public MobEffectInstance(final Holder<MobEffect> effect, final int duration) {
        this(effect, duration, 0);
    }
    
    public MobEffectInstance(final Holder<MobEffect> effect, final int duration, final int amplifier) {
        this(effect, duration, amplifier, false, true);
    }
    
    public MobEffectInstance(final Holder<MobEffect> effect, final int duration, final int amplifier, final boolean ambient, final boolean visible) {
        this(effect, duration, amplifier, ambient, visible, visible);
    }
    
    public MobEffectInstance(final Holder<MobEffect> effect, final int duration, final int amplifier, final boolean ambient, final boolean visible, final boolean showIcon) {
        this(effect, duration, amplifier, ambient, visible, showIcon, null);
    }
    
    public MobEffectInstance(final Holder<MobEffect> effect, final int duration, final int amplifier, final boolean ambient, final boolean visible, final boolean showIcon, final MobEffectInstance hiddenEffect) {
        this.blendState = new BlendState();
        this.effect = effect;
        this.duration = duration;
        this.amplifier = Mth.clamp(amplifier, 0, 255);
        this.ambient = ambient;
        this.visible = visible;
        this.showIcon = showIcon;
        this.hiddenEffect = hiddenEffect;
    }
    
    public MobEffectInstance(final MobEffectInstance other) {
        this.blendState = new BlendState();
        this.effect = other.effect;
        this.setDetailsFrom(other);
    }
    
    private MobEffectInstance(final Holder<MobEffect> effect, final Details details) {
        this(effect, details.duration(), details.amplifier(), details.ambient(), details.showParticles(), details.showIcon(), details.hiddenEffect().map(details1 -> new MobEffectInstance(effect, details1)).orElse(null));
    }
    
    private Details asDetails() {
        return new Details(this.getAmplifier(), this.getDuration(), this.isAmbient(), this.isVisible(), this.showIcon(), Optional.ofNullable(this.hiddenEffect).map((Function<? super MobEffectInstance, ? extends Details>)MobEffectInstance::asDetails));
    }
    
    public float getBlendFactor(final LivingEntity entity, final float delta) {
        return this.blendState.getFactor(entity, delta);
    }
    
    public ParticleOptions getParticleOptions() {
        return this.effect.value().createParticleOptions(this);
    }
    
    void setDetailsFrom(final MobEffectInstance effectInstance) {
        this.duration = effectInstance.duration;
        this.amplifier = effectInstance.amplifier;
        this.ambient = effectInstance.ambient;
        this.visible = effectInstance.visible;
        this.showIcon = effectInstance.showIcon;
    }
    
    public boolean update(final MobEffectInstance other) {
        if (!this.effect.equals(other.effect)) {
            MobEffectInstance.LOGGER.warn("This method should only be called for matching effects!");
        }
        boolean flag = false;
        if (other.amplifier > this.amplifier) {
            if (other.isShorterDurationThan(this)) {
                final MobEffectInstance mobEffectInstance = this.hiddenEffect;
                this.hiddenEffect = new MobEffectInstance(this);
                this.hiddenEffect.hiddenEffect = mobEffectInstance;
            }
            this.amplifier = other.amplifier;
            this.duration = other.duration;
            flag = true;
        }
        else if (this.isShorterDurationThan(other)) {
            if (other.amplifier == this.amplifier) {
                this.duration = other.duration;
                flag = true;
            }
            else if (this.hiddenEffect == null) {
                this.hiddenEffect = new MobEffectInstance(other);
            }
            else {
                this.hiddenEffect.update(other);
            }
        }
        if ((!other.ambient && this.ambient) || flag) {
            this.ambient = other.ambient;
            flag = true;
        }
        if (other.visible != this.visible) {
            this.visible = other.visible;
            flag = true;
        }
        if (other.showIcon != this.showIcon) {
            this.showIcon = other.showIcon;
            flag = true;
        }
        return flag;
    }
    
    public boolean isShorterDurationThan(final MobEffectInstance other) {
        return !this.isInfiniteDuration() && (this.duration < other.duration || other.isInfiniteDuration());
    }
    
    public boolean isInfiniteDuration() {
        return this.duration == -1;
    }
    
    public boolean endsWithin(final int duration) {
        return !this.isInfiniteDuration() && this.duration <= duration;
    }
    
    public MobEffectInstance withScaledDuration(final float scale) {
        final MobEffectInstance mobEffectInstance = new MobEffectInstance(this);
        mobEffectInstance.duration = mobEffectInstance.mapDuration(duration -> Math.max(Mth.floor(duration * scale), 1));
        return mobEffectInstance;
    }
    
    public int mapDuration(final Int2IntFunction mapper) {
        return (!this.isInfiniteDuration() && this.duration != 0) ? mapper.applyAsInt(this.duration) : this.duration;
    }
    
    public Holder<MobEffect> getEffect() {
        return this.effect;
    }
    
    public int getDuration() {
        return this.duration;
    }
    
    public int getAmplifier() {
        return this.amplifier;
    }
    
    public boolean isAmbient() {
        return this.ambient;
    }
    
    public boolean isVisible() {
        return this.visible;
    }
    
    public boolean showIcon() {
        return this.showIcon;
    }
    
    public boolean tickServer(final ServerLevel level, final LivingEntity entity, final Runnable onEffectUpdated) {
        if (!this.hasRemainingDuration()) {
            return false;
        }
        final int i = this.isInfiniteDuration() ? entity.tickCount : this.duration;
        boolean b = false;
        Label_0097: {
            if (UniverseConfig.useCustomRegenerationAlgorithm) {
                final RegenerationMobEffect value = this.effect.value();
                if (value instanceof RegenerationMobEffect) {
                    final RegenerationMobEffect regeneration = value;
                    b = regeneration.shouldApplyEffectTickThisTick(entity, i, this.amplifier);
                    break Label_0097;
                }
            }
            b = this.effect.value().shouldApplyEffectTickThisTick(i, this.amplifier);
        }
        final boolean shouldApplyEffectTickThisTick = b;
        if (shouldApplyEffectTickThisTick && new EntityEffectTickEvent(entity.getBukkitLivingEntity(), CraftPotionEffectType.minecraftHolderToBukkit(this.effect), this.amplifier).callEvent() && !this.effect.value().applyEffectTick(level, entity, this.amplifier)) {
            return false;
        }
        this.tickDownDuration();
        if (this.downgradeToHiddenEffect()) {
            onEffectUpdated.run();
        }
        return this.hasRemainingDuration();
    }
    
    public void tickClient() {
        if (this.hasRemainingDuration()) {
            this.tickDownDuration();
            this.downgradeToHiddenEffect();
        }
        this.blendState.tick(this);
    }
    
    private boolean hasRemainingDuration() {
        return this.isInfiniteDuration() || this.duration > 0;
    }
    
    private void tickDownDuration() {
        if (this.hiddenEffect != null) {
            this.hiddenEffect.tickDownDuration();
        }
        this.duration = this.mapDuration(duration -> duration - 1);
    }
    
    private boolean downgradeToHiddenEffect() {
        if (this.duration == 0 && this.hiddenEffect != null) {
            this.setDetailsFrom(this.hiddenEffect);
            this.hiddenEffect = this.hiddenEffect.hiddenEffect;
            return true;
        }
        return false;
    }
    
    public void onEffectStarted(final LivingEntity entity) {
        this.effect.value().onEffectStarted(entity, this.amplifier);
    }
    
    public void onMobRemoved(final ServerLevel level, final LivingEntity entity, final Entity.RemovalReason reason) {
        this.effect.value().onMobRemoved(level, entity, this.amplifier, reason);
    }
    
    public void onMobHurt(final ServerLevel level, final LivingEntity entity, final DamageSource damageSource, final float amount) {
        this.effect.value().onMobHurt(level, entity, this.amplifier, damageSource, amount);
    }
    
    public String getDescriptionId() {
        return this.effect.value().getDescriptionId();
    }
    
    @Override
    public String toString() {
        String string;
        if (this.amplifier > 0) {
            string = this.getDescriptionId() + " x " + (this.amplifier + 1) + ", Duration: " + this.describeDuration();
        }
        else {
            string = this.getDescriptionId() + ", Duration: " + this.describeDuration();
        }
        if (!this.visible) {
            string += ", Particles: false";
        }
        if (!this.showIcon) {
            string += ", Show Icon: false";
        }
        return string;
    }
    
    private String describeDuration() {
        return this.isInfiniteDuration() ? "infinite" : Integer.toString(this.duration);
    }
    
    @Override
    public boolean equals(final Object other) {
        if (this != other) {
            if (other instanceof final MobEffectInstance mobEffectInstance) {
                if (this.duration == mobEffectInstance.duration && this.amplifier == mobEffectInstance.amplifier && this.ambient == mobEffectInstance.ambient && this.visible == mobEffectInstance.visible && this.showIcon == mobEffectInstance.showIcon && this.effect.equals(mobEffectInstance.effect)) {
                    return true;
                }
            }
            return false;
        }
        return true;
    }
    
    @Override
    public int hashCode() {
        int hashCode = this.effect.hashCode();
        hashCode = 31 * hashCode + this.duration;
        hashCode = 31 * hashCode + this.amplifier;
        hashCode = 31 * hashCode + (this.ambient ? 1 : 0);
        hashCode = 31 * hashCode + (this.visible ? 1 : 0);
        return 31 * hashCode + (this.showIcon ? 1 : 0);
    }
    
    @Override
    public int compareTo(final MobEffectInstance other) {
        final int i = 32147;
        return ((this.getDuration() <= 32147 || other.getDuration() <= 32147) && (!this.isAmbient() || !other.isAmbient())) ? ComparisonChain.start().compareFalseFirst(this.isAmbient(), other.isAmbient()).compareFalseFirst(this.isInfiniteDuration(), other.isInfiniteDuration()).compare(this.getDuration(), other.getDuration()).compare(this.getEffect().value().getColor(), other.getEffect().value().getColor()).result() : ComparisonChain.start().compare(Boolean.valueOf(this.isAmbient()), Boolean.valueOf(other.isAmbient())).compare(this.getEffect().value().getColor(), other.getEffect().value().getColor()).result();
    }
    
    public void onEffectAdded(final LivingEntity livingEntity) {
        this.effect.value().onEffectAdded(livingEntity, this.amplifier);
    }
    
    public boolean is(final Holder<MobEffect> effect) {
        return this.effect.equals(effect);
    }
    
    public void copyBlendState(final MobEffectInstance effectInstance) {
        this.blendState.copyFrom(effectInstance.blendState);
    }
    
    public void skipBlending() {
        this.blendState.setImmediate(this);
    }
    
    static {
        LOGGER = LogUtils.getLogger();
        CODEC = RecordCodecBuilder.create(instance -> instance.group(MobEffect.CODEC.fieldOf("id").forGetter(MobEffectInstance::getEffect), Details.MAP_CODEC.forGetter(MobEffectInstance::asDetails)).apply(instance, MobEffectInstance::new));
        STREAM_CODEC = StreamCodec.composite((StreamCodec<? super RegistryFriendlyByteBuf, Holder<MobEffect>>)MobEffect.STREAM_CODEC, MobEffectInstance::getEffect, (StreamCodec<? super RegistryFriendlyByteBuf, Details>)Details.STREAM_CODEC, MobEffectInstance::asDetails, MobEffectInstance::new);
    }
    
    static class BlendState
    {
        private float factor;
        private float factorPreviousFrame;
        
        public void setImmediate(final MobEffectInstance effectInstance) {
            this.factor = (hasEffect(effectInstance) ? 1.0f : 0.0f);
            this.factorPreviousFrame = this.factor;
        }
        
        public void copyFrom(final BlendState blendState) {
            this.factor = blendState.factor;
            this.factorPreviousFrame = blendState.factorPreviousFrame;
        }
        
        public void tick(final MobEffectInstance effect) {
            this.factorPreviousFrame = this.factor;
            final boolean hasEffect = hasEffect(effect);
            final float f = hasEffect ? 1.0f : 0.0f;
            if (this.factor != f) {
                final MobEffect mobEffect = effect.getEffect().value();
                final int i = hasEffect ? mobEffect.getBlendInDurationTicks() : mobEffect.getBlendOutDurationTicks();
                if (i == 0) {
                    this.factor = f;
                }
                else {
                    final float f2 = 1.0f / i;
                    this.factor += Mth.clamp(f - this.factor, -f2, f2);
                }
            }
        }
        
        private static boolean hasEffect(final MobEffectInstance effect) {
            return !effect.endsWithin(effect.getEffect().value().getBlendOutAdvanceTicks());
        }
        
        public float getFactor(final LivingEntity entity, final float delta) {
            if (entity.isRemoved()) {
                this.factorPreviousFrame = this.factor;
            }
            return Mth.lerp(delta, this.factorPreviousFrame, this.factor);
        }
    }
    
    record Details(int amplifier, int duration, boolean ambient, boolean showParticles, boolean showIcon, Optional<Details> hiddenEffect) {
        public static final MapCodec<Details> MAP_CODEC;
        public static final StreamCodec<FriendlyByteBuf, Details> STREAM_CODEC;
        
        private static Details create(final int amplifier, final int duration, final boolean ambient, final boolean showParticles, final Optional<Boolean> showIcon, final Optional<Details> hiddenEffect) {
            return new Details(amplifier, duration, ambient, showParticles, showIcon.orElse(showParticles), hiddenEffect);
        }
        
        static {
            MAP_CODEC = MapCodec.recursive("MobEffectInstance.Details", codec -> RecordCodecBuilder.mapCodec(instance -> instance.group(ExtraCodecs.UNSIGNED_BYTE.optionalFieldOf("amplifier", 0).forGetter(Details::amplifier), Codec.INT.optionalFieldOf("duration", 0).forGetter(Details::duration), Codec.BOOL.optionalFieldOf("ambient", false).forGetter(Details::ambient), Codec.BOOL.optionalFieldOf("show_particles", true).forGetter(Details::showParticles), Codec.BOOL.optionalFieldOf("show_icon").forGetter(details -> Optional.of(details.showIcon())), codec.optionalFieldOf("hidden_effect").forGetter(Details::hiddenEffect)).apply(instance, Details::create)));
            STREAM_CODEC = StreamCodec.recursive(codec -> StreamCodec.composite((StreamCodec<? super Object, Integer>)ByteBufCodecs.VAR_INT, Details::amplifier, (StreamCodec<? super Object, Integer>)ByteBufCodecs.VAR_INT, Details::duration, (StreamCodec<? super Object, Boolean>)ByteBufCodecs.BOOL, Details::ambient, (StreamCodec<? super Object, Boolean>)ByteBufCodecs.BOOL, Details::showParticles, (StreamCodec<? super Object, Boolean>)ByteBufCodecs.BOOL, Details::showIcon, (StreamCodec<? super Object, Optional>)codec.apply(ByteBufCodecs::increaseDepth).apply(ByteBufCodecs::optional), Details::hiddenEffect, Details::new));
        }
    }
}
