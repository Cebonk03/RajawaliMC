package net.kyori.option;

import java.util.Map;
import java.util.function.Consumer;
import net.kyori.option.value.ValueSource;
import org.jetbrains.annotations.ApiStatus.NonExtendable;
import org.jspecify.annotations.Nullable;

@NonExtendable
public interface OptionState {
   @Deprecated
   static OptionState emptyOptionState() {
      return OptionSchema.globalSchema().emptyState();
   }

   @Deprecated
   static OptionState.Builder optionState() {
      return OptionSchema.globalSchema().stateBuilder();
   }

   @Deprecated
   static OptionState.VersionedBuilder versionedOptionState() {
      return OptionSchema.globalSchema().versionedStateBuilder();
   }

   OptionSchema schema();

   boolean has(final Option<?> option);

   <V> @Nullable V value(final Option<V> option);

   @NonExtendable
   interface Builder {
      <V> OptionState.Builder value(final Option<V> option, final @Nullable V value);

      OptionState.Builder values(final OptionState existing);

      OptionState.Builder values(final ValueSource source);

      OptionState build();
   }

   @NonExtendable
   interface Versioned extends OptionState {
      Map<Integer, OptionState> childStates();

      OptionState.Versioned at(final int version);
   }

   @NonExtendable
   interface VersionedBuilder {
      OptionState.VersionedBuilder version(final int version, final Consumer<OptionState.Builder> versionBuilder);

      OptionState.Versioned build();
   }
}
