// 
// Decompiled by Procyon v0.6.0
// 

package io.papermc.paper.registry.data;

import org.bukkit.entity.Wolf;
import io.papermc.paper.registry.PaperRegistryBuilder;
import io.papermc.paper.registry.data.util.Checks;
import io.papermc.paper.registry.data.client.ClientTextureAsset;
import net.minecraft.world.entity.animal.wolf.WolfVariant;
import io.papermc.paper.registry.data.util.Conversions;
import net.minecraft.world.entity.variant.SpawnPrioritySelectors;
import net.minecraft.core.ClientAsset;

public class PaperWolfVariantRegistryEntry implements WolfVariantRegistryEntry
{
    protected ClientAsset.ResourceTexture angryClientTextureAsset;
    protected ClientAsset.ResourceTexture wildClientTextureAsset;
    protected ClientAsset.ResourceTexture tameClientTextureAsset;
    protected SpawnPrioritySelectors spawnConditions;
    protected final Conversions conversions;
    
    public PaperWolfVariantRegistryEntry(final Conversions conversions, final WolfVariant internal) {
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
    
    public static final class PaperBuilder extends PaperWolfVariantRegistryEntry implements Builder, PaperRegistryBuilder<WolfVariant, Wolf.Variant>
    {
        public PaperBuilder(final Conversions conversions, final WolfVariant internal) {
            super(conversions, internal);
        }
        
        @Override
        public Builder angryClientTextureAsset(final ClientTextureAsset angryClientTextureAsset) {
            super.angryClientTextureAsset = super.conversions.asVanilla(Checks.asArgument(angryClientTextureAsset, "angryClientTextureAsset"));
            return this;
        }
        
        @Override
        public Builder wildClientTextureAsset(final ClientTextureAsset wildClientTextureAsset) {
            super.wildClientTextureAsset = super.conversions.asVanilla(Checks.asArgument(wildClientTextureAsset, "wildClientTextureAsset"));
            return this;
        }
        
        @Override
        public Builder tameClientTextureAsset(final ClientTextureAsset tameClientTextureAsset) {
            super.tameClientTextureAsset = super.conversions.asVanilla(Checks.asArgument(tameClientTextureAsset, "tameClientTextureAsset"));
            return this;
        }
        
        @Override
        public WolfVariant build() {
            return new WolfVariant(new WolfVariant.AssetInfo(Checks.asConfigured(super.wildClientTextureAsset, "wildClientTextureAsset"), Checks.asConfigured(super.tameClientTextureAsset, "tameClientTextureAsset"), Checks.asConfigured(super.angryClientTextureAsset, "angryClientTextureAsset")), Checks.asConfigured(super.spawnConditions, "spawnConditions"));
        }
    }
}
