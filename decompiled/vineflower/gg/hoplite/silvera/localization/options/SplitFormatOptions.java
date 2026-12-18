package gg.hoplite.silvera.localization.options;

import java.util.List;
import net.kyori.adventure.text.Component;

public class SplitFormatOptions implements LocaleFormatOptions<List<Component>> {
   private final int splitLength;
   private boolean centered = false;

   public SplitFormatOptions() {
      this(40);
   }

   public SplitFormatOptions(int length) {
      this.splitLength = length;
   }

   public SplitFormatOptions centered() {
      this.centered = true;
      return this;
   }

   public SplitFormatOptions centered(boolean centered) {
      this.centered = centered;
      return this;
   }

   public int getSplitLength() {
      return this.splitLength;
   }

   public boolean isCentered() {
      return this.centered;
   }

   @Override
   public boolean equals(Object o) {
      if (this == o) {
         return true;
      } else {
         return !(o instanceof SplitFormatOptions that) ? false : this.splitLength == that.splitLength && this.centered == that.centered;
      }
   }

   @Override
   public int hashCode() {
      return (this.centered ? 1 : -1) * (4 + this.splitLength);
   }
}
