package net.md_5.bungee.api.chat;

import java.awt.Color;
import java.util.ArrayList;
import java.util.List;
import lombok.Generated;
import net.md_5.bungee.api.ChatColor;
import net.md_5.bungee.api.chat.ComponentBuilder.FormatRetention;

@Deprecated
public abstract class BaseComponent {
   @Deprecated
   BaseComponent parent;
   @Deprecated
   private ComponentStyle style = new ComponentStyle();
   @Deprecated
   private String insertion;
   @Deprecated
   private List<BaseComponent> extra;
   @Deprecated
   private ClickEvent clickEvent;
   @Deprecated
   private HoverEvent hoverEvent;
   @Deprecated
   private transient boolean reset;

   @Deprecated
   public BaseComponent() {
   }

   @Deprecated
   BaseComponent(BaseComponent old) {
      this.copyFormatting(old, FormatRetention.ALL, true);
      if (old.getExtra() != null) {
         for (BaseComponent extra : old.getExtra()) {
            this.addExtra(extra.duplicate());
         }
      }
   }

   @Deprecated
   public void copyFormatting(BaseComponent component) {
      this.copyFormatting(component, FormatRetention.ALL, true);
   }

   @Deprecated
   public void copyFormatting(BaseComponent component, boolean replace) {
      this.copyFormatting(component, FormatRetention.ALL, replace);
   }

   @Deprecated
   public void copyFormatting(BaseComponent component, FormatRetention retention, boolean replace) {
      if (retention == FormatRetention.EVENTS || retention == FormatRetention.ALL) {
         if (replace || this.clickEvent == null) {
            this.setClickEvent(component.getClickEvent());
         }

         if (replace || this.hoverEvent == null) {
            this.setHoverEvent(component.getHoverEvent());
         }
      }

      if (retention == FormatRetention.FORMATTING || retention == FormatRetention.ALL) {
         if (replace || !this.style.hasColor()) {
            this.setColor(component.getColorRaw());
         }

         if (replace || !this.style.hasShadowColor()) {
            this.setShadowColor(component.getShadowColorRaw());
         }

         if (replace || !this.style.hasFont()) {
            this.setFont(component.getFontRaw());
         }

         if (replace || this.style.isBoldRaw() == null) {
            this.setBold(component.isBoldRaw());
         }

         if (replace || this.style.isItalicRaw() == null) {
            this.setItalic(component.isItalicRaw());
         }

         if (replace || this.style.isUnderlinedRaw() == null) {
            this.setUnderlined(component.isUnderlinedRaw());
         }

         if (replace || this.style.isStrikethroughRaw() == null) {
            this.setStrikethrough(component.isStrikethroughRaw());
         }

         if (replace || this.style.isObfuscatedRaw() == null) {
            this.setObfuscated(component.isObfuscatedRaw());
         }

         if (replace || this.insertion == null) {
            this.setInsertion(component.getInsertion());
         }
      }
   }

   @Deprecated
   public void retain(FormatRetention retention) {
      if (retention == FormatRetention.FORMATTING || retention == FormatRetention.NONE) {
         this.setClickEvent(null);
         this.setHoverEvent(null);
      }

      if (retention == FormatRetention.EVENTS || retention == FormatRetention.NONE) {
         this.setColor(null);
         this.setShadowColor(null);
         this.setBold(null);
         this.setItalic(null);
         this.setUnderlined(null);
         this.setStrikethrough(null);
         this.setObfuscated(null);
         this.setInsertion(null);
      }
   }

   @Deprecated
   public abstract BaseComponent duplicate();

   @Deprecated
   public BaseComponent duplicateWithoutFormatting() {
      BaseComponent component = this.duplicate();
      component.retain(FormatRetention.NONE);
      return component;
   }

   @Deprecated
   public static String toLegacyText(BaseComponent... components) {
      StringBuilder builder = new StringBuilder();

      for (BaseComponent msg : components) {
         builder.append(msg.toLegacyText());
      }

      return builder.toString();
   }

   @Deprecated
   public static String toPlainText(BaseComponent... components) {
      StringBuilder builder = new StringBuilder();

      for (BaseComponent msg : components) {
         builder.append(msg.toPlainText());
      }

      return builder.toString();
   }

   @Deprecated
   public void setStyle(ComponentStyle style) {
      this.style = style != null ? style.clone() : new ComponentStyle();
   }

   @Deprecated
   public void setColor(ChatColor color) {
      this.style.setColor(color);
   }

   @Deprecated
   public ChatColor getColor() {
      if (!this.style.hasColor()) {
         return this.parent == null ? ChatColor.WHITE : this.parent.getColor();
      } else {
         return this.style.getColor();
      }
   }

   @Deprecated
   public ChatColor getColorRaw() {
      return this.style.getColor();
   }

