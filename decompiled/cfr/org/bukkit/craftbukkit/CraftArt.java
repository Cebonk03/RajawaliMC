/*
 * Decompiled with CFR 0.152.
 */
package org.bukkit.craftbukkit;

import io.papermc.paper.adventure.PaperAdventure;
import io.papermc.paper.util.OldEnumHolderable;
import net.kyori.adventure.key.Key;
import net.kyori.adventure.text.Component;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.entity.decoration.painting.PaintingVariant;
import org.bukkit.Art;
import org.bukkit.craftbukkit.CraftRegistry;

public class CraftArt
extends OldEnumHolderable<Art, PaintingVariant>
implements Art {
    private static int count = 0;
    private static transient /* synthetic */ String EHSLslymrv = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    public static Art minecraftHolderToBukkit(Holder<PaintingVariant> minecraft) {
        return (Art)CraftRegistry.minecraftHolderToBukkit(minecraft, Registries.PAINTING_VARIANT);
    }

    public static Holder<PaintingVariant> bukkitToMinecraftHolder(Art bukkit) {
        return CraftRegistry.bukkitToMinecraftHolder(bukkit);
    }

    public CraftArt(Holder<PaintingVariant> paintingVariant) {
        super(paintingVariant, count++);
    }

    @Override
    public int getBlockWidth() {
        return ((PaintingVariant)this.getHandle()).width();
    }

    @Override
    public int getBlockHeight() {
        return ((PaintingVariant)this.getHandle()).height();
    }

    @Override
    public Component title() {
        return ((PaintingVariant)this.getHandle()).title().map(PaperAdventure::asAdventure).orElse(null);
    }

    @Override
    public Component author() {
        return ((PaintingVariant)this.getHandle()).author().map(PaperAdventure::asAdventure).orElse(null);
    }

    @Override
    public Key assetId() {
        return PaperAdventure.asAdventure(((PaintingVariant)this.getHandle()).assetId());
    }

    @Override
    public int getId() {
        return CraftRegistry.getMinecraftRegistry(Registries.PAINTING_VARIANT).getId((PaintingVariant)this.getHandle());
    }
}

