// 
// Decompiled by Procyon v0.6.0
// 

package io.papermc.paper.plugin.provider.configuration.serializer;

import java.util.Iterator;
import java.util.Collection;
import java.util.List;
import org.spongepowered.configurate.serialize.SerializationException;
import org.bukkit.permissions.Permission;
import java.util.ArrayList;
import org.bukkit.permissions.PermissionDefault;
import java.util.Map;
import org.spongepowered.configurate.ConfigurationNode;
import java.lang.reflect.Type;
import io.papermc.paper.plugin.provider.configuration.type.PermissionConfiguration;
import org.spongepowered.configurate.serialize.TypeSerializer;

public class PermissionConfigurationSerializer
{
    public static final Serializer SERIALIZER;
    
    static {
        SERIALIZER = new Serializer();
    }
    
    private static final class Serializer implements TypeSerializer<PermissionConfiguration>
    {
        public PermissionConfiguration deserialize(final Type type, final ConfigurationNode node) throws SerializationException {
            final Map<?, ?> map = (Map<?, ?>)node.node(new Object[] { "permissions" }).raw();
            final ConfigurationNode permNode = node.node(new Object[] { "defaultPerm" });
            PermissionDefault permissionDefault;
            if (permNode.virtual()) {
                permissionDefault = PermissionDefault.OP;
            }
            else {
                permissionDefault = PermissionDefault.getByName(permNode.getString());
            }
            final List<Permission> result = new ArrayList<Permission>();
            if (map != null) {
                for (final Map.Entry<?, ?> entry : map.entrySet()) {
                    try {
                        result.add(Permission.loadPermission(entry.getKey().toString(), (Map<?, ?>)entry.getValue(), permissionDefault, result));
                    }
                    catch (final Throwable ex) {
                        throw new SerializationException((Type)null, "Error loading permission %s".formatted(entry.getKey()), ex);
                    }
                }
            }
            return new PermissionConfiguration(permissionDefault, List.copyOf((Collection<? extends Permission>)result));
        }
        
        public void serialize(final Type type, final PermissionConfiguration obj, final ConfigurationNode node) throws SerializationException {
        }
    }
}
