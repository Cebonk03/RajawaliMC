package org.bukkit.craftbukkit.advancement;

import com.google.common.collect.ImmutableList;
import io.papermc.paper.advancement.AdvancementDisplay;
import io.papermc.paper.adventure.PaperAdventure;
import java.util.Collection;
import java.util.Collections;
import java.util.Objects;
import net.kyori.adventure.text.Component;
import net.minecraft.advancements.AdvancementHolder;
import net.minecraft.advancements.AdvancementNode;
import net.minecraft.server.MinecraftServer;
import org.bukkit.NamespacedKey;
import org.bukkit.advancement.Advancement;
import org.bukkit.advancement.AdvancementRequirements;
import org.bukkit.craftbukkit.util.CraftNamespacedKey;

public class CraftAdvancement implements Advancement {
   private final AdvancementHolder handle;

   public CraftAdvancement(AdvancementHolder handle) {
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
      return Collections.unmodifiableCollection(this.handle.value().criteria().keySet());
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
      return this.handle.value().display().map(CraftAdvancementDisplay::new).orElse(null);
   }

   @Override
   public Component displayName() {
      return PaperAdventure.asAdventure(net.minecraft.advancements.Advancement.name(this.handle));
   }

   @Override
   public Advancement getParent() {
      return this.handle.value().parent().map(MinecraftServer.getServer().getAdvancements()::get).map(AdvancementHolder::toBukkit).orElse(null);
   }

   @Override
   public Collection<Advancement> getChildren() {
      ImmutableList.Builder<Advancement> children = ImmutableList.builder();
      AdvancementNode advancementNode = MinecraftServer.getServer().getAdvancements().tree().get(this.handle);
      if (advancementNode != null) {
         for (AdvancementNode child : advancementNode.children()) {
            children.add(child.holder().toBukkit());
         }
      }

      return children.build();
   }

   @Override
   public Advancement getRoot() {
      AdvancementNode advancementNode = MinecraftServer.getServer().getAdvancements().tree().get(this.handle);
      return Objects.requireNonNull(advancementNode, "could not find internal advancement node for advancement " + this.handle.id()).root().holder().toBukkit();
   }
}
