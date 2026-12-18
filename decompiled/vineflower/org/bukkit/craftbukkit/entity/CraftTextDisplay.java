package org.bukkit.craftbukkit.entity;

import com.google.common.base.Preconditions;
import io.papermc.paper.adventure.PaperAdventure;
import net.kyori.adventure.text.Component;
import net.minecraft.world.entity.Display;
import org.bukkit.Color;
import org.bukkit.craftbukkit.CraftServer;
import org.bukkit.craftbukkit.util.CraftChatMessage;
import org.bukkit.entity.TextDisplay;

public class CraftTextDisplay extends CraftDisplay implements TextDisplay {
   public CraftTextDisplay(CraftServer server, Display.TextDisplay entity) {
      super(server, entity);
   }

   public Display.TextDisplay getHandle() {
      return (Display.TextDisplay)super.entity;
   }

   @Override
   public String getText() {
      return CraftChatMessage.fromComponent(this.getHandle().getText());
   }

   @Override
   public void setText(String text) {
      this.getHandle().setText(CraftChatMessage.fromString(text, true)[0]);
   }

   @Override
   public Component text() {
      return PaperAdventure.asAdventure(this.getHandle().getText());
   }

   @Override
   public void text(Component text) {
      this.getHandle().setText(text == null ? net.minecraft.network.chat.Component.empty() : PaperAdventure.asVanilla(text));
   }

   @Override
   public int getLineWidth() {
      return this.getHandle().getLineWidth();
   }

   @Override
   public void setLineWidth(int width) {
      this.getHandle().getEntityData().set(Display.TextDisplay.DATA_LINE_WIDTH_ID, width);
   }

   @Override
   public Color getBackgroundColor() {
      int color = this.getHandle().getBackgroundColor();
      return color == 1073741824 ? null : Color.fromARGB(color);
   }

   @Override
   public void setBackgroundColor(Color color) {
      if (color == null) {
         this.getHandle().getEntityData().set(Display.TextDisplay.DATA_BACKGROUND_COLOR_ID, 1073741824);
      } else {
         this.getHandle().getEntityData().set(Display.TextDisplay.DATA_BACKGROUND_COLOR_ID, color.asARGB());
      }
   }

   @Override
   public byte getTextOpacity() {
      return this.getHandle().getTextOpacity();
   }

   @Override
   public void setTextOpacity(byte opacity) {
      this.getHandle().setTextOpacity(opacity);
   }

   @Override
   public boolean isShadowed() {
      return this.getFlag(1);
   }

   @Override
   public void setShadowed(boolean shadow) {
      this.setFlag(1, shadow);
   }

   @Override
   public boolean isSeeThrough() {
      return this.getFlag(2);
   }

   @Override
   public void setSeeThrough(boolean seeThrough) {
      this.setFlag(2, seeThrough);
   }

   @Override
   public boolean isDefaultBackground() {
      return this.getFlag(4);
   }

   @Override
   public void setDefaultBackground(boolean defaultBackground) {
      this.setFlag(4, defaultBackground);
   }

   @Override
   public TextDisplay.TextAlignment getAlignment() {
      Display.TextDisplay.Align nms = Display.TextDisplay.getAlign(this.getHandle().getFlags());
      return TextDisplay.TextAlignment.valueOf(nms.name());
   }

   @Override
   public void setAlignment(TextDisplay.TextAlignment alignment) {
      Preconditions.checkArgument(alignment != null, "Alignment cannot be null");
      switch (alignment) {
         case LEFT:
            this.setFlag(8, true);
            this.setFlag(16, false);
            break;
         case RIGHT:
            this.setFlag(8, false);
            this.setFlag(16, true);
            break;
         case CENTER:
            this.setFlag(8, false);
            this.setFlag(16, false);
            break;
         default:
            throw new IllegalArgumentException("Unknown alignment " + alignment);
      }
   }

   private boolean getFlag(int flag) {
      return (this.getHandle().getFlags() & flag) != 0;
   }

   private void setFlag(int flag, boolean set) {
      byte flagBits = this.getHandle().getFlags();
      if (set) {
         flagBits = (byte)(flagBits | flag);
      } else {
         flagBits = (byte)(flagBits & ~flag);
      }

      this.getHandle().setFlags(flagBits);
   }
}
