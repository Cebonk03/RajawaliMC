/*
 * Decompiled with CFR 0.152.
 */
package org.bukkit.potion;

import com.google.common.base.Preconditions;
import com.google.common.collect.ImmutableMap;
import io.papermc.paper.registry.RegistryKey;
import java.util.Map;
import java.util.NoSuchElementException;
import java.util.Objects;
import org.bukkit.Bukkit;
import org.bukkit.Color;
import org.bukkit.NamespacedKey;
import org.bukkit.configuration.serialization.ConfigurationSerializable;
import org.bukkit.configuration.serialization.SerializableAs;
import org.bukkit.entity.LivingEntity;
import org.bukkit.potion.PotionEffectType;
import org.jetbrains.annotations.ApiStatus;
import org.jetbrains.annotations.Contract;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

@SerializableAs(value="PotionEffect")
public class PotionEffect
implements ConfigurationSerializable {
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
    private static transient /* synthetic */ String daqnqznJvj = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    @ApiStatus.Internal
    public PotionEffect(@NotNull PotionEffectType type, int duration, int amplifier, boolean ambient, boolean particles, boolean icon, @Nullable PotionEffect hiddenEffect) {
        Preconditions.checkArgument(type != null, "effect type cannot be null");
        this.type = type;
        this.duration = duration;
        this.amplifier = amplifier;
        this.ambient = ambient;
        this.particles = particles;
        this.icon = icon;
        this.hiddenEffect = hiddenEffect;
    }

    public PotionEffect(@NotNull PotionEffectType type, int duration, int amplifier, boolean ambient, boolean particles, boolean icon) {
        this(type, duration, amplifier, ambient, particles, icon, null);
    }

    public PotionEffect(@NotNull PotionEffectType type, int duration, int amplifier, boolean ambient, boolean particles) {
        this(type, duration, amplifier, ambient, particles, particles);
    }

    public PotionEffect(@NotNull PotionEffectType type, int duration, int amplifier, boolean ambient) {
        this(type, duration, amplifier, ambient, true);
    }

    public PotionEffect(@NotNull PotionEffectType type, int duration, int amplifier) {
        this(type, duration, amplifier, true);
    }

    public PotionEffect(@NotNull Map<String, Object> map) {
        this(PotionEffect.getEffectType(map), PotionEffect.getInt(map, DURATION), PotionEffect.getInt(map, AMPLIFIER), PotionEffect.getBool(map, AMBIENT, false), PotionEffect.getBool(map, PARTICLES, true), PotionEffect.getBool(map, ICON, PotionEffect.getBool(map, PARTICLES, true)), (PotionEffect)map.get(HIDDEN_EFFECT));
    }

    @NotNull
    public PotionEffect withType(@NotNull PotionEffectType type) {
        return new PotionEffect(type, this.duration, this.amplifier, this.ambient, this.particles, this.icon);
    }

    @NotNull
    public PotionEffect withDuration(int duration) {
        return new PotionEffect(this.type, duration, this.amplifier, this.ambient, this.particles, this.icon);
    }

    @NotNull
    public PotionEffect withAmplifier(int amplifier) {
        return new PotionEffect(this.type, this.duration, amplifier, this.ambient, this.particles, this.icon);
    }

    @NotNull
    public PotionEffect withAmbient(boolean ambient) {
        return new PotionEffect(this.type, this.duration, this.amplifier, ambient, this.particles, this.icon);
    }

    @NotNull
    public PotionEffect withParticles(boolean particles) {
        return new PotionEffect(this.type, this.duration, this.amplifier, this.ambient, particles, this.icon);
    }

    @NotNull
    public PotionEffect withIcon(boolean icon) {
        return new PotionEffect(this.type, this.duration, this.amplifier, this.ambient, this.particles, icon);
    }

    @Nullable
    public PotionEffect getHiddenPotionEffect() {
        return this.hiddenEffect;
    }

    @NotNull
    private static PotionEffectType getEffectType(@NotNull Map<?, ?> map) {
        PotionEffectType effect;
        Object obj = map.get(TYPE);
        if (obj instanceof String) {
            String value = (String)obj;
            effect = Bukkit.getUnsafe().get(RegistryKey.MOB_EFFECT, NamespacedKey.fromString(value));
        } else {
            int type = PotionEffect.getInt(map, TYPE);
            effect = PotionEffectType.getById(type);
        }
        if (effect != null) {
            return effect;
        }
        throw new NoSuchElementException(String.valueOf(map) + " does not contain effect");
    }

    private static int getInt(@NotNull Map<?, ?> map, @NotNull Object key) {
        Object num = map.get(key);
        if (num instanceof Integer) {
            return (Integer)num;
        }
        throw new NoSuchElementException(String.valueOf(map) + " does not contain " + String.valueOf(key));
    }

    private static boolean getBool(@NotNull Map<?, ?> map, @NotNull Object key, boolean def) {
        Object bool = map.get(key);
        if (bool instanceof Boolean) {
            return (Boolean)bool;
        }
        return def;
    }

    @Override
    @NotNull
    public Map<String, Object> serialize() {
        ImmutableMap.Builder<String, String> builder = ImmutableMap.builder().put(TYPE, this.type.getKey().toString()).put(DURATION, (String)((Object)Integer.valueOf(this.duration))).put(AMPLIFIER, (String)((Object)Integer.valueOf(this.amplifier))).put(AMBIENT, (String)((Object)Boolean.valueOf(this.ambient))).put(PARTICLES, (String)((Object)Boolean.valueOf(this.particles))).put(ICON, (String)((Object)Boolean.valueOf(this.icon)));
        if (this.hiddenEffect != null) {
            builder.put(HIDDEN_EFFECT, (String)((Object)this.hiddenEffect));
        }
        return builder.build();
    }

    public boolean apply(@NotNull LivingEntity entity) {
        return entity.addPotionEffect(this);
    }

    public boolean equals(Object obj) {
        if (this == obj) {
            return true;
        }
        if (!(obj instanceof PotionEffect)) {
            return false;
        }
        PotionEffect that = (PotionEffect)obj;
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

    public boolean isShorterThan(@NotNull PotionEffect other) {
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

    @Deprecated(since="1.13")
    @Nullable
    @Contract(value="-> null")
    public Color getColor() {
        return null;
    }

    public boolean hasIcon() {
        return this.icon;
    }

    public int hashCode() {
        int hash = 1;
        hash = hash * 31 + this.type.hashCode();
        hash = hash * 31 + this.amplifier;
        hash = hash * 31 + this.duration;
        hash ^= 0x22222222 >> (this.ambient ? 1 : -1);
        hash ^= 0x22222222 >> (this.particles ? 1 : -1);
        hash ^= 0x22222222 >> (this.icon ? 1 : -1);
        if (this.hiddenEffect != null) {
            hash = hash * 31 + this.hiddenEffect.hashCode();
        }
        return hash;
    }

    public String toString() {
        return "PotionEffect{amplifier=" + this.amplifier + ", duration=" + this.duration + ", type=" + String.valueOf(this.type) + ", ambient=" + this.ambient + ", particles=" + this.particles + ", icon=" + this.icon + ", hiddenEffect=" + String.valueOf(this.hiddenEffect) + "}";
    }
}

