// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.craftbukkit.inventory;

import net.minecraft.core.component.DataComponents;
import org.bukkit.inventory.meta.Repairable;
import org.bukkit.inventory.meta.Damageable;
import org.bukkit.inventory.meta.ItemMeta;
import com.google.common.collect.Lists;
import com.google.common.collect.ImmutableMap;
import java.util.Objects;
import com.google.common.collect.ImmutableList;
import java.util.Iterator;
import com.google.common.base.Preconditions;
import org.bukkit.potion.PotionEffect;
import java.util.Map;
import org.bukkit.potion.PotionEffectType;
import org.bukkit.craftbukkit.potion.CraftPotionEffectType;
import net.minecraft.core.component.DataComponentType;
import java.util.Set;
import net.minecraft.core.component.DataComponentPatch;
import java.util.Collection;
import java.util.ArrayList;
import io.papermc.paper.potion.SuspiciousEffectEntry;
import java.util.List;
import net.minecraft.world.item.component.SuspiciousStewEffects;
import org.bukkit.configuration.serialization.DelegateDeserialization;
import org.bukkit.inventory.meta.SuspiciousStewMeta;

@DelegateDeserialization(SerializableMeta.class)
public class CraftMetaSuspiciousStew extends CraftMetaItem implements SuspiciousStewMeta
{
    static final ItemMetaKeyType<SuspiciousStewEffects> EFFECTS;
    private List<SuspiciousEffectEntry> customEffects;
    
    CraftMetaSuspiciousStew(final CraftMetaItem meta) {
        super(meta);
        if (meta instanceof final CraftMetaSuspiciousStew suspiciousStewMeta) {
            if (suspiciousStewMeta.hasCustomEffects()) {
                this.customEffects = new ArrayList<SuspiciousEffectEntry>(suspiciousStewMeta.customEffects);
            }
        }
    }
    
    CraftMetaSuspiciousStew(final DataComponentPatch tag, final Set<DataComponentType<?>> extraHandledDcts) {
        super(tag, extraHandledDcts);
        CraftMetaItem.getOrEmpty(tag, CraftMetaSuspiciousStew.EFFECTS).ifPresent(suspiciousStewEffects -> {
            final List<SuspiciousStewEffects.Entry> list = suspiciousStewEffects.effects();
            final int length = list.size();
            this.customEffects = new ArrayList<SuspiciousEffectEntry>(length);
            for (int i = 0; i < length; ++i) {
                final SuspiciousStewEffects.Entry effect = list.get(i);
                final PotionEffectType type = CraftPotionEffectType.minecraftHolderToBukkit(effect.effect());
                if (type != null) {
                    final int duration = effect.duration();
                    this.customEffects.add(SuspiciousEffectEntry.create(type, duration));
                }
            }
        });
    }
    
    CraftMetaSuspiciousStew(final Map<String, Object> map) {
        super(map);
        final Iterable<?> rawEffectList = SerializableMeta.getObject(Iterable.class, map, ((ItemMetaKey)CraftMetaSuspiciousStew.EFFECTS).BUKKIT, true);
        if (rawEffectList == null) {
            return;
        }
        for (final Object obj : rawEffectList) {
            Preconditions.checkArgument(obj instanceof PotionEffect, "Object (%s) in effect list is not valid", obj.getClass());
            this.addCustomEffect((PotionEffect)obj, true);
        }
    }
    
    @Override
    void applyToItem(final Applicator tag) {
        super.applyToItem(tag);
        if (this.customEffects != null) {
            final List<SuspiciousStewEffects.Entry> effectList = new ArrayList<SuspiciousStewEffects.Entry>();
            for (final SuspiciousEffectEntry effect : this.customEffects) {
                effectList.add(new SuspiciousStewEffects.Entry(CraftPotionEffectType.bukkitToMinecraftHolder(effect.effect()), effect.duration()));
            }
            tag.put(CraftMetaSuspiciousStew.EFFECTS, new SuspiciousStewEffects(effectList));
        }
    }
    
    @Override
    boolean isEmpty() {
        return super.isEmpty() && this.isStewEmpty();
    }
    
    boolean isStewEmpty() {
        return !this.hasCustomEffects();
    }
    
    @Override
    public CraftMetaSuspiciousStew clone() {
        final CraftMetaSuspiciousStew clone = (CraftMetaSuspiciousStew)super.clone();
        if (this.customEffects != null) {
            clone.customEffects = new ArrayList<SuspiciousEffectEntry>(this.customEffects);
        }
        return clone;
    }
    
    @Override
    public boolean hasCustomEffects() {
        return this.customEffects != null;
    }
    
