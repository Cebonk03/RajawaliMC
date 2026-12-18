// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.craftbukkit.block;

import net.kyori.adventure.text.serializer.ComponentSerializer;
import org.bukkit.block.BlockState;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.kyori.adventure.text.serializer.legacy.LegacyComponentSerializer;
import io.papermc.paper.adventure.PaperAdventure;
import net.kyori.adventure.text.Component;
import java.util.Iterator;
import org.bukkit.craftbukkit.block.banner.CraftPatternType;
import java.util.Collection;
import com.google.common.base.Preconditions;
import java.util.Optional;
import org.bukkit.block.banner.PatternType;
import org.bukkit.craftbukkit.CraftRegistry;
import io.papermc.paper.registry.RegistryKey;
import net.minecraft.world.level.block.entity.BannerPatternLayers;
import java.util.ArrayList;
import net.minecraft.world.level.block.AbstractBannerBlock;
import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.block.banner.Pattern;
import java.util.List;
import org.bukkit.DyeColor;
import org.bukkit.block.Banner;
import net.minecraft.world.level.block.entity.BannerBlockEntity;

public class CraftBanner extends CraftBlockEntityState<BannerBlockEntity> implements Banner
{
    private DyeColor base;
    private List<Pattern> patterns;
    
    public CraftBanner(final World world, final BannerBlockEntity blockEntity) {
        super(world, blockEntity);
    }
    
    protected CraftBanner(final CraftBanner state, final Location location) {
        super(state, location);
        this.base = state.getBaseColor();
        this.patterns = state.getPatterns();
    }
    
    public void load(final BannerBlockEntity blockEntity) {
        super.load(blockEntity);
        this.base = DyeColor.getByWoolData((byte)((AbstractBannerBlock)super.data.getBlock()).getColor().getId());
        this.patterns = new ArrayList<Pattern>();
        for (int i = 0; i < blockEntity.getPatterns().layers().size(); ++i) {
            final BannerPatternLayers.Layer p = blockEntity.getPatterns().layers().get(i);
            final Optional<PatternType> type = CraftRegistry.unwrapAndConvertHolder(RegistryKey.BANNER_PATTERN, p.pattern());
            if (!type.isEmpty()) {
                this.patterns.add(new Pattern(DyeColor.getByWoolData((byte)p.color().getId()), type.get()));
            }
        }
    }
    
    @Override
    public DyeColor getBaseColor() {
        return this.base;
    }
    
    @Override
    public void setBaseColor(final DyeColor color) {
        Preconditions.checkArgument(color != null, (Object)"color");
        this.base = color;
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
    
    public void applyTo(final BannerBlockEntity blockEntity) {
        super.applyTo(blockEntity);
        blockEntity.baseColor = net.minecraft.world.item.DyeColor.byId(this.base.getWoolData());
        final List<BannerPatternLayers.Layer> newPatterns = new ArrayList<BannerPatternLayers.Layer>();
        for (final Pattern p : this.patterns) {
            newPatterns.add(new BannerPatternLayers.Layer(CraftPatternType.bukkitToMinecraftHolder(p.getPattern()), net.minecraft.world.item.DyeColor.byId(p.getColor().getWoolData())));
        }
        blockEntity.setPatterns(new BannerPatternLayers(newPatterns));
    }
    
    @Override
    public CraftBanner copy() {
        return new CraftBanner(this, null);
    }
    
    @Override
    public CraftBanner copy(final Location location) {
        return new CraftBanner(this, location);
    }
    
    @Override
    public Component customName() {
        return (this.getSnapshot().name == null) ? null : PaperAdventure.asAdventure(this.getSnapshot().name);
    }
    
    @Override
    public void customName(final Component customName) {
        this.getSnapshot().name = ((customName == null) ? null : PaperAdventure.asVanilla(customName));
    }
    
    @Override
    public String getCustomName() {
        return ((ComponentSerializer<Component, O, String>)LegacyComponentSerializer.legacySection()).serializeOrNull(this.customName());
    }
    
    @Override
    public void setCustomName(final String name) {
        this.customName(((ComponentSerializer<I, Component, String>)LegacyComponentSerializer.legacySection()).deserializeOrNull(name));
    }
}
