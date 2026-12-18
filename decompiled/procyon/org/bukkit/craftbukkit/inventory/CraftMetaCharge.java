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
import net.minecraft.core.component.DataComponentType;
import java.util.Set;
import net.minecraft.core.component.DataComponentPatch;
import java.util.Map;
import org.bukkit.FireworkEffect;
import net.minecraft.world.item.component.FireworkExplosion;
import org.bukkit.configuration.serialization.DelegateDeserialization;
import org.bukkit.inventory.meta.FireworkEffectMeta;

@DelegateDeserialization(SerializableMeta.class)
class CraftMetaCharge extends CraftMetaItem implements FireworkEffectMeta
{
    static final ItemMetaKeyType<FireworkExplosion> EXPLOSION;
    private FireworkEffect effect;
    
    CraftMetaCharge(final CraftMetaItem meta) {
        super(meta);
        if (meta instanceof final CraftMetaCharge chargeMeta) {
            this.effect = chargeMeta.effect;
        }
    }
    
    CraftMetaCharge(final Map<String, Object> map) {
        super(map);
        this.setEffect(SerializableMeta.getObject(FireworkEffect.class, map, ((ItemMetaKey)CraftMetaCharge.EXPLOSION).BUKKIT, true));
    }
    
    CraftMetaCharge(final DataComponentPatch tag, final Set<DataComponentType<?>> extraHandledDcts) {
        super(tag, extraHandledDcts);
        CraftMetaItem.getOrEmpty(tag, CraftMetaCharge.EXPLOSION).ifPresent(f -> {
            try {
                this.effect = CraftMetaFirework.getEffect(f);
            }
            catch (final IllegalArgumentException ex) {}
        });
    }
    
    @Override
    public void setEffect(final FireworkEffect effect) {
        this.effect = effect;
    }
    
    @Override
    public boolean hasEffect() {
        return this.effect != null;
    }
    
    @Override
    public FireworkEffect getEffect() {
        return this.effect;
    }
    
    @Override
    void applyToItem(final Applicator tag) {
        super.applyToItem(tag);
        if (this.hasEffect()) {
            tag.put(CraftMetaCharge.EXPLOSION, CraftMetaFirework.getExplosion(this.effect));
        }
    }
    
    @Override
    boolean isEmpty() {
        return super.isEmpty() && !this.hasChargeMeta();
    }
    
    boolean hasChargeMeta() {
        return this.hasEffect();
    }
    
    @Override
    boolean equalsCommon(final CraftMetaItem meta) {
        if (!super.equalsCommon(meta)) {
            return false;
        }
        if (meta instanceof final CraftMetaCharge other) {
            return Objects.equals(this.effect, other.effect);
        }
        return true;
    }
    
    @Override
    boolean notUncommon(final CraftMetaItem meta) {
        return super.notUncommon(meta) && (meta instanceof CraftMetaCharge || !this.hasChargeMeta());
    }
    
    @Override
    int applyHash() {
        int hash;
        final int original = hash = super.applyHash();
        if (this.hasEffect()) {
            hash = 61 * hash + this.effect.hashCode();
        }
        return (hash != original) ? (CraftMetaCharge.class.hashCode() ^ hash) : hash;
    }
    
    @Override
    public CraftMetaCharge clone() {
        return (CraftMetaCharge)super.clone();
    }
    
    @Override
    ImmutableMap.Builder<String, Object> serialize(final ImmutableMap.Builder<String, Object> builder) {
        super.serialize(builder);
        if (this.hasEffect()) {
            builder.put(((ItemMetaKey)CraftMetaCharge.EXPLOSION).BUKKIT, this.effect);
        }
        return builder;
    }
    
    static {
        EXPLOSION = new ItemMetaKeyType<FireworkExplosion>(DataComponents.FIREWORK_EXPLOSION, "firework-effect");
    }
}
