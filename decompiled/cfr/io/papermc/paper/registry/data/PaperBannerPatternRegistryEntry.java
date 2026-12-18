/*
 * Decompiled with CFR 0.152.
 */
package io.papermc.paper.registry.data;

import io.papermc.paper.adventure.PaperAdventure;
import io.papermc.paper.registry.PaperRegistryBuilder;
import io.papermc.paper.registry.data.BannerPatternRegistryEntry;
import io.papermc.paper.registry.data.util.Checks;
import io.papermc.paper.registry.data.util.Conversions;
import net.kyori.adventure.key.Key;
import net.minecraft.resources.Identifier;
import net.minecraft.world.level.block.entity.BannerPattern;
import org.bukkit.block.banner.PatternType;
import org.jspecify.annotations.Nullable;

public class PaperBannerPatternRegistryEntry
implements BannerPatternRegistryEntry {
    protected @Nullable Identifier assetId;
    protected @Nullable String translationKey;
    private static transient /* synthetic */ String ugtcEQHYoF = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    public PaperBannerPatternRegistryEntry(Conversions ignoredConversions, @Nullable BannerPattern internal) {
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

    public static final class PaperBuilder
    extends PaperBannerPatternRegistryEntry
    implements BannerPatternRegistryEntry.Builder,
    PaperRegistryBuilder<BannerPattern, PatternType> {
        private static transient /* synthetic */ String amJqZhndMS = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

        public PaperBuilder(Conversions conversions, @Nullable BannerPattern internal) {
            super(conversions, internal);
        }

        @Override
        public BannerPatternRegistryEntry.Builder assetId(Key assetId) {
            this.assetId = PaperAdventure.asVanilla(Checks.asArgument(assetId, "assetId"));
            return this;
        }

        @Override
        public BannerPatternRegistryEntry.Builder translationKey(String translationKey) {
            this.translationKey = Checks.asArgument(translationKey, "translationKey");
            return this;
        }

        @Override
        public BannerPattern build() {
            return new BannerPattern(Checks.asConfigured(this.assetId, "assetId"), this.translationKey());
        }
    }
}

