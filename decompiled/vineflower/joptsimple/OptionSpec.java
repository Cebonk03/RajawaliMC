package joptsimple;

import java.util.List;
import java.util.Optional;

public interface OptionSpec<V> {
   List<V> values(OptionSet var1);

   V value(OptionSet var1);

   default Optional<V> valueOptional(OptionSet detectedOptions) {
      return Optional.ofNullable(this.value(detectedOptions));
   }

   List<String> options();

   boolean isForHelp();
}
