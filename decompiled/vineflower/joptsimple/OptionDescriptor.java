package joptsimple;

import java.util.List;
import java.util.Optional;

public interface OptionDescriptor {
   List<String> options();

   String description();

   List<?> defaultValues();

   boolean isRequired();

   boolean acceptsArguments();

   boolean requiresArgument();

   String argumentDescription();

   String argumentTypeIndicator();

   boolean representsNonOptions();

   Optional<ValueConverter<?>> argumentConverter();
}
