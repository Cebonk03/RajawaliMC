// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.effect;

import net.minecraft.util.Mth;
import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceKey;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.flag.FeatureFlag;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import java.util.Iterator;
import net.minecraft.world.entity.ai.attributes.AttributeMap;
import java.util.function.BiConsumer;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.resources.Identifier;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Util;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.damagesource.DamageSource;
import io.papermc.paper.event.entity.EntityEffectTickEvent;
import org.bukkit.craftbukkit.potion.CraftPotionEffectType;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.core.particles.ColorParticleOption;
import net.minecraft.util.ARGB;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.world.flag.FeatureFlags;
import it.unimi.dsi.fastutil.objects.Object2ObjectOpenHashMap;
import net.minecraft.world.flag.FeatureFlagSet;
import net.minecraft.sounds.SoundEvent;
import java.util.Optional;
import net.minecraft.core.particles.ParticleOptions;
import java.util.function.Function;
import net.minecraft.world.entity.ai.attributes.Attribute;
import java.util.Map;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.core.Holder;
import com.mojang.serialization.Codec;
import net.minecraft.world.flag.FeatureElement;

public class MobEffect implements FeatureElement
{
    public static final Codec<Holder<MobEffect>> CODEC;
    public static final StreamCodec<RegistryFriendlyByteBuf, Holder<MobEffect>> STREAM_CODEC;
    private static final int AMBIENT_ALPHA;
    public final Map<Holder<Attribute>, AttributeTemplate> attributeModifiers;
    private final MobEffectCategory category;
    private final int color;
    private final Function<MobEffectInstance, ParticleOptions> particleFactory;
    private String descriptionId;
    private int blendInDurationTicks;
    private int blendOutDurationTicks;
    private int blendOutAdvanceTicks;
    private Optional<SoundEvent> soundOnAdded;
    private FeatureFlagSet requiredFeatures;
    
    protected MobEffect(final MobEffectCategory category, final int color) {
        this.attributeModifiers = new Object2ObjectOpenHashMap<Holder<Attribute>, AttributeTemplate>();
        this.soundOnAdded = Optional.empty();
        this.requiredFeatures = FeatureFlags.VANILLA_SET;
        this.category = category;
        this.color = color;
        this.particleFactory = (Function<MobEffectInstance, ParticleOptions>)(effect -> {
            final int i = effect.isAmbient() ? MobEffect.AMBIENT_ALPHA : 255;
            return ColorParticleOption.create(ParticleTypes.ENTITY_EFFECT, ARGB.color(i, color));
        });
    }
    
    protected MobEffect(final MobEffectCategory category, final int color, final ParticleOptions particle) {
        this.attributeModifiers = new Object2ObjectOpenHashMap<Holder<Attribute>, AttributeTemplate>();
        this.soundOnAdded = Optional.empty();
        this.requiredFeatures = FeatureFlags.VANILLA_SET;
        this.category = category;
        this.color = color;
        this.particleFactory = (Function<MobEffectInstance, ParticleOptions>)(effect -> particle);
    }
    
    public int getBlendInDurationTicks() {
        return this.blendInDurationTicks;
    }
    
    public int getBlendOutDurationTicks() {
        return this.blendOutDurationTicks;
    }
    
    public int getBlendOutAdvanceTicks() {
        return this.blendOutAdvanceTicks;
    }
    
    public boolean applyEffectTick(final ServerLevel level, final LivingEntity entity, final int amplifier) {
        return true;
    }
    
    public void applyInstantenousEffect(final ServerLevel level, final Entity source, final Entity indirectSource, final LivingEntity entity, final int amplifier, final double health) {
        if (!new EntityEffectTickEvent(entity.getBukkitLivingEntity(), CraftPotionEffectType.minecraftToBukkit(this), amplifier).callEvent()) {
            return;
        }
        this.applyEffectTick(level, entity, amplifier);
    }
    
    public boolean shouldApplyEffectTickThisTick(final int duration, final int amplifier) {
        return false;
    }
    
    public void onEffectStarted(final LivingEntity entity, final int amplifier) {
    }
    
    public void onEffectAdded(final LivingEntity entity, final int amplifier) {
        this.soundOnAdded.ifPresent(sound -> entity.level().playSound(null, entity.getX(), entity.getY(), entity.getZ(), sound, entity.getSoundSource(), 1.0f, 1.0f));
    }
    
