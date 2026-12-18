package gg.hoplite.silvera.localization.options;

public final class JsonFormatOptions implements LocaleFormatOptions<String> {
   @Override
   public boolean equals(Object o) {
      return o instanceof JsonFormatOptions;
   }

   @Override
   public int hashCode() {
      return 2;
   }
}
