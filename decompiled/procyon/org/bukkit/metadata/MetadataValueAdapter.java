// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.metadata;

import org.bukkit.util.NumberConversions;
import org.jetbrains.annotations.Nullable;
import com.google.common.base.Preconditions;
import org.jetbrains.annotations.NotNull;
import org.bukkit.plugin.Plugin;
import java.lang.ref.WeakReference;

@Deprecated
public abstract class MetadataValueAdapter implements MetadataValue
{
    protected final WeakReference<Plugin> owningPlugin;
    
    protected MetadataValueAdapter(@NotNull final Plugin owningPlugin) {
        Preconditions.checkArgument(owningPlugin != null, (Object)"owningPlugin cannot be null");
        this.owningPlugin = new WeakReference<Plugin>(owningPlugin);
    }
    
    @Nullable
    @Override
    public Plugin getOwningPlugin() {
        return this.owningPlugin.get();
    }
    
    @Override
    public int asInt() {
        return NumberConversions.toInt(this.value());
    }
    
    @Override
    public float asFloat() {
        return NumberConversions.toFloat(this.value());
    }
    
    @Override
    public double asDouble() {
        return NumberConversions.toDouble(this.value());
    }
    
    @Override
    public long asLong() {
        return NumberConversions.toLong(this.value());
    }
    
    @Override
    public short asShort() {
        return NumberConversions.toShort(this.value());
    }
    
    @Override
    public byte asByte() {
        return NumberConversions.toByte(this.value());
    }
    
    @Override
    public boolean asBoolean() {
        final Object value = this.value();
        if (value instanceof Boolean) {
            return (boolean)value;
        }
        if (value instanceof final Number n) {
            return n.intValue() != 0;
        }
        if (value instanceof final String s) {
            return Boolean.parseBoolean(s);
        }
        return value != null;
    }
    
    @NotNull
    @Override
    public String asString() {
        final Object value = this.value();
        if (value == null) {
            return "";
        }
        return value.toString();
    }
}
