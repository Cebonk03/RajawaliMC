// 
// Decompiled by Procyon v0.6.0
// 

package io.papermc.paper.registry.data;

import net.minecraft.world.entity.variant.ModelAndTexture;
import org.bukkit.entity.Chicken;
import io.papermc.paper.registry.PaperRegistryBuilder;
import io.papermc.paper.registry.data.util.Checks;
import io.papermc.paper.registry.data.client.ClientTextureAsset;
import io.papermc.paper.registry.data.util.Conversions;
import net.minecraft.world.entity.variant.SpawnPrioritySelectors;
import net.minecraft.core.ClientAsset;
import net.minecraft.world.entity.animal.chicken.ChickenVariant;

public class PaperChickenVariantRegistryEntry implements ChickenVariantRegistryEntry
{
    protected ChickenVariant.ModelType model;
    protected ClientAsset.ResourceTexture clientTextureAsset;
    protected SpawnPrioritySelectors spawnConditions;
    protected final Conversions conversions;
    
    public PaperChickenVariantRegistryEntry(final Conversions conversions, final ChickenVariant internal) {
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
    
    public static final class PaperBuilder extends PaperChickenVariantRegistryEntry implements Builder, PaperRegistryBuilder<ChickenVariant, Chicken.Variant>
    {
        public PaperBuilder(final Conversions conversions, final ChickenVariant internal) {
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
                case NORMAL -> ChickenVariant.ModelType.NORMAL;
                case COLD -> ChickenVariant.ModelType.COLD;
            };
            return this;
        }
        
        @Override
        public ChickenVariant build() {
            return new ChickenVariant(new ModelAndTexture<ChickenVariant.ModelType>(Checks.asConfigured(super.model, "model"), Checks.asConfigured(super.clientTextureAsset, "clientTextureAsset")), Checks.asConfigured(super.spawnConditions, "spawnConditions"));
        }
    }
}
