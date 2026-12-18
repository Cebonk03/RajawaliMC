// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.potion;

import org.jetbrains.annotations.Contract;
import org.bukkit.Color;
import java.util.Objects;
import org.bukkit.entity.LivingEntity;
import com.google.common.collect.ImmutableMap;
import java.util.NoSuchElementException;
import org.bukkit.NamespacedKey;
import io.papermc.paper.registry.RegistryKey;
import org.bukkit.Bukkit;
import java.util.Map;
import org.jetbrains.annotations.ApiStatus;
import com.google.common.base.Preconditions;
import org.jetbrains.annotations.Nullable;
import org.jetbrains.annotations.NotNull;
import org.bukkit.configuration.serialization.SerializableAs;
import org.bukkit.configuration.serialization.ConfigurationSerializable;

@SerializableAs("PotionEffect")
public class PotionEffect implements ConfigurationSerializable
{
    public static final int INFINITE_DURATION = -1;
    private static final String HIDDEN_EFFECT = "hidden_effect";
    private static final String AMPLIFIER = "amplifier";
    private static final String DURATION = "duration";
    private static final String TYPE = "effect";
    private static final String AMBIENT = "ambient";
    private static final String PARTICLES = "has-particles";
    private static final String ICON = "has-icon";
    private final int amplifier;
    private final int duration;
    private final PotionEffectType type;
    private final boolean ambient;
    private final boolean particles;
    private final boolean icon;
    private final PotionEffect hiddenEffect;
    
    @ApiStatus.Internal
    public PotionEffect(@NotNull final PotionEffectType type, final int duration, final int amplifier, final boolean ambient, final boolean particles, final boolean icon, @Nullable final PotionEffect hiddenEffect) {
        Preconditions.checkArgument(type != null, (Object)"effect type cannot be null");
        this.type = type;
        this.duration = duration;
        this.amplifier = amplifier;
        this.ambient = ambient;
        this.particles = particles;
        this.icon = icon;
        this.hiddenEffect = hiddenEffect;
    }
    
    public PotionEffect(@NotNull final PotionEffectType type, final int duration, final int amplifier, final boolean ambient, final boolean particles, final boolean icon) {
        this(type, duration, amplifier, ambient, particles, icon, null);
    }
    
    public PotionEffect(@NotNull final PotionEffectType type, final int duration, final int amplifier, final boolean ambient, final boolean particles) {
        this(type, duration, amplifier, ambient, particles, particles);
    }
    
    public PotionEffect(@NotNull final PotionEffectType type, final int duration, final int amplifier, final boolean ambient) {
        this(type, duration, amplifier, ambient, true);
    }
    
    public PotionEffect(@NotNull final PotionEffectType type, final int duration, final int amplifier) {
        this(type, duration, amplifier, true);
    }
    
    public PotionEffect(@NotNull final Map<String, Object> map) {
        this(getEffectType(map), getInt(map, "duration"), getInt(map, "amplifier"), getBool(map, "ambient", false), getBool(map, "has-particles", true), getBool(map, "has-icon", getBool(map, "has-particles", true)), map.get("hidden_effect"));
    }
    
    @NotNull
    public PotionEffect withType(@NotNull final PotionEffectType type) {
        return new PotionEffect(type, this.duration, this.amplifier, this.ambient, this.particles, this.icon);
    }
    
    @NotNull
    public PotionEffect withDuration(final int duration) {
        return new PotionEffect(this.type, duration, this.amplifier, this.ambient, this.particles, this.icon);
    }
    
    @NotNull
    public PotionEffect withAmplifier(final int amplifier) {
        return new PotionEffect(this.type, this.duration, amplifier, this.ambient, this.particles, this.icon);
    }
    
    @NotNull
    public PotionEffect withAmbient(final boolean ambient) {
        return new PotionEffect(this.type, this.duration, this.amplifier, ambient, this.particles, this.icon);
    }
    
    @NotNull
    public PotionEffect withParticles(final boolean particles) {
        return new PotionEffect(this.type, this.duration, this.amplifier, this.ambient, particles, this.icon);
    }
    
    @NotNull
    public PotionEffect withIcon(final boolean icon) {
        return new PotionEffect(this.type, this.duration, this.amplifier, this.ambient, this.particles, icon);
    }
    
