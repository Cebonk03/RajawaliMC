// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.craftbukkit.inventory;

import net.minecraft.core.component.DataComponents;
import org.bukkit.inventory.meta.Repairable;
import org.bukkit.inventory.meta.Damageable;
import org.bukkit.inventory.meta.ItemMeta;
import com.google.common.collect.ImmutableMap;
import java.util.Objects;
import com.google.common.base.Function;
import com.google.common.collect.Collections2;
import org.jetbrains.annotations.NotNull;
import com.google.common.collect.ImmutableList;
import org.bukkit.craftbukkit.potion.CraftPotionUtil;
import org.bukkit.potion.PotionData;
import java.util.Optional;
import java.util.Iterator;
import com.google.common.base.Preconditions;
import org.bukkit.Color;
import java.util.Map;
import org.bukkit.potion.PotionEffectType;
import org.bukkit.craftbukkit.potion.CraftPotionEffectType;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.item.alchemy.Potion;
import net.minecraft.core.Holder;
import org.bukkit.craftbukkit.potion.CraftPotionType;
import net.minecraft.core.component.DataComponentType;
import java.util.Set;
import net.minecraft.core.component.DataComponentPatch;
import java.util.Collection;
import java.util.ArrayList;
import org.bukkit.potion.PotionEffect;
import java.util.List;
import org.bukkit.potion.PotionType;
import net.minecraft.world.item.alchemy.PotionContents;
import org.bukkit.configuration.serialization.DelegateDeserialization;
import org.bukkit.inventory.meta.PotionMeta;

@DelegateDeserialization(SerializableMeta.class)
class CraftMetaPotion extends CraftMetaItem implements PotionMeta
{
    static final ItemMetaKeyType<PotionContents> POTION_CONTENTS;
    static final ItemMetaKey POTION_EFFECTS;
    static final ItemMetaKey POTION_COLOR;
    static final ItemMetaKey CUSTOM_NAME;
    static final ItemMetaKey DEFAULT_POTION;
    private PotionType type;
    private List<PotionEffect> customEffects;
    private Integer color;
    private String customName;
    
    CraftMetaPotion(final CraftMetaItem meta) {
        super(meta);
        if (meta instanceof final CraftMetaPotion potionMeta) {
            this.type = potionMeta.type;
            this.color = potionMeta.color;
            this.customName = potionMeta.customName;
            if (potionMeta.hasCustomEffects()) {
                this.customEffects = new ArrayList<PotionEffect>(potionMeta.customEffects);
            }
        }
    }
    
    CraftMetaPotion(final DataComponentPatch tag, final Set<DataComponentType<?>> extraHandledDcts) {
        super(tag, extraHandledDcts);
        CraftMetaItem.getOrEmpty(tag, CraftMetaPotion.POTION_CONTENTS).ifPresent(potionContents -> {
            potionContents.potion().ifPresent(potion -> this.type = CraftPotionType.minecraftHolderToBukkit(potion));
            potionContents.customColor().ifPresent(customColor -> {
                try {
                    this.color = customColor;
                }
                catch (final IllegalArgumentException ex) {}
                return;
            });
            potionContents.customName().ifPresent(name -> this.customName = name);
            final List<MobEffectInstance> list = potionContents.customEffects();
            final int length = list.size();
            this.customEffects = new ArrayList<PotionEffect>(length);
            for (int i = 0; i < length; ++i) {
                final MobEffectInstance effect = list.get(i);
                final PotionEffectType type = CraftPotionEffectType.minecraftHolderToBukkit(effect.getEffect());
                if (type != null) {
                    final int amp = effect.getAmplifier();
                    final int duration = effect.getDuration();
                    final boolean ambient = effect.isAmbient();
                    final boolean particles = effect.isVisible();
                    final boolean icon = effect.showIcon();
                    this.customEffects.add(new PotionEffect(type, duration, amp, ambient, particles, icon));
                }
            }
        });
    }
    
