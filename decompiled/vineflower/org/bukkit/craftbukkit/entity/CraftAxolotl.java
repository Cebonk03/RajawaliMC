package org.bukkit.craftbukkit.entity;

import com.google.common.base.Preconditions;
import io.papermc.paper.entity.PaperBucketable;
import org.bukkit.craftbukkit.CraftServer;
import org.bukkit.entity.Axolotl;

public class CraftAxolotl extends CraftAnimals implements Axolotl, PaperBucketable {
   public CraftAxolotl(CraftServer server, net.minecraft.world.entity.animal.axolotl.Axolotl entity) {
      super(server, entity);
   }

   public net.minecraft.world.entity.animal.axolotl.Axolotl getHandle() {
      return (net.minecraft.world.entity.animal.axolotl.Axolotl)super.entity;
   }

   @Override
   public boolean isPlayingDead() {
      return this.getHandle().isPlayingDead();
   }

   @Override
   public void setPlayingDead(boolean playingDead) {
      this.getHandle().setPlayingDead(playingDead);
   }

   @Override
   public Axolotl.Variant getVariant() {
      return Axolotl.Variant.values()[this.getHandle().getVariant().ordinal()];
   }

   @Override
   public void setVariant(Axolotl.Variant variant) {
      Preconditions.checkArgument(variant != null, "variant cannot be null");
      this.getHandle().setVariant(net.minecraft.world.entity.animal.axolotl.Axolotl.Variant.byId(variant.ordinal()));
   }
}