   @Deprecated
   public void setShadowColor(Color color) {
      this.style.setShadowColor(color);
   }

   @Deprecated
   public Color getShadowColor() {
      if (!this.style.hasShadowColor()) {
         return this.parent == null ? null : this.parent.getShadowColor();
      } else {
         return this.style.getShadowColor();
      }
   }

   @Deprecated
   public Color getShadowColorRaw() {
      return this.style.getShadowColor();
   }

   @Deprecated
   public void setFont(String font) {
      this.style.setFont(font);
   }

   @Deprecated
   public String getFont() {
      if (!this.style.hasFont()) {
         return this.parent == null ? null : this.parent.getFont();
      } else {
         return this.style.getFont();
      }
   }

   @Deprecated
   public String getFontRaw() {
      return this.style.getFont();
   }

   @Deprecated
   public void setBold(Boolean bold) {
      this.style.setBold(bold);
   }

   @Deprecated
   public boolean isBold() {
      return this.style.isBoldRaw() != null ? this.style.isBold() : this.parent != null && this.parent.isBold();
   }

   @Deprecated
   public Boolean isBoldRaw() {
      return this.style.isBoldRaw();
   }

   @Deprecated
   public void setItalic(Boolean italic) {
      this.style.setItalic(italic);
   }

   @Deprecated
   public boolean isItalic() {
      return this.style.isItalicRaw() != null ? this.style.isItalic() : this.parent != null && this.parent.isItalic();
   }

   @Deprecated
   public Boolean isItalicRaw() {
      return this.style.isItalicRaw();
   }

   @Deprecated
   public void setUnderlined(Boolean underlined) {
      this.style.setUnderlined(underlined);
   }

   @Deprecated
   public boolean isUnderlined() {
      return this.style.isUnderlinedRaw() != null ? this.style.isUnderlined() : this.parent != null && this.parent.isUnderlined();
   }

   @Deprecated
   public Boolean isUnderlinedRaw() {
      return this.style.isUnderlinedRaw();
   }

   @Deprecated
   public void setStrikethrough(Boolean strikethrough) {
      this.style.setStrikethrough(strikethrough);
   }

   @Deprecated
   public boolean isStrikethrough() {
      return this.style.isStrikethroughRaw() != null ? this.style.isStrikethrough() : this.parent != null && this.parent.isStrikethrough();
   }

   @Deprecated
   public Boolean isStrikethroughRaw() {
      return this.style.isStrikethroughRaw();
   }

   @Deprecated
   public void setObfuscated(Boolean obfuscated) {
      this.style.setObfuscated(obfuscated);
   }

   @Deprecated
   public boolean isObfuscated() {
      return this.style.isObfuscatedRaw() != null ? this.style.isObfuscated() : this.parent != null && this.parent.isObfuscated();
   }

   @Deprecated
   public Boolean isObfuscatedRaw() {
      return this.style.isObfuscatedRaw();
   }

   @Deprecated
   public void applyStyle(ComponentStyle style) {
      if (style.hasColor()) {
         this.setColor(style.getColor());
      }

      if (style.hasShadowColor()) {
         this.setShadowColor(style.getShadowColor());
      }

      if (style.hasFont()) {
         this.setFont(style.getFont());
      }

      if (style.isBoldRaw() != null) {
         this.setBold(style.isBoldRaw());
      }

      if (style.isItalicRaw() != null) {
         this.setItalic(style.isItalicRaw());
      }

      if (style.isUnderlinedRaw() != null) {
         this.setUnderlined(style.isUnderlinedRaw());
      }

      if (style.isStrikethroughRaw() != null) {
         this.setStrikethrough(style.isStrikethroughRaw());
      }

      if (style.isObfuscatedRaw() != null) {
         this.setObfuscated(style.isObfuscatedRaw());
      }
   }

   @Deprecated
   public void setExtra(List<BaseComponent> components) {
      for (BaseComponent component : components) {
         component.parent = this;
      }

      this.extra = components;
   }

   @Deprecated
   public void addExtra(String text) {
      this.addExtra(new TextComponent(text));
   }

   @Deprecated
   public void addExtra(BaseComponent component) {
      if (this.extra == null) {
         this.extra = new ArrayList<>();
      }

      component.parent = this;
      this.extra.add(component);
   }

   @Deprecated
   public boolean hasStyle() {
      return !this.style.isEmpty();
   }

   @Deprecated
   public boolean hasFormatting() {
      return this.hasStyle() || this.insertion != null || this.hoverEvent != null || this.clickEvent != null;
   }

   @Deprecated
   public String toPlainText() {
      StringBuilder builder = new StringBuilder();
      this.toPlainText(builder);
      return builder.toString();
   }

   @Deprecated
   void toPlainText(StringBuilder builder) {
      if (this.extra != null) {
         for (BaseComponent e : this.extra) {
            e.toPlainText(builder);
         }
      }
   }

