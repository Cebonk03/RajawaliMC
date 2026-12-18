// 
// Decompiled by Procyon v0.6.0
// 

package io.papermc.paper.registry.data;

import net.minecraft.world.entity.variant.ModelAndTexture;
import org.bukkit.entity.Pig;
import io.papermc.paper.registry.PaperRegistryBuilder;
import io.papermc.paper.registry.data.util.Checks;
import io.papermc.paper.registry.data.client.ClientTextureAsset;
import io.papermc.paper.registry.data.util.Conversions;
import net.minecraft.world.entity.variant.SpawnPrioritySelectors;
import net.minecraft.core.ClientAsset;
import net.minecraft.world.entity.animal.pig.PigVariant;

public class PaperPigVariantRegistryEntry implements PigVariantRegistryEntry
{
    protected PigVariant.ModelType model;
    protected ClientAsset.ResourceTexture clientTextureAsset;
    protected SpawnPrioritySelectors spawnConditions;
    protected final Conversions conversions;
    
    public PaperPigVariantRegistryEntry(final Conversions conversions, final PigVariant internal) {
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
        };
    }
    
    public static final class PaperBuilder extends PaperPigVariantRegistryEntry implements Builder, PaperRegistryBuilder<PigVariant, Pig.Variant>
    {
        public PaperBuilder(final Conversions conversions, final PigVariant internal) {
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
                case NORMAL -> PigVariant.ModelType.NORMAL;
                case COLD -> PigVariant.ModelType.COLD;
            };
            return this;
        }
        
        @Override
        public PigVariant build() {
            return new PigVariant(new ModelAndTexture<PigVariant.ModelType>(Checks.asConfigured(super.model, "model"), Checks.asConfigured(super.clientTextureAsset, "clientTextureAsset")), Checks.asConfigured(super.spawnConditions, "spawnConditions"));
        }
    }
}
