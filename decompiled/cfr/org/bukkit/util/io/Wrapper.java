/*
 * Decompiled with CFR 0.152.
 */
package org.bukkit.util.io;

import com.google.common.collect.ImmutableMap;
import java.io.Serializable;
import java.util.Map;
import org.bukkit.configuration.serialization.ConfigurationSerializable;
import org.bukkit.configuration.serialization.ConfigurationSerialization;
import org.jetbrains.annotations.NotNull;

final class Wrapper<T extends Map<String, ?> & Serializable>
implements Serializable {
    private static final long serialVersionUID = -986209235411767547L;
    final T map;
    private static transient /* synthetic */ String hzUiOvpgcD = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    static Wrapper<ImmutableMap<String, ?>> newWrapper(@NotNull ConfigurationSerializable obj) {
        return new Wrapper(ImmutableMap.builder().put("==", ConfigurationSerialization.getAlias(obj.getClass())).putAll(obj.serialize()).build());
    }

    private Wrapper(@NotNull T map) {
        this.map = map;
    }
}

