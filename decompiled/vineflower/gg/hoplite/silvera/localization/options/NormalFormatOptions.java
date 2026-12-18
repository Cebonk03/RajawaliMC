package gg.hoplite.silvera.localization.options;

import net.kyori.adventure.text.Component;

public class NormalFormatOptions implements LocaleFormatOptions<Component> {
   @Override
   public boolean equals(Object o) {
      return o instanceof NormalFormatOptions;
   }

   @Override
   public int hashCode() {
      return 0;
   }
}
