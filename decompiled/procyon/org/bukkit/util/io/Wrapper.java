// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.util.io;

import org.bukkit.configuration.serialization.ConfigurationSerialization;
import com.google.common.collect.ImmutableMap;
import org.jetbrains.annotations.NotNull;
import org.bukkit.configuration.serialization.ConfigurationSerializable;
import java.io.Serializable;
import java.util.Map;

final class Wrapper<T extends Map<String, ?> & Serializable> implements Serializable
{
    private static final long serialVersionUID = -986209235411767547L;
    final T map;
    
    static Wrapper<ImmutableMap<String, ?>> newWrapper(@NotNull final ConfigurationSerializable obj) {
        return new Wrapper<ImmutableMap<String, ?>>(ImmutableMap.builder().put("==", ConfigurationSerialization.getAlias(obj.getClass())).putAll((Map<? extends String, ? extends String>)obj.serialize()).build());
    }
    
    private Wrapper(@NotNull final T map) {
        this.map = map;
    }
}
