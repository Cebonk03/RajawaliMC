// 
// Decompiled by Procyon v0.6.0
// 

package io.papermc.paper.registry.data;

import net.minecraft.world.entity.variant.ModelAndTexture;
import org.bukkit.entity.Cow;
import io.papermc.paper.registry.PaperRegistryBuilder;
import io.papermc.paper.registry.data.util.Checks;
import io.papermc.paper.registry.data.client.ClientTextureAsset;
import io.papermc.paper.registry.data.util.Conversions;
import net.minecraft.world.entity.variant.SpawnPrioritySelectors;
import net.minecraft.core.ClientAsset;
import net.minecraft.world.entity.animal.cow.CowVariant;

public class PaperCowVariantRegistryEntry implements CowVariantRegistryEntry
{
    protected CowVariant.ModelType model;
    protected ClientAsset.ResourceTexture clientTextureAsset;
    protected SpawnPrioritySelectors spawnConditions;
    protected final Conversions conversions;
    
    public PaperCowVariantRegistryEntry(final Conversions conversions, final CowVariant internal) {
        this.model = null;
        this.clientTextureAsset = null;
        this.conversions = conversions;
        if (internal == null) {
            this.spawnConditions = SpawnPrioritySelectors.EMPTY;
            return;
        }
        this.clientTextureAsset = internal.modelAndTexture().asset();
        this.model = internal.modelAndTexture().model();
        this.spawnConditions = internal.spawnConditions();
    }
    
    @Override
    public ClientTextureAsset clientTextureAsset() {
        return this.conversions.asBukkit(Checks.asConfigured(this.clientTextureAsset, "clientTextureAsset"));
    }
    
    @Override
    public Model model() {
        return switch (Checks.asConfigured(this.model, "model")) {
            default -> throw new MatchException(null, null);
            case NORMAL -> Model.NORMAL;
            case COLD -> Model.COLD;
            case WARM -> Model.WARM;
        };
    }
    
    public static final class PaperBuilder extends PaperCowVariantRegistryEntry implements Builder, PaperRegistryBuilder<CowVariant, Cow.Variant>
    {
        public PaperBuilder(final Conversions conversions, final CowVariant internal) {
            super(conversions, internal);
        }
        
        @Override
        public Builder clientTextureAsset(final ClientTextureAsset clientTextureAsset) {
            super.clientTextureAsset = super.conversions.asVanilla(Checks.asArgument(clientTextureAsset, "clientTextureAsset"));
            return this;
        }
        
        @Override
        public Builder model(final Model model) {
            super.model = switch (Checks.asArgument(model, "model")) {
                default -> throw new MatchException(null, null);
                case NORMAL -> CowVariant.ModelType.NORMAL;
                case COLD -> CowVariant.ModelType.COLD;
                case WARM -> CowVariant.ModelType.WARM;
            };
            return this;
        }
        
        @Override
        public CowVariant build() {
            return new CowVariant(new ModelAndTexture<CowVariant.ModelType>(Checks.asConfigured(super.model, "model"), Checks.asConfigured(super.clientTextureAsset, "clientTextureAsset")), super.spawnConditions);
        }
    }
}
