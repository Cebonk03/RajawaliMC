package gg.hoplite.silvera.localization.options;

import net.kyori.adventure.text.Component;

public class CenteredFormatOptions implements LocaleFormatOptions<Component> {
   public SplitFormatOptions split() {
      SplitFormatOptions slf = new SplitFormatOptions();
      return slf.centered();
   }

   public SplitFormatOptions split(int length) {
      SplitFormatOptions slf = new SplitFormatOptions(length);
      return slf.centered();
   }

   @Override
   public boolean equals(Object o) {
      return o instanceof CenteredFormatOptions;
   }

   @Override
   public int hashCode() {
      return 3;
   }
}