    CraftMetaPotion(final Map<String, Object> map) {
        super(map);
        final String typeString = SerializableMeta.getString(map, CraftMetaPotion.DEFAULT_POTION.BUKKIT, true);
        if (typeString != null) {
            this.type = CraftPotionType.stringToBukkit(typeString);
        }
        final Color color = SerializableMeta.getObject(Color.class, map, CraftMetaPotion.POTION_COLOR.BUKKIT, true);
        if (color != null) {
            this.setColor(color);
        }
        final String name = SerializableMeta.getString(map, CraftMetaPotion.CUSTOM_NAME.BUKKIT, true);
        if (name != null) {
            this.setCustomPotionName(name);
        }
        final Iterable<?> rawEffectList = SerializableMeta.getObject(Iterable.class, map, CraftMetaPotion.POTION_EFFECTS.BUKKIT, true);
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
        if (this.isPotionEmpty()) {
            return;
        }
        final Optional<Holder<Potion>> defaultPotion = this.hasBasePotionType() ? Optional.of(CraftPotionType.bukkitToMinecraftHolder(this.type)) : Optional.empty();
        final Optional<Integer> potionColor = this.hasColor() ? Optional.of(this.color) : Optional.empty();
        final Optional<String> customName = Optional.ofNullable(this.customName);
        final List<MobEffectInstance> effectList = new ArrayList<MobEffectInstance>();
        if (this.customEffects != null) {
            for (final PotionEffect effect : this.customEffects) {
                effectList.add(new MobEffectInstance(CraftPotionEffectType.bukkitToMinecraftHolder(effect.getType()), effect.getDuration(), effect.getAmplifier(), effect.isAmbient(), effect.hasParticles(), effect.hasIcon()));
            }
        }
        tag.put(CraftMetaPotion.POTION_CONTENTS, new PotionContents(defaultPotion, potionColor, effectList, customName));
    }
    
    @Override
    boolean isEmpty() {
        return super.isEmpty() && this.isPotionEmpty();
    }
    
    boolean isPotionEmpty() {
        return this.type == null && !this.hasCustomEffects() && !this.hasColor() && !this.hasCustomPotionName();
    }
    
    @Override
    public CraftMetaPotion clone() {
        final CraftMetaPotion clone = (CraftMetaPotion)super.clone();
        clone.type = this.type;
        if (this.customEffects != null) {
            clone.customEffects = new ArrayList<PotionEffect>(this.customEffects);
        }
        return clone;
    }
    
    @Override
    public void setBasePotionData(final PotionData data) {
        this.setBasePotionType(CraftPotionUtil.fromBukkit(data));
    }
    
    @Override
    public PotionData getBasePotionData() {
        return CraftPotionUtil.toBukkit(this.getBasePotionType());
    }
    
    @Override
    public void setBasePotionType(final PotionType potionType) {
        this.type = potionType;
    }
    
    @Override
    public PotionType getBasePotionType() {
        return this.type;
    }
    
    @Override
    public boolean hasBasePotionType() {
        return this.type != null;
    }
    
    @Override
    public boolean hasCustomEffects() {
        return this.customEffects != null && !this.customEffects.isEmpty();
    }
    
    @Override
    public List<PotionEffect> getCustomEffects() {
        if (this.hasCustomEffects()) {
            return (List<PotionEffect>)ImmutableList.copyOf((Collection<?>)this.customEffects);
        }
        return (List<PotionEffect>)ImmutableList.of();
    }
    
    @NotNull
    @Override
    public List<PotionEffect> getAllEffects() {
        final ImmutableList.Builder<PotionEffect> builder = ImmutableList.builder();
        if (this.hasBasePotionType()) {
            builder.addAll(this.getBasePotionType().getPotionEffects());
        }
        if (this.hasCustomEffects()) {
            builder.addAll(this.customEffects);
        }
        return builder.build();
    }
    
    @Override
    public boolean addCustomEffect(final PotionEffect effect, final boolean overwrite) {
        Preconditions.checkArgument(effect != null, (Object)"Potion effect cannot be null");
        final int index = this.indexOfEffect(effect.getType());
        if (index == -1) {
            if (this.customEffects == null) {
                this.customEffects = new ArrayList<PotionEffect>();
            }
            this.customEffects.add(effect);
            return true;
        }
        if (!overwrite) {
            return false;
        }
        final PotionEffect old = this.customEffects.get(index);
        if (old.getAmplifier() == effect.getAmplifier() && old.getDuration() == effect.getDuration() && old.isAmbient() == effect.isAmbient()) {
            return false;
        }
        this.customEffects.set(index, effect);
        return true;
    }
    
