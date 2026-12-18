/*
 * Decompiled with CFR 0.152.
 */
package io.papermc.paper.registry.data;

import io.papermc.paper.registry.PaperRegistryBuilder;
import io.papermc.paper.registry.data.WolfVariantRegistryEntry;
import io.papermc.paper.registry.data.client.ClientTextureAsset;
import io.papermc.paper.registry.data.util.Checks;
import io.papermc.paper.registry.data.util.Conversions;
import net.minecraft.core.ClientAsset;
import net.minecraft.world.entity.animal.wolf.WolfVariant;
import net.minecraft.world.entity.variant.SpawnPrioritySelectors;
import org.bukkit.entity.Wolf;
import org.jspecify.annotations.Nullable;

public class PaperWolfVariantRegistryEntry
implements WolfVariantRegistryEntry {
    protected @Nullable ClientAsset.ResourceTexture angryClientTextureAsset;
    protected @Nullable ClientAsset.ResourceTexture wildClientTextureAsset;
    protected @Nullable ClientAsset.ResourceTexture tameClientTextureAsset;
    protected SpawnPrioritySelectors spawnConditions;
    protected final Conversions conversions;
    private static transient /* synthetic */ String UUmHhRTpfX = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    public PaperWolfVariantRegistryEntry(Conversions conversions, @Nullable WolfVariant internal) {
        this.conversions = conversions;
        if (internal == null) {
            this.spawnConditions = SpawnPrioritySelectors.EMPTY;
            return;
        }
        this.angryClientTextureAsset = internal.assetInfo().angry();
        this.wildClientTextureAsset = internal.assetInfo().wild();
        this.tameClientTextureAsset = internal.assetInfo().tame();
        this.spawnConditions = internal.spawnConditions();
    }

    @Override
    public ClientTextureAsset angryClientTextureAsset() {
        return this.conversions.asBukkit(Checks.asConfigured(this.angryClientTextureAsset, "angryClientTextureAsset"));
    }

    @Override
    public ClientTextureAsset wildClientTextureAsset() {
        return this.conversions.asBukkit(Checks.asConfigured(this.wildClientTextureAsset, "wildClientTextureAsset"));
    }

    @Override
    public ClientTextureAsset tameClientTextureAsset() {
        return this.conversions.asBukkit(Checks.asConfigured(this.tameClientTextureAsset, "tameClientTextureAsset"));
    }

    public static final class PaperBuilder
    extends PaperWolfVariantRegistryEntry
    implements WolfVariantRegistryEntry.Builder,
    PaperRegistryBuilder<WolfVariant, Wolf.Variant> {
        private static transient /* synthetic */ String piRMttUqcw = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

        public PaperBuilder(Conversions conversions, @Nullable WolfVariant internal) {
            super(conversions, internal);
        }

        @Override
        public WolfVariantRegistryEntry.Builder angryClientTextureAsset(ClientTextureAsset angryClientTextureAsset) {
            this.angryClientTextureAsset = this.conversions.asVanilla(Checks.asArgument(angryClientTextureAsset, "angryClientTextureAsset"));
            return this;
        }

        @Override
        public WolfVariantRegistryEntry.Builder wildClientTextureAsset(ClientTextureAsset wildClientTextureAsset) {
            this.wildClientTextureAsset = this.conversions.asVanilla(Checks.asArgument(wildClientTextureAsset, "wildClientTextureAsset"));
            return this;
        }

        @Override
        public WolfVariantRegistryEntry.Builder tameClientTextureAsset(ClientTextureAsset tameClientTextureAsset) {
            this.tameClientTextureAsset = this.conversions.asVanilla(Checks.asArgument(tameClientTextureAsset, "tameClientTextureAsset"));
            return this;
        }

        @Override
        public WolfVariant build() {
            return new WolfVariant(new WolfVariant.AssetInfo(Checks.asConfigured(this.wildClientTextureAsset, "wildClientTextureAsset"), Checks.asConfigured(this.tameClientTextureAsset, "tameClientTextureAsset"), Checks.asConfigured(this.angryClientTextureAsset, "angryClientTextureAsset")), Checks.asConfigured(this.spawnConditions, "spawnConditions"));
        }
    }
}

