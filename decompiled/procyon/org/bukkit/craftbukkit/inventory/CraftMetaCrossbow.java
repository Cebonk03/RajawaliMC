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
import com.google.common.collect.ImmutableList;
import java.util.Map;
import java.util.Iterator;
import net.minecraft.core.component.DataComponentType;
import java.util.Set;
import net.minecraft.core.component.DataComponentPatch;
import java.util.Collection;
import java.util.ArrayList;
import org.bukkit.inventory.ItemStack;
import java.util.List;
import net.minecraft.world.item.component.ChargedProjectiles;
import org.bukkit.configuration.serialization.DelegateDeserialization;
import org.bukkit.inventory.meta.CrossbowMeta;

@DelegateDeserialization(SerializableMeta.class)
public class CraftMetaCrossbow extends CraftMetaItem implements CrossbowMeta
{
    static final ItemMetaKeyType<ChargedProjectiles> CHARGED_PROJECTILES;
    private List<ItemStack> chargedProjectiles;
    
    CraftMetaCrossbow(final CraftMetaItem meta) {
        super(meta);
        if (meta instanceof final CraftMetaCrossbow crossbow) {
            if (crossbow.hasChargedProjectiles()) {
                this.chargedProjectiles = new ArrayList<ItemStack>(crossbow.chargedProjectiles);
            }
        }
    }
    
    CraftMetaCrossbow(final DataComponentPatch tag, final Set<DataComponentType<?>> extraHandledDcts) {
        super(tag, extraHandledDcts);
        CraftMetaItem.getOrEmpty(tag, CraftMetaCrossbow.CHARGED_PROJECTILES).ifPresent(p -> {
            final List<net.minecraft.world.item.ItemStack> items = p.getItems();
            if (!items.isEmpty()) {
                this.chargedProjectiles = new ArrayList<ItemStack>(items.size());
                items.iterator();
                final Iterator iterator;
                while (iterator.hasNext()) {
                    final net.minecraft.world.item.ItemStack item = iterator.next();
                    this.chargedProjectiles.add(CraftItemStack.asCraftMirror(item));
                }
            }
        });
    }
    
    CraftMetaCrossbow(final Map<String, Object> map) {
        super(map);
        final Iterable<?> projectiles = SerializableMeta.getObject(Iterable.class, map, ((ItemMetaKey)CraftMetaCrossbow.CHARGED_PROJECTILES).BUKKIT, true);
        if (projectiles != null) {
            for (final Object stack : projectiles) {
                if (stack instanceof ItemStack) {
                    this.addChargedProjectile((ItemStack)stack);
                }
            }
        }
    }
    
    @Override
    void applyToItem(final Applicator tag) {
        super.applyToItem(tag);
        if (this.hasChargedProjectiles()) {
            final List<net.minecraft.world.item.ItemStack> items = new ArrayList<net.minecraft.world.item.ItemStack>(this.chargedProjectiles.size());
            for (final ItemStack item : this.chargedProjectiles) {
                items.add(CraftItemStack.asNMSCopy(item));
            }
            tag.put(CraftMetaCrossbow.CHARGED_PROJECTILES, ChargedProjectiles.of(items));
        }
    }
    
    @Override
    boolean isEmpty() {
        return super.isEmpty() && this.isCrossbowEmpty();
    }
    
    boolean isCrossbowEmpty() {
        return !this.hasChargedProjectiles();
    }
    
    @Override
    public boolean hasChargedProjectiles() {
        return this.chargedProjectiles != null;
    }
    
    @Override
    public List<ItemStack> getChargedProjectiles() {
        return (List<ItemStack>)((this.chargedProjectiles == null) ? ImmutableList.of() : ImmutableList.copyOf((Collection<?>)this.chargedProjectiles));
    }
    
    @Override
    public void setChargedProjectiles(final List<ItemStack> projectiles) {
        this.chargedProjectiles = null;
        if (projectiles == null) {
            return;
        }
        for (final ItemStack projectile : projectiles) {
            this.addChargedProjectile(projectile);
        }
    }
    
    @Override
    public void addChargedProjectile(final ItemStack item) {
        Preconditions.checkArgument(item != null, (Object)"item");
        Preconditions.checkArgument(!item.isEmpty(), (Object)"Item cannot be empty");
        if (this.chargedProjectiles == null) {
            this.chargedProjectiles = new ArrayList<ItemStack>();
        }
        this.chargedProjectiles.add(item);
    }
    
    @Override
    boolean equalsCommon(final CraftMetaItem meta) {
        if (!super.equalsCommon(meta)) {
            return false;
        }
        if (meta instanceof final CraftMetaCrossbow other) {
            return Objects.equals(this.chargedProjectiles, other.chargedProjectiles);
        }
        return true;
    }
    
    @Override
    boolean notUncommon(final CraftMetaItem meta) {
        return super.notUncommon(meta) && (meta instanceof CraftMetaCrossbow || this.isCrossbowEmpty());
    }
    
    @Override
    int applyHash() {
        int hash;
        final int original = hash = super.applyHash();
        if (this.hasChargedProjectiles()) {
            hash = 61 * hash + this.chargedProjectiles.hashCode();
        }
        return (original != hash) ? (CraftMetaCrossbow.class.hashCode() ^ hash) : hash;
    }
    
    @Override
    public CraftMetaCrossbow clone() {
        return (CraftMetaCrossbow)super.clone();
    }
    
    @Override
    ImmutableMap.Builder<String, Object> serialize(final ImmutableMap.Builder<String, Object> builder) {
        super.serialize(builder);
        if (this.hasChargedProjectiles()) {
            builder.put(((ItemMetaKey)CraftMetaCrossbow.CHARGED_PROJECTILES).BUKKIT, this.chargedProjectiles);
        }
        return builder;
    }
    
    static {
        CHARGED_PROJECTILES = new ItemMetaKeyType<ChargedProjectiles>(DataComponents.CHARGED_PROJECTILES, "charged-projectiles");
    }
}
