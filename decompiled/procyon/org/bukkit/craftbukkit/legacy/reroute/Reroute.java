// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.craftbukkit.legacy.reroute;

import java.util.HashMap;
import org.bukkit.craftbukkit.util.ClassTraverser;
import org.objectweb.asm.Type;
import java.util.function.Consumer;
import org.bukkit.craftbukkit.util.ApiVersion;
import org.jetbrains.annotations.VisibleForTesting;
import java.util.Map;

public class Reroute
{
    @VisibleForTesting
    final Map<String, RerouteDataHolder> rerouteDataMap;
    
    Reroute(final Map<String, RerouteDataHolder> rerouteDataMap) {
        this.rerouteDataMap = rerouteDataMap;
    }
    
    public boolean apply(final ApiVersion pluginVersion, final String owner, final String name, final String desc, final boolean staticCall, final Consumer<RerouteMethodData> consumer) {
        final RerouteDataHolder rerouteData = this.rerouteDataMap.get(desc + name);
        if (rerouteData == null) {
            return false;
        }
        final Type ownerType = Type.getObjectType(owner);
        RerouteMethodData data = rerouteData.get(ownerType);
        if (staticCall && data == null) {
            return false;
        }
        if (data == null) {
            Class<?> ownerClass;
            try {
                ownerClass = Class.forName(ownerType.getClassName(), false, Reroute.class.getClassLoader());
            }
            catch (final ClassNotFoundException e) {
                return false;
            }
            final ClassTraverser it = new ClassTraverser(ownerClass);
            while (it.hasNext()) {
                final Class<?> clazz = it.next();
                data = rerouteData.get(Type.getType(clazz));
                if (data == null) {
                    continue;
                }
                if (data.requiredPluginVersion() != null && !data.requiredPluginVersion().test(pluginVersion)) {
                    return false;
                }
                consumer.accept(data);
                return true;
            }
            return false;
        }
        if (data.requiredPluginVersion() != null && !data.requiredPluginVersion().test(pluginVersion)) {
            return false;
        }
        consumer.accept(data);
        return true;
    }
    
    static class RerouteDataHolder
    {
        @VisibleForTesting
        final Map<String, RerouteMethodData> rerouteMethodDataMap;
        
        RerouteDataHolder() {
            this.rerouteMethodDataMap = new HashMap<String, RerouteMethodData>();
        }
        
        public RerouteMethodData get(final Class<?> clazz) {
            return this.rerouteMethodDataMap.get(Type.getInternalName(clazz));
        }
        
        private RerouteMethodData get(final Type owner) {
            return this.rerouteMethodDataMap.get(owner.getInternalName());
        }
        
        void add(final RerouteMethodData value) {
            final RerouteMethodData rerouteMethodData = this.get(value.sourceOwner());
            if (rerouteMethodData != null) {
                throw new IllegalStateException("Reroute method data already exists: " + String.valueOf(rerouteMethodData));
            }
            this.rerouteMethodDataMap.put(value.sourceOwner().getInternalName(), value);
        }
    }
}
