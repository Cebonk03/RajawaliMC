package net.kyori.option.value;

import java.util.Locale;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import net.kyori.option.Option;
import org.jspecify.annotations.Nullable;

final class ValueSources$EnvironmentVariable implements ValueSource {
   private static final Pattern ENVIRONMENT_SUBST_PATTERN = Pattern.compile("[:\\-/]");
   private static final String ENVIRONMENT_VAR_SEPARATOR = "_";
   private final String prefix;

   ValueSources$EnvironmentVariable(final String prefix) {
      this.prefix = prefix.isEmpty() ? "" : prefix.toUpperCase(Locale.ROOT) + "_";
   }

   @Override
   public <T> @Nullable T value(final Option<T> option) {
      StringBuffer buf = new StringBuffer(option.id().length() + this.prefix.length());
      buf.append(this.prefix);
      Matcher match = ENVIRONMENT_SUBST_PATTERN.matcher(option.id());

      while (match.find()) {
         match.appendReplacement(buf, "_");
      }

      match.appendTail(buf);
      String value = System.getenv(buf.toString().toUpperCase(Locale.ROOT));
      return value == null ? null : option.valueType().parse(value);
   }
}