   @Deprecated
   public String toLegacyText() {
      StringBuilder builder = new StringBuilder();
      this.toLegacyText(builder);
      return builder.toString();
   }

   @Deprecated
   void toLegacyText(StringBuilder builder) {
      if (this.extra != null) {
         for (BaseComponent e : this.extra) {
            e.toLegacyText(builder);
         }
      }
   }

   @Deprecated
   void addFormat(StringBuilder builder) {
      builder.append(this.getColor());
      if (this.isBold()) {
         builder.append(ChatColor.BOLD);
      }

      if (this.isItalic()) {
         builder.append(ChatColor.ITALIC);
      }

      if (this.isUnderlined()) {
         builder.append(ChatColor.UNDERLINE);
      }

      if (this.isStrikethrough()) {
         builder.append(ChatColor.STRIKETHROUGH);
      }

      if (this.isObfuscated()) {
         builder.append(ChatColor.MAGIC);
      }
   }

   @Deprecated
   @Generated
   public void setInsertion(String insertion) {
      this.insertion = insertion;
   }

   @Deprecated
   @Generated
   public void setClickEvent(ClickEvent clickEvent) {
      this.clickEvent = clickEvent;
   }

   @Deprecated
   @Generated
   public void setHoverEvent(HoverEvent hoverEvent) {
      this.hoverEvent = hoverEvent;
   }

   @Deprecated
   @Generated
   public void setReset(boolean reset) {
      this.reset = reset;
   }

   @Deprecated
   @Generated
   @Override
   public String toString() {
      return "BaseComponent(style="
         + this.getStyle()
         + ", insertion="
         + this.getInsertion()
         + ", extra="
         + this.getExtra()
         + ", clickEvent="
         + this.getClickEvent()
         + ", hoverEvent="
         + this.getHoverEvent()
         + ", reset="
         + this.isReset()
         + ")";
   }

   @Deprecated
   @Generated
   @Override
   public boolean equals(Object o) {
      if (o == this) {
         return true;
      }

      if (!(o instanceof BaseComponent)) {
         return false;
      }

      BaseComponent other = (BaseComponent)o;
      if (!other.canEqual(this)) {
         return false;
      }

      Object this$style = this.getStyle();
      Object other$style = other.getStyle();
      if (this$style == null ? other$style == null : this$style.equals(other$style)) {
         Object this$insertion = this.getInsertion();
         Object other$insertion = other.getInsertion();
         if (this$insertion == null ? other$insertion == null : this$insertion.equals(other$insertion)) {
            Object this$extra = this.getExtra();
            Object other$extra = other.getExtra();
            if (this$extra == null ? other$extra == null : this$extra.equals(other$extra)) {
               Object this$clickEvent = this.getClickEvent();
               Object other$clickEvent = other.getClickEvent();
               if (this$clickEvent == null ? other$clickEvent == null : this$clickEvent.equals(other$clickEvent)) {
                  Object this$hoverEvent = this.getHoverEvent();
                  Object other$hoverEvent = other.getHoverEvent();
                  return this$hoverEvent == null ? other$hoverEvent == null : this$hoverEvent.equals(other$hoverEvent);
               } else {
                  return false;
               }
            } else {
               return false;
            }
         } else {
            return false;
         }
      } else {
         return false;
      }
   }

   @Deprecated
   @Generated
   protected boolean canEqual(Object other) {
      return other instanceof BaseComponent;
   }

   @Deprecated
   @Generated
   @Override
   public int hashCode() {
      int PRIME = 59;
      int result = 1;
      Object $style = this.getStyle();
      result = result * 59 + ($style == null ? 43 : $style.hashCode());
      Object $insertion = this.getInsertion();
      result = result * 59 + ($insertion == null ? 43 : $insertion.hashCode());
      Object $extra = this.getExtra();
      result = result * 59 + ($extra == null ? 43 : $extra.hashCode());
      Object $clickEvent = this.getClickEvent();
      result = result * 59 + ($clickEvent == null ? 43 : $clickEvent.hashCode());
      Object $hoverEvent = this.getHoverEvent();
      return result * 59 + ($hoverEvent == null ? 43 : $hoverEvent.hashCode());
   }

   @Deprecated
   @Generated
   public ComponentStyle getStyle() {
      return this.style;
   }

   @Deprecated
   @Generated
   public String getInsertion() {
      return this.insertion;
   }

   @Deprecated
   @Generated
   public List<BaseComponent> getExtra() {
      return this.extra;
   }

   @Deprecated
   @Generated
   public ClickEvent getClickEvent() {
      return this.clickEvent;
   }

   @Deprecated
   @Generated
   public HoverEvent getHoverEvent() {
      return this.hoverEvent;
   }

   @Deprecated
   @Generated
   public boolean isReset() {
      return this.reset;
   }
}
