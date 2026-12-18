// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.craftbukkit.inventory;

import net.minecraft.core.component.DataComponents;
import org.bukkit.inventory.meta.Repairable;
import org.bukkit.inventory.meta.Damageable;
import org.bukkit.inventory.meta.ItemMeta;
import com.google.common.collect.ImmutableList;
import com.google.common.collect.ImmutableMap;
import java.util.Objects;
import java.util.Iterator;
import com.google.common.base.Preconditions;
import it.unimi.dsi.fastutil.ints.IntListIterator;
import it.unimi.dsi.fastutil.ints.IntList;
import org.bukkit.Color;
import java.util.Map;
import net.minecraft.world.item.component.FireworkExplosion;
import net.minecraft.core.component.DataComponentType;
import java.util.Set;
import net.minecraft.core.component.DataComponentPatch;
import java.util.Collection;
import java.util.ArrayList;
import org.bukkit.FireworkEffect;
import java.util.List;
import net.minecraft.world.item.component.Fireworks;
import org.bukkit.configuration.serialization.DelegateDeserialization;
import org.bukkit.inventory.meta.FireworkMeta;

@DelegateDeserialization(SerializableMeta.class)
public class CraftMetaFirework extends CraftMetaItem implements FireworkMeta
{
    static final ItemMetaKeyType<Fireworks> FIREWORKS;
    static final ItemMetaKey FLIGHT;
    static final ItemMetaKey EXPLOSIONS;
    private List<FireworkEffect> effects;
    public Integer power;
    
    CraftMetaFirework(final CraftMetaItem meta) {
        super(meta);
        if (meta instanceof final CraftMetaFirework that) {
            this.power = that.power;
            if (that.effects != null) {
                this.effects = new ArrayList<FireworkEffect>(that.effects);
            }
        }
    }
    
    CraftMetaFirework(final DataComponentPatch tag, final Set<DataComponentType<?>> extraHandledDcts) {
        super(tag, extraHandledDcts);
        CraftMetaItem.getOrEmpty(tag, CraftMetaFirework.FIREWORKS).ifPresent(fireworks -> {
            this.power = fireworks.flightDuration();
            final List<FireworkExplosion> fireworkEffects = fireworks.explosions();
            final ArrayList<FireworkEffect> effects2 = new ArrayList<FireworkEffect>(fireworkEffects.size());
            this.effects = effects2;
            final List<FireworkEffect> effects = effects2;
            for (int i = 0; i < fireworkEffects.size(); ++i) {
                try {
                    effects.add(getEffect(fireworkEffects.get(i)));
                }
                catch (final IllegalArgumentException ex) {}
            }
        });
    }
    
    CraftMetaFirework(final Map<String, Object> map) {
        super(map);
        final Integer power = SerializableMeta.getObject(Integer.class, map, CraftMetaFirework.FLIGHT.BUKKIT, true);
        if (power != null) {
            this.power = power;
        }
        final Iterable<?> effects = SerializableMeta.getObject(Iterable.class, map, CraftMetaFirework.EXPLOSIONS.BUKKIT, true);
        this.safelyAddEffects(effects, false);
    }
    
    public static FireworkEffect getEffect(final FireworkExplosion explosion) {
        final FireworkEffect.Builder effect = FireworkEffect.builder().flicker(explosion.hasTwinkle()).trail(explosion.hasTrail()).with(getEffectType(explosion.shape()));
        final IntList colors = explosion.colors();
        for (final int color : colors) {
            effect.withColor(Color.fromRGB(color & 0xFFFFFF));
        }
        for (final int color : explosion.fadeColors()) {
            effect.withFade(Color.fromRGB(color & 0xFFFFFF));
        }
        return effect.build();
    }
    
    public static FireworkExplosion getExplosion(final FireworkEffect effect) {
        final IntList colors = addColors(effect.getColors());
        final IntList fadeColors = addColors(effect.getFadeColors());
        return new FireworkExplosion(getNBT(effect.getType()), colors, fadeColors, effect.hasTrail(), effect.hasFlicker());
    }
    
