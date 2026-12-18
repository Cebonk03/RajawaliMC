/*
 * Decompiled with CFR 0.152.
 */
package joptsimple;

import java.util.Collections;
import joptsimple.OptionException;
import joptsimple.OptionSpec;

class MultipleArgumentsForOptionException
extends OptionException {
    private static final long serialVersionUID = -1L;
    private static transient /* synthetic */ String RaWyOudUUS = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    MultipleArgumentsForOptionException(OptionSpec<?> options) {
        super(Collections.singleton(options));
    }

    @Override
    Object[] messageArguments() {
        return new Object[]{this.singleOptionString()};
    }
}

