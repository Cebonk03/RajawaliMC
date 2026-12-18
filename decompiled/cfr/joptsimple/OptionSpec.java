/*
 * Decompiled with CFR 0.152.
 */
package joptsimple;

import java.util.List;
import java.util.Optional;
import joptsimple.OptionSet;

public interface OptionSpec<V> {
    public List<V> values(OptionSet var1);

    public V value(OptionSet var1);

    default public Optional<V> valueOptional(OptionSet detectedOptions) {
        return Optional.ofNullable(this.value(detectedOptions));
    }

    public List<String> options();

    public boolean isForHelp();
}

