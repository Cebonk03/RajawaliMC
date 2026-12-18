// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.craftbukkit.inventory;

import net.minecraft.core.component.DataComponents;
import org.bukkit.inventory.meta.Repairable;
import org.bukkit.inventory.meta.Damageable;
import org.bukkit.inventory.meta.ItemMeta;
import com.google.common.collect.ImmutableMap;
import com.google.common.base.Preconditions;
import com.google.common.collect.ImmutableList;
import java.util.Iterator;
import java.util.Map;
import net.minecraft.core.component.DataComponentType;
import java.util.Set;
import net.minecraft.core.component.DataComponentPatch;
import java.util.Collection;
import java.util.ArrayList;
import org.bukkit.inventory.ItemStack;
import java.util.List;
import net.minecraft.world.item.component.BundleContents;
import org.bukkit.configuration.serialization.DelegateDeserialization;
import org.bukkit.inventory.meta.BundleMeta;

@DelegateDeserialization(SerializableMeta.class)
public class CraftMetaBundle extends CraftMetaItem implements BundleMeta
{
    static final ItemMetaKeyType<BundleContents> ITEMS;
    private List<ItemStack> items;
    
    CraftMetaBundle(final CraftMetaItem meta) {
        super(meta);
        if (meta instanceof final CraftMetaBundle bundleMeta) {
            if (bundleMeta.hasItems()) {
                this.items = new ArrayList<ItemStack>(bundleMeta.items);
            }
        }
    }
    
    CraftMetaBundle(final DataComponentPatch tag, final Set<DataComponentType<?>> extraHandledDcts) {
        super(tag, extraHandledDcts);
        CraftMetaItem.getOrEmpty(tag, CraftMetaBundle.ITEMS).ifPresent(bundle -> bundle.items().forEach(item -> {
            final ItemStack itemStack = CraftItemStack.asCraftMirror(item);
            if (!itemStack.isEmpty()) {
                this.addItem(itemStack);
            }
        }));
    }
    
    CraftMetaBundle(final Map<String, Object> map) {
        super(map);
        final Iterable<?> items = SerializableMeta.getObject(Iterable.class, map, ((ItemMetaKey)CraftMetaBundle.ITEMS).BUKKIT, true);
        if (items != null) {
            for (final Object stack : items) {
                if (stack instanceof final ItemStack itemStack) {
                    if (itemStack.isEmpty()) {
                        continue;
                    }
                    this.addItem(itemStack);
                }
            }
        }
    }
    
    @Override
    void applyToItem(final Applicator tag) {
        super.applyToItem(tag);
        if (this.hasItems()) {
            final List<net.minecraft.world.item.ItemStack> list = new ArrayList<net.minecraft.world.item.ItemStack>();
            for (final ItemStack item : this.items) {
                list.add(CraftItemStack.asNMSCopy(item));
            }
            tag.put(CraftMetaBundle.ITEMS, new BundleContents(list));
        }
    }
    
    @Override
    boolean isEmpty() {
        return super.isEmpty() && this.isBundleEmpty();
    }
    
    boolean isBundleEmpty() {
        return !this.hasItems();
    }
    
    @Override
    public boolean hasItems() {
        return this.items != null && !this.items.isEmpty();
    }
    
    @Override
    public List<ItemStack> getItems() {
        return (List<ItemStack>)((this.items == null) ? ImmutableList.of() : ImmutableList.copyOf((Collection<?>)this.items));
    }
    
    @Override
    public void setItems(final List<ItemStack> items) {
        this.items = null;
        if (items == null) {
            return;
        }
        for (final ItemStack i : items) {
            this.addItem(i);
        }
    }
    
    @Override
    public void addItem(final ItemStack item) {
        Preconditions.checkArgument(item != null && !item.isEmpty(), (Object)"item is null or empty");
        if (this.items == null) {
            this.items = new ArrayList<ItemStack>();
        }
        this.items.add(item);
    }
    
    @Override
    boolean equalsCommon(final CraftMetaItem meta) {
        if (!super.equalsCommon(meta)) {
            return false;
        }
        if (meta instanceof final CraftMetaBundle other) {
            return this.hasItems() ? (other.hasItems() && this.items.equals(other.items)) : (!other.hasItems());
        }
        return true;
    }
    
    @Override
    boolean notUncommon(final CraftMetaItem meta) {
        return super.notUncommon(meta) && (meta instanceof CraftMetaBundle || this.isBundleEmpty());
    }
    
    @Override
    int applyHash() {
        int hash;
        final int original = hash = super.applyHash();
        if (this.hasItems()) {
            hash = 61 * hash + this.items.hashCode();
        }
        return (original != hash) ? (CraftMetaBundle.class.hashCode() ^ hash) : hash;
    }
    
    @Override
    public CraftMetaBundle clone() {
        return (CraftMetaBundle)super.clone();
    }
    
    @Override
    ImmutableMap.Builder<String, Object> serialize(final ImmutableMap.Builder<String, Object> builder) {
        super.serialize(builder);
        if (this.hasItems()) {
            builder.put(((ItemMetaKey)CraftMetaBundle.ITEMS).BUKKIT, this.items);
        }
        return builder;
    }
    
    static {
        ITEMS = new ItemMetaKeyType<BundleContents>(DataComponents.BUNDLE_CONTENTS, "items");
    }
}
