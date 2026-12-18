/*
 * Decompiled with CFR 0.152.
 */
package joptsimple;

import java.util.Collections;
import java.util.List;
import joptsimple.OptionException;

class UnconfiguredOptionException
extends OptionException {
    private static final long serialVersionUID = -1L;
    private static transient /* synthetic */ String GMPASdBMnG = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    UnconfiguredOptionException(String option) {
        this(Collections.singletonList(option));
    }

    UnconfiguredOptionException(List<String> options) {
        super(options);
    }

    @Override
    Object[] messageArguments() {
        return new Object[]{this.multipleOptionString()};
    }
}

