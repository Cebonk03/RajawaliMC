// 
// Decompiled by Procyon v0.6.0
// 

package io.papermc.paper.registry.data;

import org.bukkit.entity.Cat;
import io.papermc.paper.registry.PaperRegistryBuilder;
import io.papermc.paper.registry.data.util.Checks;
import io.papermc.paper.registry.data.client.ClientTextureAsset;
import net.minecraft.world.entity.animal.feline.CatVariant;
import io.papermc.paper.registry.data.util.Conversions;
import net.minecraft.world.entity.variant.SpawnPrioritySelectors;
import net.minecraft.core.ClientAsset;

public class PaperCatTypeRegistryEntry implements CatTypeRegistryEntry
{
    protected ClientAsset.ResourceTexture clientTextureAsset;
    protected SpawnPrioritySelectors spawnConditions;
    protected final Conversions conversions;
    
    public PaperCatTypeRegistryEntry(final Conversions conversions, final CatVariant internal) {
        this.conversions = conversions;
        if (internal == null) {
            this.spawnConditions = SpawnPrioritySelectors.EMPTY;
            return;
        }
        this.clientTextureAsset = internal.assetInfo();
        this.spawnConditions = internal.spawnConditions();
    }
    
    @Override
    public ClientTextureAsset clientTextureAsset() {
        return this.conversions.asBukkit(Checks.asConfigured(this.clientTextureAsset, "clientTextureAsset"));
    }
    
    public static final class PaperBuilder extends PaperCatTypeRegistryEntry implements Builder, PaperRegistryBuilder<CatVariant, Cat.Type>
    {
        public PaperBuilder(final Conversions conversions, final CatVariant internal) {
            super(conversions, internal);
        }
        
        @Override
        public Builder clientTextureAsset(final ClientTextureAsset clientTextureAsset) {
            super.clientTextureAsset = super.conversions.asVanilla(Checks.asArgument(clientTextureAsset, "clientTextureAsset"));
            return this;
        }
        
        @Override
        public CatVariant build() {
            return new CatVariant(Checks.asConfigured(super.clientTextureAsset, "clientTextureAsset"), Checks.asConfigured(super.spawnConditions, "spawnConditions"));
        }
    }
}
