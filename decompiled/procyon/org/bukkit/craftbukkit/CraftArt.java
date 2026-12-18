// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.craftbukkit;

import io.papermc.paper.registry.HolderableBase;
import net.kyori.adventure.key.Key;
import java.util.function.Function;
import io.papermc.paper.adventure.PaperAdventure;
import net.kyori.adventure.text.Component;
import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceKey;
import net.minecraft.core.registries.Registries;
import net.minecraft.core.Holder;
import net.minecraft.world.entity.decoration.painting.PaintingVariant;
import org.bukkit.Art;
import io.papermc.paper.util.OldEnumHolderable;

public class CraftArt extends OldEnumHolderable<Art, PaintingVariant> implements Art
{
    private static int count;
    
    public static Art minecraftHolderToBukkit(final Holder<PaintingVariant> minecraft) {
        return CraftRegistry.minecraftHolderToBukkit(minecraft, Registries.PAINTING_VARIANT);
    }
    
    public static Holder<PaintingVariant> bukkitToMinecraftHolder(final Art bukkit) {
        return CraftRegistry.bukkitToMinecraftHolder(bukkit);
    }
    
    public CraftArt(final Holder<PaintingVariant> paintingVariant) {
        super(paintingVariant, CraftArt.count++);
    }
    
    @Override
    public int getBlockWidth() {
        return ((HolderableBase<PaintingVariant>)this).getHandle().width();
    }
    
    @Override
    public int getBlockHeight() {
        return ((HolderableBase<PaintingVariant>)this).getHandle().height();
    }
    
    @Override
    public Component title() {
        return ((HolderableBase<PaintingVariant>)this).getHandle().title().map((Function<? super net.minecraft.network.chat.Component, ? extends Component>)PaperAdventure::asAdventure).orElse(null);
    }
    
    @Override
    public Component author() {
        return ((HolderableBase<PaintingVariant>)this).getHandle().author().map((Function<? super net.minecraft.network.chat.Component, ? extends Component>)PaperAdventure::asAdventure).orElse(null);
    }
    
    @Override
    public Key assetId() {
        return PaperAdventure.asAdventure(((HolderableBase<PaintingVariant>)this).getHandle().assetId());
    }
    
    @Override
    public int getId() {
        return CraftRegistry.getMinecraftRegistry((ResourceKey<? extends Registry<PaintingVariant>>)Registries.PAINTING_VARIANT).getId(((HolderableBase<PaintingVariant>)this).getHandle());
    }
    
    static {
        CraftArt.count = 0;
    }
}
