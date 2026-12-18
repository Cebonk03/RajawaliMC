// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.craftbukkit.advancement;

import java.util.Iterator;
import net.minecraft.advancements.AdvancementNode;
import com.google.common.collect.ImmutableList;
import net.minecraft.server.ServerAdvancementManager;
import java.util.Optional;
import net.minecraft.resources.Identifier;
import java.util.Objects;
import net.minecraft.server.MinecraftServer;
import io.papermc.paper.adventure.PaperAdventure;
import net.kyori.adventure.text.Component;
import net.minecraft.advancements.DisplayInfo;
import java.util.function.Function;
import io.papermc.paper.advancement.AdvancementDisplay;
import org.bukkit.advancement.AdvancementRequirements;
import java.util.Collections;
import java.util.Collection;
import org.bukkit.craftbukkit.util.CraftNamespacedKey;
import org.bukkit.NamespacedKey;
import net.minecraft.advancements.AdvancementHolder;
import org.bukkit.advancement.Advancement;

public class CraftAdvancement implements Advancement
{
    private final AdvancementHolder handle;
    
    public CraftAdvancement(final AdvancementHolder handle) {
        this.handle = handle;
    }
    
    public AdvancementHolder getHandle() {
        return this.handle;
    }
    
    @Override
    public NamespacedKey getKey() {
        return CraftNamespacedKey.fromMinecraft(this.handle.id());
    }
    
    @Override
    public Collection<String> getCriteria() {
        return Collections.unmodifiableCollection((Collection<? extends String>)this.handle.value().criteria().keySet());
    }
    
    @Override
    public AdvancementRequirements getRequirements() {
        return new CraftAdvancementRequirements(this.handle.value().requirements());
    }
    
    @Override
    public AdvancementDisplay getDisplay() {
        return this.handle.value().display().map(d -> d.paper).orElse(null);
    }
    
    @Deprecated
    public org.bukkit.advancement.AdvancementDisplay getDisplay0() {
        return this.handle.value().display().map((Function<? super DisplayInfo, ? extends org.bukkit.advancement.AdvancementDisplay>)CraftAdvancementDisplay::new).orElse(null);
    }
    
    @Override
    public Component displayName() {
        return PaperAdventure.asAdventure(net.minecraft.advancements.Advancement.name(this.handle));
    }
    
    @Override
    public Advancement getParent() {
        final Optional<Identifier> parent = this.handle.value().parent();
        final ServerAdvancementManager advancements = MinecraftServer.getServer().getAdvancements();
        Objects.requireNonNull(advancements);
        return parent.map((Function<? super Identifier, ?>)advancements::get).map((Function<? super Object, ?>)AdvancementHolder::toBukkit).orElse(null);
    }
    
    @Override
    public Collection<Advancement> getChildren() {
        final ImmutableList.Builder<Advancement> children = ImmutableList.builder();
        final AdvancementNode advancementNode = MinecraftServer.getServer().getAdvancements().tree().get(this.handle);
        if (advancementNode != null) {
            for (final AdvancementNode child : advancementNode.children()) {
                children.add(child.holder().toBukkit());
            }
        }
        return children.build();
    }
    
    @Override
    public Advancement getRoot() {
        final AdvancementNode advancementNode = MinecraftServer.getServer().getAdvancements().tree().get(this.handle);
        return Objects.requireNonNull(advancementNode, "could not find internal advancement node for advancement " + String.valueOf(this.handle.id())).root().holder().toBukkit();
    }
}
