/*
 * Decompiled with CFR 0.152.
 */
package joptsimple;

import java.util.Collection;
import java.util.List;
import joptsimple.OptionException;
import joptsimple.OptionSpec;

class UnavailableOptionException
extends OptionException {
    private static final long serialVersionUID = -1L;
    private static transient /* synthetic */ String fXXjGEamhF = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    UnavailableOptionException(List<? extends OptionSpec<?>> forbiddenOptions) {
        super((Collection<? extends OptionSpec<?>>)forbiddenOptions);
    }

    @Override
    Object[] messageArguments() {
        return new Object[]{this.multipleOptionString()};
    }
}

