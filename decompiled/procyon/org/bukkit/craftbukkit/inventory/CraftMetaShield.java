// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.craftbukkit.inventory;

import net.minecraft.core.component.DataComponents;
import org.bukkit.inventory.meta.Repairable;
import org.bukkit.inventory.meta.Damageable;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.Material;
import net.minecraft.nbt.CompoundTag;
import org.bukkit.craftbukkit.block.CraftBlockStates;
import net.minecraft.core.BlockPos;
import org.bukkit.block.BlockState;
import java.util.Objects;
import com.google.common.collect.ImmutableMap;
import org.bukkit.craftbukkit.block.banner.CraftPatternType;
import java.util.Iterator;
import com.google.common.base.Preconditions;
import java.util.Map;
import org.bukkit.craftbukkit.CraftRegistry;
import io.papermc.paper.registry.RegistryKey;
import org.bukkit.block.banner.PatternType;
import net.minecraft.world.level.block.entity.BannerPatternLayers;
import net.minecraft.core.component.DataComponentType;
import java.util.Set;
import net.minecraft.core.component.DataComponentPatch;
import org.bukkit.craftbukkit.block.CraftBlockEntityState;
import org.bukkit.block.Banner;
import java.util.Collection;
import java.util.ArrayList;
import org.jetbrains.annotations.Nullable;
import org.bukkit.block.banner.Pattern;
import java.util.List;
import net.minecraft.world.item.DyeColor;
import org.bukkit.configuration.serialization.DelegateDeserialization;
import org.bukkit.inventory.meta.BlockStateMeta;
import org.bukkit.inventory.meta.ShieldMeta;

@DelegateDeserialization(SerializableMeta.class)
public class CraftMetaShield extends CraftMetaItem implements ShieldMeta, BlockStateMeta
{
    static final ItemMetaKeyType<DyeColor> BASE_COLOR;
    @Nullable
    private List<Pattern> patterns;
    @Nullable
    private org.bukkit.DyeColor baseColor;
    
    private boolean hasPatterns() {
        return this.patterns != null && !this.patterns.isEmpty();
    }
    
    CraftMetaShield(final CraftMetaItem meta) {
        super(meta);
        if (meta instanceof final CraftMetaShield craftMetaShield) {
            if (craftMetaShield.patterns != null) {
                this.patterns = new ArrayList<Pattern>(craftMetaShield.getPatterns());
            }
            if (craftMetaShield.baseColor != null) {
                this.baseColor = craftMetaShield.baseColor;
            }
        }
        else if (meta instanceof final CraftMetaBlockState state) {
            if (state.hasBlockState()) {
                final CraftBlockEntityState<?> blockState = state.getBlockState();
                if (blockState instanceof final Banner banner) {
                    this.patterns = banner.getPatterns();
                    this.baseColor = banner.getBaseColor();
                }
            }
        }
    }
    
    CraftMetaShield(final DataComponentPatch tag, final Set<DataComponentType<?>> extraHandledDcts) {
        super(tag, extraHandledDcts);
        CraftMetaItem.getOrEmpty(tag, CraftMetaShield.BASE_COLOR).ifPresent(color -> this.baseColor = org.bukkit.DyeColor.getByWoolData((byte)color.getId()));
        CraftMetaItem.getOrEmpty(tag, CraftMetaBanner.PATTERNS).ifPresent(entityTag -> {
            final List<BannerPatternLayers.Layer> patterns = entityTag.layers();
            for (int i = 0; i < Math.min(patterns.size(), 20); ++i) {
                final BannerPatternLayers.Layer p = patterns.get(i);
                final org.bukkit.DyeColor color2 = org.bukkit.DyeColor.getByWoolData((byte)p.color().getId());
                final PatternType pattern = CraftRegistry.unwrapAndConvertHolder(RegistryKey.BANNER_PATTERN, p.pattern()).orElse(null);
                if (color2 != null && pattern != null) {
                    this.addPattern(new Pattern(color2, pattern));
                }
            }
        });
    }
    
    CraftMetaShield(final Map<String, Object> map) {
        super(map);
        final String baseColor = SerializableMeta.getString(map, ((ItemMetaKey)CraftMetaShield.BASE_COLOR).BUKKIT, true);
        if (baseColor != null) {
            this.baseColor = org.bukkit.DyeColor.valueOf(baseColor);
        }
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
        if (this.baseColor != null) {
            tag.put(CraftMetaShield.BASE_COLOR, DyeColor.byId(this.baseColor.getWoolData()));
        }
        if (this.patterns != null && !this.patterns.isEmpty()) {
            final List<BannerPatternLayers.Layer> newPatterns = new ArrayList<BannerPatternLayers.Layer>();
            for (final Pattern p : this.patterns) {
                newPatterns.add(new BannerPatternLayers.Layer(CraftPatternType.bukkitToMinecraftHolder(p.getPattern()), DyeColor.byId(p.getColor().getWoolData())));
            }
            tag.put(CraftMetaBanner.PATTERNS, new BannerPatternLayers(newPatterns));
        }
    }
    
    @Override
    public List<Pattern> getPatterns() {
        if (this.patterns == null) {
            return new ArrayList<Pattern>();
        }
        return new ArrayList<Pattern>(this.patterns);
    }
    
    @Override
    public void setPatterns(final List<Pattern> patterns) {
        this.patterns = new ArrayList<Pattern>(patterns);
    }
    
