// 
// Decompiled by Procyon v0.6.0
// 

package io.papermc.paper.registry.data;

import org.bukkit.block.banner.PatternType;
import io.papermc.paper.registry.PaperRegistryBuilder;
import io.papermc.paper.adventure.PaperAdventure;
import io.papermc.paper.registry.data.util.Checks;
import net.kyori.adventure.key.Key;
import net.minecraft.world.level.block.entity.BannerPattern;
import io.papermc.paper.registry.data.util.Conversions;
import net.minecraft.resources.Identifier;

public class PaperBannerPatternRegistryEntry implements BannerPatternRegistryEntry
{
    protected Identifier assetId;
    protected String translationKey;
    
    public PaperBannerPatternRegistryEntry(final Conversions ignoredConversions, final BannerPattern internal) {
        if (internal == null) {
            return;
        }
        this.assetId = internal.assetId();
        this.translationKey = internal.translationKey();
    }
    
    @Override
    public Key assetId() {
        return PaperAdventure.asAdventure(Checks.asConfigured(this.assetId, "assetId"));
    }
    
    @Override
    public String translationKey() {
        return Checks.asConfigured(this.translationKey, "translationKey");
    }
    
    public static final class PaperBuilder extends PaperBannerPatternRegistryEntry implements Builder, PaperRegistryBuilder<BannerPattern, PatternType>
    {
        public PaperBuilder(final Conversions conversions, final BannerPattern internal) {
            super(conversions, internal);
        }
        
        @Override
        public Builder assetId(final Key assetId) {
            super.assetId = PaperAdventure.asVanilla(Checks.asArgument(assetId, "assetId"));
            return this;
        }
        
        @Override
        public Builder translationKey(final String translationKey) {
            super.translationKey = Checks.asArgument(translationKey, "translationKey");
            return this;
        }
        
        @Override
        public BannerPattern build() {
            return new BannerPattern(Checks.asConfigured(super.assetId, "assetId"), this.translationKey());
        }
    }
}
