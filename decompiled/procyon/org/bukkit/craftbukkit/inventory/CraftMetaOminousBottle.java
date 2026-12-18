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
import com.google.common.base.Preconditions;
import java.util.Map;
import net.minecraft.core.component.DataComponentType;
import java.util.Set;
import net.minecraft.core.component.DataComponentPatch;
import net.minecraft.world.item.component.OminousBottleAmplifier;
import org.bukkit.configuration.serialization.DelegateDeserialization;
import org.bukkit.inventory.meta.OminousBottleMeta;

@DelegateDeserialization(SerializableMeta.class)
public class CraftMetaOminousBottle extends CraftMetaItem implements OminousBottleMeta
{
    static final ItemMetaKeyType<OminousBottleAmplifier> OMINOUS_BOTTLE_AMPLIFIER;
    private Integer ominousBottleAmplifier;
    
    CraftMetaOminousBottle(final CraftMetaItem meta) {
        super(meta);
        if (meta instanceof final CraftMetaOminousBottle ominousBottleMeta) {
            this.ominousBottleAmplifier = ominousBottleMeta.ominousBottleAmplifier;
        }
    }
    
    CraftMetaOminousBottle(final DataComponentPatch tag, final Set<DataComponentType<?>> extraHandledDcts) {
        super(tag, extraHandledDcts);
        CraftMetaItem.getOrEmpty(tag, CraftMetaOminousBottle.OMINOUS_BOTTLE_AMPLIFIER).ifPresent(amplifier -> this.ominousBottleAmplifier = amplifier.value());
    }
    
    CraftMetaOminousBottle(final Map<String, Object> map) {
        super(map);
        final Integer ominousBottleAmplifier = SerializableMeta.getObject(Integer.class, map, ((ItemMetaKey)CraftMetaOminousBottle.OMINOUS_BOTTLE_AMPLIFIER).BUKKIT, true);
        if (ominousBottleAmplifier != null) {
            this.setAmplifier(ominousBottleAmplifier);
        }
    }
    
    @Override
    void applyToItem(final Applicator tag) {
        super.applyToItem(tag);
        if (this.hasAmplifier()) {
            tag.put(CraftMetaOminousBottle.OMINOUS_BOTTLE_AMPLIFIER, new OminousBottleAmplifier(this.ominousBottleAmplifier));
        }
    }
    
    @Override
    boolean isEmpty() {
        return super.isEmpty() && this.isBottleEmpty();
    }
    
    boolean isBottleEmpty() {
        return !this.hasAmplifier();
    }
    
    @Override
    public CraftMetaOminousBottle clone() {
        final CraftMetaOminousBottle clone = (CraftMetaOminousBottle)super.clone();
        return clone;
    }
    
    @Override
    public boolean hasAmplifier() {
        return this.ominousBottleAmplifier != null;
    }
    
    @Override
    public int getAmplifier() {
        Preconditions.checkState(this.hasAmplifier(), (Object)"'ominous_bottle_amplifier' data component is absent. Check hasAmplifier first!");
        return this.ominousBottleAmplifier;
    }
    
    @Override
    public void setAmplifier(final int amplifier) {
        Preconditions.checkArgument(0 <= amplifier && amplifier <= 4, (Object)"Amplifier must be in range [0, 4]");
        this.ominousBottleAmplifier = amplifier;
    }
    
    @Override
    int applyHash() {
        int hash;
        final int original = hash = super.applyHash();
        if (this.hasAmplifier()) {
            hash = 61 * hash + this.ominousBottleAmplifier.hashCode();
        }
        return (original != hash) ? (CraftMetaOminousBottle.class.hashCode() ^ hash) : hash;
    }
    
    @Override
    boolean equalsCommon(final CraftMetaItem meta) {
        if (!super.equalsCommon(meta)) {
            return false;
        }
        if (meta instanceof final CraftMetaOminousBottle other) {
            return Objects.equals(this.ominousBottleAmplifier, other.ominousBottleAmplifier);
        }
        return true;
    }
    
    @Override
    boolean notUncommon(final CraftMetaItem meta) {
        return super.notUncommon(meta) && (meta instanceof CraftMetaOminousBottle || this.isBottleEmpty());
    }
    
    @Override
    ImmutableMap.Builder<String, Object> serialize(final ImmutableMap.Builder<String, Object> builder) {
        super.serialize(builder);
        if (this.hasAmplifier()) {
            builder.put(((ItemMetaKey)CraftMetaOminousBottle.OMINOUS_BOTTLE_AMPLIFIER).BUKKIT, this.ominousBottleAmplifier);
        }
        return builder;
    }
    
    static {
        OMINOUS_BOTTLE_AMPLIFIER = new ItemMetaKeyType<OminousBottleAmplifier>(DataComponents.OMINOUS_BOTTLE_AMPLIFIER, "ominous-bottle-amplifier");
    }
}
