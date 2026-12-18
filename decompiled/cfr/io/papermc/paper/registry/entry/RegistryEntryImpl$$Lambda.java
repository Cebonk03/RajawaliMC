/*
 * Decompiled with CFR 0.152.
 */
package io.papermc.paper.registry.entry;

import io.papermc.paper.registry.entry.RegistryEntryImpl;
import java.util.function.Supplier;
import net.minecraft.core.Registry;

final class RegistryEntryImpl$$Lambda
implements Supplier {
    private final RegistryEntryImpl arg$1;
    private final Registry arg$2;
    private static transient /* synthetic */ String rIdcnqtgPO = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private RegistryEntryImpl$$Lambda(RegistryEntryImpl registryEntryImpl, Registry registry) {
        this.arg$1 = registryEntryImpl;
        this.arg$2 = registry;
    }

    public Object get() {
        return this.arg$1.lambda$createRegistryHolder$0(this.arg$2);
    }
}

