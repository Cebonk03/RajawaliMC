package net.minecraft.world;

import com.mojang.serialization.Codec;
import io.papermc.paper.adventure.PaperAdventure;
import java.util.UUID;
import net.kyori.adventure.bossbar.BossBar;
import net.kyori.adventure.bossbar.BossBar.Flag;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.util.StringRepresentable;

public abstract class BossEvent {
   private final UUID id;
   public Component name;
   protected float progress;
   public BossEvent.BossBarColor color;
   public BossEvent.BossBarOverlay overlay;
   protected boolean darkenScreen;
   protected boolean playBossMusic;
   protected boolean createWorldFog;
   public BossBar adventure;

   public BossEvent(UUID id, Component name, BossEvent.BossBarColor color, BossEvent.BossBarOverlay overlay) {
      this.id = id;
      this.name = name;
      this.color = color;
      this.overlay = overlay;
      this.progress = 1.0F;
   }

   public UUID getId() {
      return this.id;
   }

   public Component getName() {
      return this.adventure != null ? PaperAdventure.asVanilla(this.adventure.name()) : this.name;
   }

   public void setName(Component name) {
      if (this.adventure != null) {
         this.adventure.name(PaperAdventure.asAdventure(name));
      }

      this.name = name;
   }

   public float getProgress() {
      return this.adventure != null ? this.adventure.progress() : this.progress;
   }

   public void setProgress(float progress) {
      if (this.adventure != null) {
         this.adventure.progress(progress);
      }

      this.progress = progress;
   }

   public BossEvent.BossBarColor getColor() {
      return this.adventure != null ? PaperAdventure.asVanilla(this.adventure.color()) : this.color;
   }

   public void setColor(BossEvent.BossBarColor color) {
      if (this.adventure != null) {
         this.adventure.color(PaperAdventure.asAdventure(color));
      }

      this.color = color;
   }

   public BossEvent.BossBarOverlay getOverlay() {
      return this.adventure != null ? PaperAdventure.asVanilla(this.adventure.overlay()) : this.overlay;
   }

   public void setOverlay(BossEvent.BossBarOverlay overlay) {
      if (this.adventure != null) {
         this.adventure.overlay(PaperAdventure.asAdventure(overlay));
      }

      this.overlay = overlay;
   }

   public boolean shouldDarkenScreen() {
      return this.adventure != null ? this.adventure.hasFlag(Flag.DARKEN_SCREEN) : this.darkenScreen;
   }

   public BossEvent setDarkenScreen(boolean darkenSky) {
      if (this.adventure != null) {
         PaperAdventure.setFlag(this.adventure, Flag.DARKEN_SCREEN, darkenSky);
      }

      this.darkenScreen = darkenSky;
      return this;
   }

   public boolean shouldPlayBossMusic() {
      return this.adventure != null ? this.adventure.hasFlag(Flag.PLAY_BOSS_MUSIC) : this.playBossMusic;
   }

   public BossEvent setPlayBossMusic(boolean playEndBossMusic) {
      if (this.adventure != null) {
         PaperAdventure.setFlag(this.adventure, Flag.PLAY_BOSS_MUSIC, playEndBossMusic);
      }

      this.playBossMusic = playEndBossMusic;
      return this;
   }

   public BossEvent setCreateWorldFog(boolean createFog) {
      if (this.adventure != null) {
         PaperAdventure.setFlag(this.adventure, Flag.CREATE_WORLD_FOG, createFog);
      }

      this.createWorldFog = createFog;
      return this;
   }

   public boolean shouldCreateWorldFog() {
      return this.adventure != null ? this.adventure.hasFlag(Flag.CREATE_WORLD_FOG) : this.createWorldFog;
   }

   public enum BossBarColor implements StringRepresentable {
      PINK("pink", ChatFormatting.RED),
      BLUE("blue", ChatFormatting.BLUE),
      RED("red", ChatFormatting.DARK_RED),
      GREEN("green", ChatFormatting.GREEN),
      YELLOW("yellow", ChatFormatting.YELLOW),
      PURPLE("purple", ChatFormatting.DARK_BLUE),
      WHITE("white", ChatFormatting.WHITE);

      public static final Codec<BossEvent.BossBarColor> CODEC = StringRepresentable.fromEnum(BossEvent.BossBarColor::values);
      private final String name;
      private final ChatFormatting formatting;

      BossBarColor(final String name, final ChatFormatting formatting) {
         this.name = name;
         this.formatting = formatting;
      }

      public ChatFormatting getFormatting() {
         return this.formatting;
      }

      public String getName() {
         return this.name;
      }

      @Override
      public String getSerializedName() {
         return this.name;
      }
   }

   public enum BossBarOverlay implements StringRepresentable {
      PROGRESS("progress"),
      NOTCHED_6("notched_6"),
      NOTCHED_10("notched_10"),
      NOTCHED_12("notched_12"),
      NOTCHED_20("notched_20");

      public static final Codec<BossEvent.BossBarOverlay> CODEC = StringRepresentable.fromEnum(BossEvent.BossBarOverlay::values);
      private final String name;

      BossBarOverlay(final String name) {
         this.name = name;
      }

      public String getName() {
         return this.name;
      }

      @Override
      public String getSerializedName() {
         return this.name;
      }
   }
}
