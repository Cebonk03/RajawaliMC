package gg.hoplite.silvera.localization.options;

public class PlainTextFormatOptions implements LocaleFormatOptions<String> {
   @Override
   public boolean equals(Object o) {
      return o instanceof PlainTextFormatOptions;
   }

   @Override
   public int hashCode() {
      return 1;
   }
}
