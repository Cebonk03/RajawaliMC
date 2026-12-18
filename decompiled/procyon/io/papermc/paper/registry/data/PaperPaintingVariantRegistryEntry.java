// 
// Decompiled by Procyon v0.6.0
// 

package io.papermc.paper.registry.data;

import java.util.Optional;
import org.bukkit.Art;
import io.papermc.paper.registry.PaperRegistryBuilder;
import io.papermc.paper.adventure.PaperAdventure;
import net.kyori.adventure.key.Key;
import io.papermc.paper.registry.data.util.Checks;
import net.minecraft.world.entity.decoration.painting.PaintingVariant;
import io.papermc.paper.registry.data.util.Conversions;
import net.minecraft.resources.Identifier;
import net.minecraft.network.chat.Component;
import java.util.OptionalInt;

public class PaperPaintingVariantRegistryEntry implements PaintingVariantRegistryEntry
{
    protected OptionalInt width;
    protected OptionalInt height;
    protected Component title;
    protected Component author;
    protected Identifier assetId;
    protected final Conversions conversions;
    
    public PaperPaintingVariantRegistryEntry(final Conversions conversions, final PaintingVariant internal) {
        this.width = OptionalInt.empty();
        this.height = OptionalInt.empty();
        this.conversions = conversions;
        if (internal == null) {
            return;
        }
        this.width = OptionalInt.of(internal.width());
        this.height = OptionalInt.of(internal.height());
        this.title = internal.title().orElse(null);
        this.author = internal.author().orElse(null);
        this.assetId = internal.assetId();
    }
    
    @Override
    public int width() {
        return Checks.asConfigured(this.width, "width");
    }
    
    @Override
    public int height() {
        return Checks.asConfigured(this.height, "height");
    }
    
    @Override
    public net.kyori.adventure.text.Component title() {
        return (this.title == null) ? null : this.conversions.asAdventure(this.title);
    }
    
    @Override
    public net.kyori.adventure.text.Component author() {
        return (this.author == null) ? null : this.conversions.asAdventure(this.author);
    }
    
    @Override
    public Key assetId() {
        return PaperAdventure.asAdventure(Checks.asConfigured(this.assetId, "assetId"));
    }
    
    public static final class PaperBuilder extends PaperPaintingVariantRegistryEntry implements Builder, PaperRegistryBuilder<PaintingVariant, Art>
    {
        public PaperBuilder(final Conversions conversions, final PaintingVariant internal) {
            super(conversions, internal);
        }
        
        @Override
        public Builder width(final int width) {
            super.width = OptionalInt.of(Checks.asArgumentRange(width, "width", 1, 16));
            return this;
        }
        
        @Override
        public Builder height(final int height) {
            super.height = OptionalInt.of(Checks.asArgumentRange(height, "height", 1, 16));
            return this;
        }
        
        @Override
        public Builder title(final net.kyori.adventure.text.Component title) {
            super.title = super.conversions.asVanilla(title);
            return this;
        }
        
        @Override
        public Builder author(final net.kyori.adventure.text.Component author) {
            super.author = super.conversions.asVanilla(author);
            return this;
        }
        
        @Override
        public Builder assetId(final Key assetId) {
            super.assetId = PaperAdventure.asVanilla(Checks.asArgument(assetId, "assetId"));
            return this;
        }
        
        @Override
        public PaintingVariant build() {
            return new PaintingVariant(this.width(), this.height(), Checks.asConfigured(super.assetId, "assetId"), Optional.ofNullable(super.title), Optional.ofNullable(super.author));
        }
    }
}
