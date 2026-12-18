/*
 * Decompiled with CFR 0.152.
 */
package joptsimple;

import java.util.List;
import java.util.Optional;
import joptsimple.ValueConverter;

public interface OptionDescriptor {
    public List<String> options();

    public String description();

    public List<?> defaultValues();

    public boolean isRequired();

    public boolean acceptsArguments();

    public boolean requiresArgument();

    public String argumentDescription();

    public String argumentTypeIndicator();

    public boolean representsNonOptions();

    public Optional<ValueConverter<?>> argumentConverter();
}

