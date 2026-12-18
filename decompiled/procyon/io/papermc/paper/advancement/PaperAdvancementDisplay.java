// 
// Decompiled by Procyon v0.6.0
// 

package io.papermc.paper.advancement;

import net.minecraft.core.ClientAsset;
import net.minecraft.advancements.AdvancementType;
import net.minecraft.advancements.Advancement;
import java.util.Objects;
import org.jetbrains.annotations.Nullable;
import org.bukkit.craftbukkit.util.CraftNamespacedKey;
import org.bukkit.NamespacedKey;
import org.bukkit.craftbukkit.inventory.CraftItemStack;
import org.bukkit.inventory.ItemStack;
import io.papermc.paper.adventure.PaperAdventure;
import net.kyori.adventure.text.Component;
import org.jetbrains.annotations.NotNull;
import net.minecraft.advancements.DisplayInfo;

record PaperAdvancementDisplay(DisplayInfo handle) implements AdvancementDisplay {
    @NotNull
    @Override
    public Frame frame() {
        return asPaperFrame(this.handle.getType());
    }
    
    @NotNull
    @Override
    public Component title() {
        return PaperAdventure.asAdventure(this.handle.getTitle());
    }
    
    @NotNull
    @Override
    public Component description() {
        return PaperAdventure.asAdventure(this.handle.getDescription());
    }
    
    @NotNull
    @Override
    public ItemStack icon() {
        return CraftItemStack.asBukkitCopy(this.handle.getIcon());
    }
    
    @Override
    public boolean doesShowToast() {
        return this.handle.shouldShowToast();
    }
    
    @Override
    public boolean doesAnnounceToChat() {
        return this.handle.shouldAnnounceChat();
    }
    
    @Override
    public boolean isHidden() {
        return this.handle.isHidden();
    }
    
    @Nullable
    @Override
    public NamespacedKey backgroundPath() {
        return this.handle.getBackground().map(asset -> CraftNamespacedKey.fromMinecraft(asset.id())).orElse(null);
    }
    
    @NotNull
    @Override
    public Component displayName() {
        return PaperAdventure.asAdventure(Advancement.decorateName(Objects.requireNonNull(this.handle, "cannot build display name for null handle, invalid state")));
    }
    
    @NotNull
    public static Frame asPaperFrame(@NotNull final AdvancementType frameType) {
        return switch (frameType) {
            default -> throw new MatchException(null, null);
            case TASK -> Frame.TASK;
            case CHALLENGE -> Frame.CHALLENGE;
            case GOAL -> Frame.GOAL;
        };
    }
}