    public static FireworkExplosion.Shape getNBT(final FireworkEffect.Type type) {
        switch (type) {
            case BALL: {
                return FireworkExplosion.Shape.SMALL_BALL;
            }
            case BALL_LARGE: {
                return FireworkExplosion.Shape.LARGE_BALL;
            }
            case STAR: {
                return FireworkExplosion.Shape.STAR;
            }
            case CREEPER: {
                return FireworkExplosion.Shape.CREEPER;
            }
            case BURST: {
                return FireworkExplosion.Shape.BURST;
            }
            default: {
                throw new IllegalArgumentException("Unknown effect type " + String.valueOf(type));
            }
        }
    }
    
    static FireworkEffect.Type getEffectType(final FireworkExplosion.Shape nbt) {
        switch (nbt) {
            case SMALL_BALL: {
                return FireworkEffect.Type.BALL;
            }
            case LARGE_BALL: {
                return FireworkEffect.Type.BALL_LARGE;
            }
            case STAR: {
                return FireworkEffect.Type.STAR;
            }
            case CREEPER: {
                return FireworkEffect.Type.CREEPER;
            }
            case BURST: {
                return FireworkEffect.Type.BURST;
            }
            default: {
                throw new IllegalArgumentException("Unknown effect type " + String.valueOf(nbt));
            }
        }
    }
    
    @Override
    public boolean hasEffects() {
        return this.effects != null && !this.effects.isEmpty();
    }
    
    void safelyAddEffects(final Iterable<?> collection, final boolean throwOnOversize) {
        if (collection == null || (collection instanceof Collection && ((Collection)collection).isEmpty())) {
            return;
        }
        List<FireworkEffect> effects = this.effects;
        if (effects == null) {
            final ArrayList<FireworkEffect> effects2 = new ArrayList<FireworkEffect>();
            this.effects = effects2;
            effects = effects2;
        }
        for (final Object obj : collection) {
            Preconditions.checkArgument(obj instanceof FireworkEffect, "%s in %s is not a FireworkEffect", obj, collection);
            if (effects.size() + 1 > 256) {
                if (throwOnOversize) {
                    throw new IllegalArgumentException("Cannot have more than 256 firework effects");
                }
                continue;
            }
            else {
                effects.add((FireworkEffect)obj);
            }
        }
    }
    
    @Override
    void applyToItem(final Applicator tag) {
        super.applyToItem(tag);
        if (this.isFireworkEmpty()) {
            return;
        }
        final List<FireworkExplosion> effects = new ArrayList<FireworkExplosion>();
        if (this.hasEffects()) {
            for (final FireworkEffect effect : this.effects) {
                effects.add(getExplosion(effect));
            }
        }
        tag.put(CraftMetaFirework.FIREWORKS, new Fireworks(this.getPower(), effects));
    }
    
    static IntList addColors(final List<Color> colors) {
        if (colors.isEmpty()) {
            return IntList.of();
        }
        final int[] colorArray = new int[colors.size()];
        int i = 0;
        for (final Color color : colors) {
            colorArray[i++] = color.asRGB();
        }
        return IntList.of(colorArray);
    }
    
    @Override
    boolean isEmpty() {
        return super.isEmpty() && this.isFireworkEmpty();
    }
    
    boolean isFireworkEmpty() {
        return this.effects == null && !this.hasPower();
    }
    
    @Override
    public boolean hasPower() {
        return this.power != null;
    }
    
    @Override
    boolean equalsCommon(final CraftMetaItem meta) {
        if (!super.equalsCommon(meta)) {
            return false;
        }
        if (meta instanceof final CraftMetaFirework other) {
            return Objects.equals(this.power, other.power) && Objects.equals(this.effects, other.effects);
        }
        return true;
    }
    
    @Override
    boolean notUncommon(final CraftMetaItem meta) {
        return super.notUncommon(meta) && (meta instanceof CraftMetaFirework || this.isFireworkEmpty());
    }
    