    @Nullable
    public PotionEffect getHiddenPotionEffect() {
        return this.hiddenEffect;
    }
    
    @NotNull
    private static PotionEffectType getEffectType(@NotNull final Map<?, ?> map) {
        final Object value2 = map.get("effect");
        PotionEffectType effect;
        if (value2 instanceof final String value) {
            effect = Bukkit.getUnsafe().get(RegistryKey.MOB_EFFECT, NamespacedKey.fromString(value));
        }
        else {
            final int type = getInt(map, "effect");
            effect = PotionEffectType.getById(type);
        }
        if (effect != null) {
            return effect;
        }
        throw new NoSuchElementException(String.valueOf(map) + " does not contain effect");
    }
    
    private static int getInt(@NotNull final Map<?, ?> map, @NotNull final Object key) {
        final Object num = map.get(key);
        if (num instanceof Integer) {
            return (int)num;
        }
        throw new NoSuchElementException(String.valueOf(map) + " does not contain " + String.valueOf(key));
    }
    
    private static boolean getBool(@NotNull final Map<?, ?> map, @NotNull final Object key, final boolean def) {
        final Object bool = map.get(key);
        if (bool instanceof Boolean) {
            return (boolean)bool;
        }
        return def;
    }
    
    @NotNull
    @Override
    public Map<String, Object> serialize() {
        final ImmutableMap.Builder<String, Object> builder = (ImmutableMap.Builder<String, Object>)ImmutableMap.builder().put("effect", this.type.getKey().toString()).put("duration", (String)this.duration).put("amplifier", (String)this.amplifier).put("ambient", (String)this.ambient).put("has-particles", (String)this.particles).put("has-icon", (String)this.icon);
        if (this.hiddenEffect != null) {
            builder.put("hidden_effect", this.hiddenEffect);
        }
        return builder.build();
    }
    
    public boolean apply(@NotNull final LivingEntity entity) {
        return entity.addPotionEffect(this);
    }
    
    @Override
    public boolean equals(final Object obj) {
        if (this == obj) {
            return true;
        }
        if (!(obj instanceof PotionEffect)) {
            return false;
        }
        final PotionEffect that = (PotionEffect)obj;
        return this.type.equals(that.type) && this.ambient == that.ambient && this.amplifier == that.amplifier && this.duration == that.duration && this.particles == that.particles && this.icon == that.icon && Objects.equals(this.hiddenEffect, that.hiddenEffect);
    }
    
    public int getAmplifier() {
        return this.amplifier;
    }
    
    public int getDuration() {
        return this.duration;
    }
    
    public boolean isInfinite() {
        return this.duration == -1;
    }
    
    public boolean isShorterThan(@NotNull final PotionEffect other) {
        return !this.isInfinite() && (this.duration < other.duration || other.isInfinite());
    }
    
    @NotNull
    public PotionEffectType getType() {
        return this.type;
    }
    
    public boolean isAmbient() {
        return this.ambient;
    }
    
    public boolean hasParticles() {
        return this.particles;
    }
    
    @Deprecated(since = "1.13")
    @Nullable
    @Contract("-> null")
    public Color getColor() {
        return null;
    }
    
    public boolean hasIcon() {
        return this.icon;
    }
    
    @Override
    public int hashCode() {
        int hash = 1;
        hash = hash * 31 + this.type.hashCode();
        hash = hash * 31 + this.amplifier;
        hash = hash * 31 + this.duration;
        hash ^= 572662306 >> (this.ambient ? 1 : -1);
        hash ^= 572662306 >> (this.particles ? 1 : -1);
        hash ^= 572662306 >> (this.icon ? 1 : -1);
        if (this.hiddenEffect != null) {
            hash = hash * 31 + this.hiddenEffect.hashCode();
        }
        return hash;
    }
    
    @Override
    public String toString() {
        return "PotionEffect{amplifier=" + this.amplifier + ", duration=" + this.duration + ", type=" + String.valueOf(this.type) + ", ambient=" + this.ambient + ", particles=" + this.particles + ", icon=" + this.icon + ", hiddenEffect=" + String.valueOf(this.hiddenEffect);
    }
}