    public void onMobRemoved(final ServerLevel level, final LivingEntity entity, final int amplifier, final Entity.RemovalReason reason) {
    }
    
    public void onMobHurt(final ServerLevel level, final LivingEntity entity, final int amplifier, final DamageSource damageSource, final float amount) {
    }
    
    public boolean isInstantenous() {
        return false;
    }
    
    protected String getOrCreateDescriptionId() {
        if (this.descriptionId == null) {
            this.descriptionId = Util.makeDescriptionId("effect", BuiltInRegistries.MOB_EFFECT.getKey(this));
        }
        return this.descriptionId;
    }
    
    public String getDescriptionId() {
        return this.getOrCreateDescriptionId();
    }
    
    public Component getDisplayName() {
        return Component.translatable(this.getDescriptionId());
    }
    
    public MobEffectCategory getCategory() {
        return this.category;
    }
    
    public int getColor() {
        return this.color;
    }
    
    public MobEffect addAttributeModifier(final Holder<Attribute> attribute, final Identifier id, final double amount, final AttributeModifier.Operation operation) {
        this.attributeModifiers.put(attribute, new AttributeTemplate(id, amount, operation));
        return this;
    }
    
    public MobEffect setBlendDuration(final int blendDuration) {
        return this.setBlendDuration(blendDuration, blendDuration, blendDuration);
    }
    
    public MobEffect setBlendDuration(final int blendInDurationTicks, final int blendOutDurationTicks, final int blendOutAdvanceTicks) {
        this.blendInDurationTicks = blendInDurationTicks;
        this.blendOutDurationTicks = blendOutDurationTicks;
        this.blendOutAdvanceTicks = blendOutAdvanceTicks;
        return this;
    }
    
    public void createModifiers(final int amplifier, final BiConsumer<Holder<Attribute>, AttributeModifier> output) {
        this.attributeModifiers.forEach((holder, attributeTemplate) -> output.accept(holder, attributeTemplate.create(amplifier)));
    }
    
    public void removeAttributeModifiers(final AttributeMap attributeMap) {
        for (final Map.Entry<Holder<Attribute>, AttributeTemplate> entry : this.attributeModifiers.entrySet()) {
            final AttributeInstance instance = attributeMap.getInstance(entry.getKey());
            if (instance != null) {
                instance.removeModifier(entry.getValue().id());
            }
        }
    }
    
    public void addAttributeModifiers(final AttributeMap attributeMap, final int amplifier) {
        for (final Map.Entry<Holder<Attribute>, AttributeTemplate> entry : this.attributeModifiers.entrySet()) {
            final AttributeInstance instance = attributeMap.getInstance(entry.getKey());
            if (instance != null) {
                instance.removeModifier(entry.getValue().id());
                instance.addPermanentModifier(entry.getValue().create(amplifier));
            }
        }
    }
    
    public boolean isBeneficial() {
        return this.category == MobEffectCategory.BENEFICIAL;
    }
    
    public ParticleOptions createParticleOptions(final MobEffectInstance effect) {
        return this.particleFactory.apply(effect);
    }
    
    public MobEffect withSoundOnAdded(final SoundEvent sound) {
        this.soundOnAdded = Optional.of(sound);
        return this;
    }
    
    public MobEffect requiredFeatures(final FeatureFlag... requiredFeatures) {
        this.requiredFeatures = FeatureFlags.REGISTRY.subset(requiredFeatures);
        return this;
    }
    
    @Override
    public FeatureFlagSet requiredFeatures() {
        return this.requiredFeatures;
    }
    
    static {
        CODEC = BuiltInRegistries.MOB_EFFECT.holderByNameCodec();
        STREAM_CODEC = ByteBufCodecs.holderRegistry((ResourceKey<? extends Registry<MobEffect>>)Registries.MOB_EFFECT);
        AMBIENT_ALPHA = Mth.floor(38.25f);
    }
    
    record AttributeTemplate(Identifier id, double amount, AttributeModifier.Operation operation) {
        public AttributeModifier create(final int level) {
            return new AttributeModifier(this.id, this.amount * (level + 1), this.operation);
        }
    }
}