    @Override
    public List<PotionEffect> getCustomEffects() {
        if (this.hasCustomEffects()) {
            return this.customEffects.stream().map(suspiciousEffectEntry -> suspiciousEffectEntry.effect().createEffect(suspiciousEffectEntry.duration(), 0)).toList();
        }
        return (List<PotionEffect>)ImmutableList.of();
    }
    
    @Override
    public boolean addCustomEffect(final PotionEffect effect, final boolean overwrite) {
        Preconditions.checkArgument(effect != null, (Object)"Potion effect cannot be null");
        return this.addCustomEffect(SuspiciousEffectEntry.create(effect.getType(), effect.getDuration()), overwrite);
    }
    
    @Override
    public boolean addCustomEffect(final SuspiciousEffectEntry suspiciousEffectEntry, final boolean overwrite) {
        Preconditions.checkArgument(suspiciousEffectEntry != null, (Object)"Suspicious effect entry cannot be null");
        if (this.hasCustomEffects()) {
            final List<SuspiciousEffectEntry> matchingEffects = this.customEffects.stream().filter(entry -> entry.effect() == suspiciousEffectEntry.effect()).toList();
            if (!matchingEffects.isEmpty()) {
                if (!overwrite) {
                    return false;
                }
                boolean foundMatchingDuration = false;
                boolean mutated = false;
                for (final SuspiciousEffectEntry matchingEffect : matchingEffects) {
                    if (matchingEffect.duration() != suspiciousEffectEntry.duration()) {
                        this.customEffects.remove(suspiciousEffectEntry);
                        mutated = true;
                    }
                    else {
                        foundMatchingDuration = true;
                    }
                }
                if (foundMatchingDuration && !mutated) {
                    return false;
                }
                if (!foundMatchingDuration) {
                    this.customEffects.add(suspiciousEffectEntry);
                }
                return true;
            }
        }
        if (this.customEffects == null) {
            this.customEffects = new ArrayList<SuspiciousEffectEntry>();
        }
        this.customEffects.add(suspiciousEffectEntry);
        return true;
    }
    
    @Override
    public boolean removeCustomEffect(final PotionEffectType type) {
        Preconditions.checkArgument(type != null, (Object)"Potion effect type cannot be null");
        if (!this.hasCustomEffects()) {
            return false;
        }
        boolean changed = false;
        final Iterator<SuspiciousEffectEntry> iterator = this.customEffects.iterator();
        while (iterator.hasNext()) {
            final SuspiciousEffectEntry effect = iterator.next();
            if (type.equals(effect.effect())) {
                iterator.remove();
                changed = true;
            }
        }
        if (this.customEffects.isEmpty()) {
            this.customEffects = null;
        }
        return changed;
    }
    
    @Override
    public boolean hasCustomEffect(final PotionEffectType type) {
        Preconditions.checkArgument(type != null, (Object)"Potion effect type cannot be null");
        return this.indexOfEffect(type) != -1;
    }
    
    private int indexOfEffect(final PotionEffectType type) {
        if (!this.hasCustomEffects()) {
            return -1;
        }
        for (int i = 0; i < this.customEffects.size(); ++i) {
            if (this.customEffects.get(i).effect().equals(type)) {
                return i;
            }
        }
        return -1;
    }
    
    @Override
    public boolean clearCustomEffects() {
        final boolean changed = this.hasCustomEffects();
        this.customEffects = null;
        return changed;
    }
    
    @Override
    int applyHash() {
        int hash;
        final int original = hash = super.applyHash();
        if (this.hasCustomEffects()) {
            hash = 73 * hash + this.customEffects.hashCode();
        }
        return (original != hash) ? (CraftMetaSuspiciousStew.class.hashCode() ^ hash) : hash;
    }
    
    @Override
    boolean equalsCommon(final CraftMetaItem meta) {
        if (!super.equalsCommon(meta)) {
            return false;
        }
        if (meta instanceof final CraftMetaSuspiciousStew other) {
            return Objects.equals(this.customEffects, other.customEffects);
        }
        return true;
    }
    
    @Override
    boolean notUncommon(final CraftMetaItem meta) {
        return super.notUncommon(meta) && (meta instanceof CraftMetaSuspiciousStew || this.isStewEmpty());
    }
    
    @Override
    ImmutableMap.Builder<String, Object> serialize(final ImmutableMap.Builder<String, Object> builder) {
        super.serialize(builder);
        if (this.hasCustomEffects()) {
            builder.put(((ItemMetaKey)CraftMetaSuspiciousStew.EFFECTS).BUKKIT, ImmutableList.copyOf((Collection<?>)Lists.transform(this.customEffects, s -> new PotionEffect(s.effect(), s.duration(), 0))));
        }
        return builder;
    }
    
    static {
        EFFECTS = new ItemMetaKeyType<SuspiciousStewEffects>(DataComponents.SUSPICIOUS_STEW_EFFECTS, "effects");
    }
}
