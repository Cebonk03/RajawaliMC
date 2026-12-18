// 
// Decompiled by Procyon v0.6.0
// 

package io.papermc.paper.datacomponent.item;

import java.util.function.Consumer;
import org.bukkit.craftbukkit.block.banner.CraftPatternType;
import java.util.Optional;
import io.papermc.paper.util.MCUtil;
import org.bukkit.block.banner.PatternType;
import java.util.Objects;
import org.bukkit.DyeColor;
import org.bukkit.craftbukkit.CraftRegistry;
import io.papermc.paper.registry.RegistryKey;
import org.bukkit.block.banner.Pattern;
import java.util.List;
import org.bukkit.craftbukkit.util.Handleable;

record PaperBannerPatternLayers(net.minecraft.world.level.block.entity.BannerPatternLayers impl) implements BannerPatternLayers, Handleable<net.minecraft.world.level.block.entity.BannerPatternLayers> {
    private static List<Pattern> convert(final net.minecraft.world.level.block.entity.BannerPatternLayers nmsPatterns) {
        return MCUtil.transformUnmodifiable((List<?>)nmsPatterns.layers(), input -> {
            final Optional<PatternType> type = CraftRegistry.unwrapAndConvertHolder(RegistryKey.BANNER_PATTERN, input.pattern());
            return new Pattern(Objects.requireNonNull(DyeColor.getByWoolData((byte)input.color().getId())), type.orElseThrow(() -> new IllegalStateException("Inlined banner patterns are not supported yet in the API!")));
        });
    }
    
    @Override
    public net.minecraft.world.level.block.entity.BannerPatternLayers getHandle() {
        return this.impl;
    }
    
    @Override
    public List<Pattern> patterns() {
        return convert(this.impl);
    }
    
    static final class BuilderImpl implements Builder
    {
        private final net.minecraft.world.level.block.entity.BannerPatternLayers.Builder builder;
        
        BuilderImpl() {
            this.builder = new net.minecraft.world.level.block.entity.BannerPatternLayers.Builder();
        }
        
        @Override
        public Builder add(final Pattern pattern) {
            this.builder.add(CraftPatternType.bukkitToMinecraftHolder(pattern.getPattern()), net.minecraft.world.item.DyeColor.byId(pattern.getColor().getWoolData()));
            return this;
        }
        
        @Override
        public Builder addAll(final List<Pattern> patterns) {
            patterns.forEach(this::add);
            return this;
        }
        
        @Override
        public BannerPatternLayers build() {
            return new PaperBannerPatternLayers(this.builder.build());
        }
    }
}
