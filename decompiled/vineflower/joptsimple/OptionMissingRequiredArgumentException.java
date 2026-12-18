package joptsimple;

import java.util.Collection;
import java.util.Collections;

class OptionMissingRequiredArgumentException extends OptionException {
   private static final long serialVersionUID = -1L;

   OptionMissingRequiredArgumentException(OptionSpec<?> option) {
      super((Collection<? extends OptionSpec<?>>)Collections.singletonList(option));
   }

   @Override
   Object[] messageArguments() {
      return new Object[]{this.singleOptionString()};
   }
}
