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
import org.bukkit.craftbukkit.block.banner.CraftPatternType;
import java.util.Iterator;
import com.google.common.base.Preconditions;
import java.util.Map;
import org.bukkit.craftbukkit.CraftRegistry;
import io.papermc.paper.registry.RegistryKey;
import org.bukkit.block.banner.PatternType;
import org.bukkit.DyeColor;
import net.minecraft.core.component.DataComponentType;
import java.util.Set;
import net.minecraft.core.component.DataComponentPatch;
import java.util.Collection;
import java.util.ArrayList;
import org.bukkit.block.banner.Pattern;
import java.util.List;
import net.minecraft.world.level.block.entity.BannerPatternLayers;
import org.bukkit.configuration.serialization.DelegateDeserialization;
import org.bukkit.inventory.meta.BannerMeta;

@DelegateDeserialization(SerializableMeta.class)
public class CraftMetaBanner extends CraftMetaItem implements BannerMeta
{
    static final ItemMetaKeyType<BannerPatternLayers> PATTERNS;
    private List<Pattern> patterns;
    
    CraftMetaBanner(final CraftMetaItem meta) {
        super(meta);
        this.patterns = new ArrayList<Pattern>();
        if (meta instanceof final CraftMetaBanner bannerMeta) {
            this.patterns = new ArrayList<Pattern>(bannerMeta.patterns);
        }
    }
    
    CraftMetaBanner(final DataComponentPatch tag, final Set<DataComponentType<?>> extraHandledDcts) {
        super(tag, extraHandledDcts);
        this.patterns = new ArrayList<Pattern>();
        CraftMetaItem.getOrEmpty(tag, CraftMetaBanner.PATTERNS).ifPresent(entityTag -> {
            final List<BannerPatternLayers.Layer> patterns = entityTag.layers();
            for (int i = 0; i < Math.min(patterns.size(), 20); ++i) {
                final BannerPatternLayers.Layer p = patterns.get(i);
                final DyeColor color = DyeColor.getByWoolData((byte)p.color().getId());
                final PatternType pattern = CraftRegistry.unwrapAndConvertHolder(RegistryKey.BANNER_PATTERN, p.pattern()).orElse(null);
                if (color != null && pattern != null) {
                    this.patterns.add(new Pattern(color, pattern));
                }
            }
        });
    }
    
    CraftMetaBanner(final Map<String, Object> map) {
        super(map);
        this.patterns = new ArrayList<Pattern>();
        final Iterable<?> rawPatternList = SerializableMeta.getObject(Iterable.class, map, ((ItemMetaKey)CraftMetaBanner.PATTERNS).BUKKIT, true);
        if (rawPatternList == null) {
            return;
        }
        for (final Object obj : rawPatternList) {
            Preconditions.checkArgument(obj instanceof Pattern, "Object (%s) in pattern list is not valid", obj.getClass());
            this.addPattern((Pattern)obj);
        }
    }
    
    @Override
    void applyToItem(final Applicator tag) {
        super.applyToItem(tag);
        if (this.patterns.isEmpty()) {
            return;
        }
        final List<BannerPatternLayers.Layer> newPatterns = new ArrayList<BannerPatternLayers.Layer>();
        for (final Pattern p : this.patterns) {
            newPatterns.add(new BannerPatternLayers.Layer(CraftPatternType.bukkitToMinecraftHolder(p.getPattern()), net.minecraft.world.item.DyeColor.byId(p.getColor().getWoolData())));
        }
        tag.put(CraftMetaBanner.PATTERNS, new BannerPatternLayers(newPatterns));
    }
    
    @Override
    public List<Pattern> getPatterns() {
        return new ArrayList<Pattern>(this.patterns);
    }
    
    @Override
    public void setPatterns(final List<Pattern> patterns) {
        this.patterns = new ArrayList<Pattern>(patterns);
    }
    
    @Override
    public void addPattern(final Pattern pattern) {
        this.patterns.add(pattern);
    }
    
    @Override
    public Pattern getPattern(final int i) {
        return this.patterns.get(i);
    }
    
    @Override
    public Pattern removePattern(final int i) {
        return this.patterns.remove(i);
    }
    
    @Override
    public void setPattern(final int i, final Pattern pattern) {
        this.patterns.set(i, pattern);
    }
    
    @Override
    public int numberOfPatterns() {
        return this.patterns.size();
    }
    
    @Override
    ImmutableMap.Builder<String, Object> serialize(final ImmutableMap.Builder<String, Object> builder) {
        super.serialize(builder);
        if (!this.patterns.isEmpty()) {
            builder.put(((ItemMetaKey)CraftMetaBanner.PATTERNS).BUKKIT, ImmutableList.copyOf((Collection<?>)this.patterns));
        }
        return builder;
    }
    
    @Override
    int applyHash() {
        int hash;
        final int original = hash = super.applyHash();
        if (!this.patterns.isEmpty()) {
            hash = 31 * hash + this.patterns.hashCode();
        }
        return (original != hash) ? (CraftMetaBanner.class.hashCode() ^ hash) : hash;
    }
    
    public boolean equalsCommon(final CraftMetaItem meta) {
        if (!super.equalsCommon(meta)) {
            return false;
        }
        if (meta instanceof final CraftMetaBanner other) {
            return this.patterns.equals(other.patterns);
        }
        return true;
    }
    
    @Override
    boolean notUncommon(final CraftMetaItem meta) {
        return super.notUncommon(meta) && (meta instanceof CraftMetaBanner || this.patterns.isEmpty());
    }
    
    @Override
    boolean isEmpty() {
        return super.isEmpty() && this.patterns.isEmpty();
    }
    
    @Override
    public CraftMetaBanner clone() {
        final CraftMetaBanner meta = (CraftMetaBanner)super.clone();
        meta.patterns = new ArrayList<Pattern>(this.patterns);
        return meta;
    }
    
    static {
        PATTERNS = new ItemMetaKeyType<BannerPatternLayers>(DataComponents.BANNER_PATTERNS, "patterns");
    }
}
