package org.bukkit.craftbukkit.entity;

import com.google.common.base.Preconditions;
import org.bukkit.craftbukkit.CraftServer;
import org.bukkit.entity.Panda;

public class CraftPanda extends CraftAnimals implements Panda {
   public CraftPanda(CraftServer server, net.minecraft.world.entity.animal.panda.Panda entity) {
      super(server, entity);
   }

   public net.minecraft.world.entity.animal.panda.Panda getHandle() {
      return (net.minecraft.world.entity.animal.panda.Panda)super.entity;
   }

   @Override
   public Panda.Gene getMainGene() {
      return fromNms(this.getHandle().getMainGene());
   }

   @Override
   public void setMainGene(Panda.Gene gene) {
      this.getHandle().setMainGene(toNms(gene));
   }

   @Override
   public Panda.Gene getHiddenGene() {
      return fromNms(this.getHandle().getHiddenGene());
   }

   @Override
   public void setHiddenGene(Panda.Gene gene) {
      this.getHandle().setHiddenGene(toNms(gene));
   }

   @Override
   public void setSneezeTicks(int ticks) {
      this.getHandle().setSneezeCounter(ticks);
   }

   @Override
   public int getSneezeTicks() {
      return this.getHandle().getSneezeCounter();
   }

   @Override
   public void setEatingTicks(int ticks) {
      this.getHandle().setEatCounter(ticks);
   }

   @Override
   public int getEatingTicks() {
      return this.getHandle().getEatCounter();
   }

   @Override
   public void setUnhappyTicks(int ticks) {
      this.getHandle().setUnhappyCounter(ticks);
   }

   @Override
   public Panda.Gene getCombinedGene() {
      return fromNms(this.getHandle().getVariant());
   }

   @Override
   public boolean isRolling() {
      return this.getHandle().isRolling();
   }

   @Override
   public void setRolling(boolean flag) {
      this.getHandle().roll(flag);
   }

   @Override
   public boolean isSneezing() {
      return this.getHandle().isSneezing();
   }

   @Override
   public void setSneezing(boolean flag) {
      this.getHandle().sneeze(flag);
   }

   @Override
   public boolean isSitting() {
      return this.getHandle().isSitting();
   }

   @Override
   public void setSitting(boolean flag) {
      this.getHandle().sit(flag);
   }

   @Override
   public boolean isOnBack() {
      return this.getHandle().isOnBack();
   }

   @Override
   public void setOnBack(boolean flag) {
      this.getHandle().setOnBack(flag);
   }

   @Override
   public boolean isEating() {
      return this.getHandle().isEating();
   }

   @Override
   public void setEating(boolean flag) {
      this.getHandle().eat(flag);
   }

   @Override
   public boolean isScared() {
      return this.getHandle().isScared();
   }

   @Override
   public int getUnhappyTicks() {
      return this.getHandle().getUnhappyCounter();
   }

   public static Panda.Gene fromNms(net.minecraft.world.entity.animal.panda.Panda.Gene gene) {
      Preconditions.checkArgument(gene != null, "Gene may not be null");
      return Panda.Gene.values()[gene.ordinal()];
   }

   public static net.minecraft.world.entity.animal.panda.Panda.Gene toNms(Panda.Gene gene) {
      Preconditions.checkArgument(gene != null, "Gene may not be null");
      return net.minecraft.world.entity.animal.panda.Panda.Gene.values()[gene.ordinal()];
   }
}