    @Override
    public void addPattern(final Pattern pattern) {
        if (this.patterns == null) {
            this.patterns = new ArrayList<Pattern>();
        }
        this.patterns.add(pattern);
    }
    
    @Override
    public Pattern getPattern(final int i) {
        if (this.patterns == null) {
            throw new IndexOutOfBoundsException(i);
        }
        return this.patterns.get(i);
    }
    
    @Override
    public Pattern removePattern(final int i) {
        if (this.patterns == null) {
            throw new IndexOutOfBoundsException(i);
        }
        return this.patterns.remove(i);
    }
    
    @Override
    public void setPattern(final int i, final Pattern pattern) {
        if (this.patterns == null) {
            throw new IndexOutOfBoundsException(i);
        }
        this.patterns.set(i, pattern);
    }
    
    @Override
    public int numberOfPatterns() {
        if (this.patterns == null) {
            return 0;
        }
        return this.patterns.size();
    }
    
    @Override
    public org.bukkit.DyeColor getBaseColor() {
        return this.baseColor;
    }
    
    @Override
    public void setBaseColor(final org.bukkit.DyeColor baseColor) {
        this.baseColor = baseColor;
    }
    
    @Override
    ImmutableMap.Builder<String, Object> serialize(final ImmutableMap.Builder<String, Object> builder) {
        super.serialize(builder);
        if (this.baseColor != null) {
            builder.put(((ItemMetaKey)CraftMetaShield.BASE_COLOR).BUKKIT, this.baseColor.toString());
        }
        if (this.hasPatterns()) {
            builder.put(((ItemMetaKey)CraftMetaBanner.PATTERNS).BUKKIT, this.patterns);
        }
        return builder;
    }
    
    @Override
    int applyHash() {
        int hash;
        final int original = hash = super.applyHash();
        if (this.baseColor != null) {
            hash = 61 * hash + this.baseColor.hashCode();
        }
        if (this.hasPatterns()) {
            hash = 61 * hash + this.patterns.hashCode();
        }
        return (original != hash) ? (CraftMetaShield.class.hashCode() ^ hash) : hash;
    }
    
    @Override
    boolean equalsCommon(final CraftMetaItem meta) {
        if (!super.equalsCommon(meta)) {
            return false;
        }
        if (meta instanceof final CraftMetaShield other) {
            return Objects.equals(this.baseColor, other.baseColor) && Objects.equals(this.patterns, other.patterns);
        }
        return true;
    }
    
    @Override
    boolean notUncommon(final CraftMetaItem meta) {
        return super.notUncommon(meta) && (meta instanceof CraftMetaShield || (this.baseColor == null && !this.hasPatterns()));
    }
    
    @Override
    boolean isEmpty() {
        return super.isEmpty() && this.baseColor == null && !this.hasPatterns();
    }
    
    @Override
    public boolean hasBlockState() {
        return this.baseColor != null || this.hasPatterns();
    }
    
    @Override
    public BlockState getBlockState() {
        final Banner banner = getBlockState(this.baseColor);
        if (this.patterns != null) {
            banner.setPatterns(this.patterns);
        }
        return banner;
    }
    
    @Override
    public void setBlockState(final BlockState blockState) {
        Preconditions.checkArgument(blockState != null, (Object)"blockState must not be null");
        Preconditions.checkArgument(blockState instanceof Banner, (Object)"Invalid blockState");
        final Banner banner = (Banner)blockState;
        this.baseColor = banner.getBaseColor();
        this.patterns = banner.getPatterns();
    }
    
    @Override
    public void clearBlockState() {
        this.baseColor = null;
        this.patterns = null;
    }
    
    private static Banner getBlockState(final org.bukkit.DyeColor color) {
        final Material stateMaterial = shieldToBannerHack(color);
        return (Banner)CraftBlockStates.getBlockState(CraftRegistry.getMinecraftRegistry(), BlockPos.ZERO, stateMaterial, null);
    }
    
    @Override
    public CraftMetaShield clone() {
        final CraftMetaShield meta = (CraftMetaShield)super.clone();
        meta.baseColor = this.baseColor;
        meta.patterns = ((this.patterns == null) ? null : new ArrayList<Pattern>(this.patterns));
        return meta;
    }
    
    static Material shieldToBannerHack(final org.bukkit.DyeColor color) {
        if (color == null) {
            return Material.WHITE_BANNER;
        }
        return switch (color) {
            case WHITE -> Material.WHITE_BANNER;
            case ORANGE -> Material.ORANGE_BANNER;
            case MAGENTA -> Material.MAGENTA_BANNER;
            case LIGHT_BLUE -> Material.LIGHT_BLUE_BANNER;
            case YELLOW -> Material.YELLOW_BANNER;
            case LIME -> Material.LIME_BANNER;
            case PINK -> Material.PINK_BANNER;
            case GRAY -> Material.GRAY_BANNER;
            case LIGHT_GRAY -> Material.LIGHT_GRAY_BANNER;
            case CYAN -> Material.CYAN_BANNER;
            case PURPLE -> Material.PURPLE_BANNER;
            case BLUE -> Material.BLUE_BANNER;
            case BROWN -> Material.BROWN_BANNER;
            case GREEN -> Material.GREEN_BANNER;
            case RED -> Material.RED_BANNER;
            case BLACK -> Material.BLACK_BANNER;
            default -> throw new IllegalArgumentException("Unknown banner colour");
        };
    }
    
    static {
        BASE_COLOR = new ItemMetaKeyType<DyeColor>(DataComponents.BASE_COLOR, "Base", "base-color");
    }
}
