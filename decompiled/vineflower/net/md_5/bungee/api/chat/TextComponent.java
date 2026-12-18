package net.md_5.bungee.api.chat;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.function.Consumer;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import lombok.Generated;
import net.md_5.bungee.api.ChatColor;
import net.md_5.bungee.api.chat.ClickEvent.Action;

@Deprecated
public final class TextComponent extends BaseComponent {
   @Deprecated
   private static final Pattern url = Pattern.compile("^(?:(https?)://)?([-\\w_\\.]{2,}\\.[a-z]{2,4})(/\\S*)?$");
   @Deprecated
   private String text;

   @Deprecated
   public static BaseComponent fromLegacy(String message) {
      return fromLegacy(message, ChatColor.WHITE);
   }

   @Deprecated
   public static BaseComponent fromLegacy(String message, ChatColor defaultColor) {
      ComponentBuilder componentBuilder = new ComponentBuilder();
      populateComponentStructure(message, defaultColor, componentBuilder::append);
      return componentBuilder.build();
   }

   @Deprecated
   public static BaseComponent[] fromLegacyText(String message) {
      return fromLegacyText(message, ChatColor.WHITE);
   }

   @Deprecated
   public static BaseComponent[] fromLegacyText(String message, ChatColor defaultColor) {
      ArrayList<BaseComponent> components = new ArrayList<>();
      populateComponentStructure(message, defaultColor, components::add);
      return components.toArray(new BaseComponent[0]);
   }

   @Deprecated
   private static void populateComponentStructure(String message, ChatColor defaultColor, Consumer<BaseComponent> appender) {
      StringBuilder builder = new StringBuilder();
      TextComponent component = new TextComponent();
      Matcher matcher = url.matcher(message);

      for (int i = 0; i < message.length(); i++) {
         char c = message.charAt(i);
         if (c == 167) {
            if (++i >= message.length()) {
               break;
            }

            c = message.charAt(i);
            if (c >= 'A' && c <= 'Z') {
               c = (char)(c + ' ');
            }

            ChatColor format;
            if (c == 'x' && i + 12 < message.length()) {
               StringBuilder hex = new StringBuilder("#");

               for (int j = 0; j < 6; j++) {
                  hex.append(message.charAt(i + 2 + j * 2));
               }

               try {
                  format = ChatColor.of(hex.toString());
               } catch (IllegalArgumentException ex) {
                  format = null;
               }

               i += 12;
            } else {
               format = ChatColor.getByChar(c);
            }

            if (format != null) {
               if (builder.length() > 0) {
                  TextComponent old = component;
                  component = new TextComponent(old);
                  old.setText(builder.toString());
                  builder = new StringBuilder();
                  appender.accept(old);
               }

               if (format == ChatColor.BOLD) {
                  component.setBold(true);
               } else if (format == ChatColor.ITALIC) {
                  component.setItalic(true);
               } else if (format == ChatColor.UNDERLINE) {
                  component.setUnderlined(true);
               } else if (format == ChatColor.STRIKETHROUGH) {
                  component.setStrikethrough(true);
               } else if (format == ChatColor.MAGIC) {
                  component.setObfuscated(true);
               } else {
                  if (format == ChatColor.RESET) {
                     format = defaultColor;
                  }

                  component = new TextComponent();
                  component.setColor(format);
                  component.setReset(true);
               }
            }
         } else {
            int pos = message.indexOf(32, i);
            if (pos == -1) {
               pos = message.length();
            }

            if (matcher.region(i, pos).find()) {
               if (builder.length() > 0) {
                  TextComponent old = component;
                  component = new TextComponent(old);
                  old.setText(builder.toString());
                  builder = new StringBuilder();
                  appender.accept(old);
               }

               TextComponent old = component;
               component = new TextComponent(old);
               String urlString = message.substring(i, pos);
               component.setText(urlString);
               component.setClickEvent(new ClickEvent(Action.OPEN_URL, urlString.startsWith("http") ? urlString : "http://" + urlString));
               appender.accept(component);
               i += pos - i - 1;
               component = old;
            } else {
               builder.append(c);
            }
         }
      }

      component.setText(builder.toString());
      appender.accept(component);
   }

   @Deprecated
   public static BaseComponent fromArray(BaseComponent... components) {
      if (components == null) {
         return null;
      } else {
         return components.length == 1 ? components[0] : new TextComponent(components);
      }
   }

   @Deprecated
   public TextComponent() {
      this.text = "";
   }

   @Deprecated
   public TextComponent(TextComponent textComponent) {
      super(textComponent);
      this.setText(textComponent.getText());
   }

   @Deprecated
   public TextComponent(BaseComponent... extras) {
      this();
      if (extras.length != 0) {
         this.setExtra(new ArrayList<>(Arrays.asList(extras)));
      }
   }

   @Deprecated
   public TextComponent duplicate() {
      return new TextComponent(this);
   }

   @Deprecated
   @Override
   protected void toPlainText(StringBuilder builder) {
      builder.append(this.text);
      super.toPlainText(builder);
   }

   @Deprecated
   @Override
   protected void toLegacyText(StringBuilder builder) {
      this.addFormat(builder);
      builder.append(this.text);
      super.toLegacyText(builder);
   }

   @Deprecated
   @Override
   public String toString() {
      return "TextComponent{text=" + this.text + ", " + super.toString() + '}';
   }

   @Deprecated
   @Generated
   public String getText() {
      return this.text;
   }

   @Deprecated
   @Generated
   public void setText(String text) {
      this.text = text;
   }

   @Deprecated
   @Generated
   public TextComponent(String text) {
      this.text = text;
   }

   @Deprecated
   @Generated
   @Override
   public boolean equals(Object o) {
      if (o == this) {
         return true;
      }

      if (!(o instanceof TextComponent)) {
         return false;
      }

      TextComponent other = (TextComponent)o;
      if (!other.canEqual(this)) {
         return false;
      }

      if (!super.equals(o)) {
         return false;
      }

      Object this$text = this.getText();
      Object other$text = other.getText();
      return this$text == null ? other$text == null : this$text.equals(other$text);
   }

   @Deprecated
   @Generated
   @Override
   protected boolean canEqual(Object other) {
      return other instanceof TextComponent;
   }

   @Deprecated
   @Generated
   @Override
   public int hashCode() {
      int PRIME = 59;
      int result = super.hashCode();
      Object $text = this.getText();
      return result * 59 + ($text == null ? 43 : $text.hashCode());
   }
}
