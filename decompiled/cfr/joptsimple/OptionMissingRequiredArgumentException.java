/*
 * Decompiled with CFR 0.152.
 */
package joptsimple;

import java.util.Collection;
import java.util.Collections;
import joptsimple.OptionException;
import joptsimple.OptionSpec;

class OptionMissingRequiredArgumentException
extends OptionException {
    private static final long serialVersionUID = -1L;
    private static transient /* synthetic */ String gXRqXrRIPE = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    OptionMissingRequiredArgumentException(OptionSpec<?> option) {
        super((Collection<? extends OptionSpec<?>>)Collections.singletonList(option));
    }

    @Override
    Object[] messageArguments() {
        return new Object[]{this.singleOptionString()};
    }
}

