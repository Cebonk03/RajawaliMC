package net.kyori.option.value;

import java.util.regex.Matcher;
import java.util.regex.Pattern;
import net.kyori.option.Option;
import org.jspecify.annotations.Nullable;

final class ValueSources$SystemProperty implements ValueSource {
   private static final Pattern SYSTEM_PROP_SUBST_PATTERN = Pattern.compile("[:/]");
   private static final String SYSTEM_PROPERTY_SEPARATOR = ".";
   private final String prefix;

   ValueSources$SystemProperty(final String prefix) {
      this.prefix = prefix.isEmpty() ? "" : prefix + ".";
   }

   @Override
   public <T> @Nullable T value(final Option<T> option) {
      StringBuffer buf = new StringBuffer(option.id().length() + this.prefix.length());
      buf.append(this.prefix);
      Matcher match = SYSTEM_PROP_SUBST_PATTERN.matcher(option.id());

      while (match.find()) {
         match.appendReplacement(buf, ".");
      }

      match.appendTail(buf);
      String value = System.getProperty(buf.toString());
      return value == null ? null : option.valueType().parse(value);
   }
}