    @Override
    public boolean removeCustomEffect(final PotionEffectType type) {
        Preconditions.checkArgument(type != null, (Object)"Potion effect type cannot be null");
        if (!this.hasCustomEffects()) {
            return false;
        }
        boolean changed = false;
        final Iterator<PotionEffect> iterator = this.customEffects.iterator();
        while (iterator.hasNext()) {
            final PotionEffect effect = iterator.next();
            if (type.equals(effect.getType())) {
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
    
    @Override
    public boolean setMainEffect(final PotionEffectType type) {
        Preconditions.checkArgument(type != null, (Object)"Potion effect type cannot be null");
        final int index = this.indexOfEffect(type);
        if (index == -1 || index == 0) {
            return false;
        }
        final PotionEffect old = this.customEffects.get(0);
        this.customEffects.set(0, this.customEffects.get(index));
        this.customEffects.set(index, old);
        return true;
    }
    
    private int indexOfEffect(final PotionEffectType type) {
        if (!this.hasCustomEffects()) {
            return -1;
        }
        for (int i = 0; i < this.customEffects.size(); ++i) {
            if (this.customEffects.get(i).getType().equals(type)) {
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
    public boolean hasColor() {
        return this.color != null;
    }
    
    @Override
    public Color getColor() {
        return (this.color == null) ? null : Color.fromRGB(this.color & 0xFFFFFF);
    }
    
    @Override
    public void setColor(final Color color) {
        this.color = ((color == null) ? null : Integer.valueOf(color.asRGB()));
    }
    
    @NotNull
    @Override
    public Color computeEffectiveColor() {
        if (this.hasColor()) {
            return this.getColor();
        }
        return Color.fromRGB(PotionContents.getColorOptional(Collections2.transform(this.getAllEffects(), CraftPotionUtil::fromBukkit)).orElse(-13083194) & 0xFFFFFF);
    }
    
    @Override
    public boolean hasCustomPotionName() {
        return this.customName != null;
    }
    
    @Override
    public String getCustomPotionName() {
        return this.customName;
    }
    
    @Override
    public void setCustomPotionName(final String customName) {
        Preconditions.checkArgument(customName == null || customName.length() <= 32767, (Object)"Custom name is longer than 32767 characters");
        this.customName = customName;
    }
    
    @Override
    int applyHash() {
        int hash;
        final int original = hash = super.applyHash();
        if (this.type != null) {
            hash = 73 * hash + this.type.hashCode();
        }
        if (this.hasColor()) {
            hash = 73 * hash + this.color.hashCode();
        }
        if (this.hasCustomPotionName()) {
            hash = 73 * hash + this.customName.hashCode();
        }
        if (this.hasCustomEffects()) {
            hash = 73 * hash + this.customEffects.hashCode();
        }
        return (original != hash) ? (CraftMetaPotion.class.hashCode() ^ hash) : hash;
    }
    
    public boolean equalsCommon(final CraftMetaItem meta) {
        if (!super.equalsCommon(meta)) {
            return false;
        }
        if (meta instanceof final CraftMetaPotion other) {
            if (Objects.equals(this.type, other.type)) {
                if (this.hasCustomEffects()) {
                    if (!other.hasCustomEffects() || !this.customEffects.equals(other.customEffects)) {
                        return false;
                    }
                }
                else if (other.hasCustomEffects()) {
                    return false;
                }
                if (Objects.equals(this.color, other.color) && Objects.equals(this.customName, other.customName)) {
                    return true;
                }
            }
            return false;
        }
        return true;
    }
    
    @Override
    boolean notUncommon(final CraftMetaItem meta) {
        return super.notUncommon(meta) && (meta instanceof CraftMetaPotion || this.isPotionEmpty());
    }
    
    @Override
    ImmutableMap.Builder<String, Object> serialize(final ImmutableMap.Builder<String, Object> builder) {
        super.serialize(builder);
        if (this.type != null) {
            builder.put(CraftMetaPotion.DEFAULT_POTION.BUKKIT, CraftPotionType.bukkitToString(this.type));
        }
        if (this.hasColor()) {
            builder.put(CraftMetaPotion.POTION_COLOR.BUKKIT, this.getColor());
        }
        if (this.hasCustomPotionName()) {
            builder.put(CraftMetaPotion.CUSTOM_NAME.BUKKIT, this.getCustomPotionName());
        }
        if (this.hasCustomEffects()) {
            builder.put(CraftMetaPotion.POTION_EFFECTS.BUKKIT, ImmutableList.copyOf((Collection<?>)this.customEffects));
        }
        return builder;
    }
    
    static {
        POTION_CONTENTS = new ItemMetaKeyType<PotionContents>(DataComponents.POTION_CONTENTS);
        POTION_EFFECTS = new ItemMetaKey("custom-effects");
        POTION_COLOR = new ItemMetaKey("custom-color");
        CUSTOM_NAME = new ItemMetaKey("custom-name");
        DEFAULT_POTION = new ItemMetaKey("potion-type");
    }
}