    @Override
    int applyHash() {
        int hash;
        final int original = hash = super.applyHash();
        if (this.hasPower()) {
            hash = 61 * hash + this.power;
        }
        if (this.effects != null) {
            hash = 61 * hash + 13 * this.effects.hashCode();
        }
        return (hash != original) ? (CraftMetaFirework.class.hashCode() ^ hash) : hash;
    }
    
    @Override
    ImmutableMap.Builder<String, Object> serialize(final ImmutableMap.Builder<String, Object> builder) {
        super.serialize(builder);
        if (this.effects != null) {
            builder.put(CraftMetaFirework.EXPLOSIONS.BUKKIT, ImmutableList.copyOf((Collection<?>)this.effects));
        }
        if (this.hasPower()) {
            builder.put(CraftMetaFirework.FLIGHT.BUKKIT, this.power);
        }
        return builder;
    }
    
    @Override
    public CraftMetaFirework clone() {
        final CraftMetaFirework meta = (CraftMetaFirework)super.clone();
        if (this.effects != null) {
            meta.effects = new ArrayList<FireworkEffect>(this.effects);
        }
        return meta;
    }
    
    @Override
    public void addEffect(final FireworkEffect effect) {
        Preconditions.checkArgument(effect != null, (Object)"FireworkEffect cannot be null");
        Preconditions.checkArgument(this.effects == null || this.effects.size() + 1 <= 256, "cannot have more than %s firework effects", 256);
        if (this.effects == null) {
            this.effects = new ArrayList<FireworkEffect>();
        }
        this.effects.add(effect);
    }
    
    @Override
    public void addEffects(final FireworkEffect... effects) {
        Preconditions.checkArgument(effects != null, (Object)"effects cannot be null");
        final int initialSize = (this.effects == null) ? 0 : this.effects.size();
        Preconditions.checkArgument(initialSize + effects.length <= 256, "Cannot have more than %s firework effects", 256);
        if (effects.length == 0) {
            return;
        }
        List<FireworkEffect> list = this.effects;
        if (list == null) {
            final ArrayList<FireworkEffect> effects2 = new ArrayList<FireworkEffect>();
            this.effects = effects2;
            list = effects2;
        }
        for (final FireworkEffect effect : effects) {
            Preconditions.checkArgument(effect != null, (Object)"effects cannot contain null FireworkEffect");
            list.add(effect);
        }
    }
    
    @Override
    public void addEffects(final Iterable<FireworkEffect> effects) {
        Preconditions.checkArgument(effects != null, (Object)"effects cannot be null");
        this.safelyAddEffects(effects, true);
    }
    
    @Override
    public List<FireworkEffect> getEffects() {
        return (List<FireworkEffect>)((this.effects == null) ? ImmutableList.of() : ImmutableList.copyOf((Collection<?>)this.effects));
    }
    
    @Override
    public int getEffectsSize() {
        return (this.effects == null) ? 0 : this.effects.size();
    }
    
    @Override
    public void removeEffect(final int index) {
        if (this.effects == null) {
            throw new IndexOutOfBoundsException("Index: " + index + ", Size: 0");
        }
        this.effects.remove(index);
    }
    
    @Override
    public void clearEffects() {
        this.effects = null;
    }
    
    @Override
    public int getPower() {
        return this.hasPower() ? this.power : 0;
    }
    
    @Override
    public void setPower(final int power) {
        Preconditions.checkArgument(power >= 0, "power cannot be less than zero: %s", power);
        Preconditions.checkArgument(power <= 255, "power cannot be more than 255: %s", power);
        this.power = power;
    }
    
    static {
        FIREWORKS = new ItemMetaKeyType<Fireworks>(DataComponents.FIREWORKS, "Fireworks");
        FLIGHT = new ItemMetaKey("power");
        EXPLOSIONS = new ItemMetaKey("firework-effects");
    }
}
