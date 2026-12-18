// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.craftbukkit.inventory.components;

import java.util.Collection;
import java.util.Collections;
import java.util.List;
import java.util.LinkedHashMap;
import java.util.function.Function;
import org.bukkit.Color;
import org.bukkit.craftbukkit.inventory.SerializableMeta;
import java.util.Map;
import net.minecraft.world.item.component.CustomModelData;
import org.bukkit.configuration.serialization.SerializableAs;
import org.bukkit.inventory.meta.components.CustomModelDataComponent;

@SerializableAs("CustomModelData")
public final class CraftCustomModelDataComponent implements CustomModelDataComponent
{
    private CustomModelData handle;
    
    public CraftCustomModelDataComponent(final CustomModelData handle) {
        this.handle = handle;
    }
    
    public CraftCustomModelDataComponent(final CraftCustomModelDataComponent craft) {
        this.handle = craft.handle;
    }
    
    public CraftCustomModelDataComponent(final Map<String, Object> map) {
        this.handle = new CustomModelData(SerializableMeta.getList(Float.class, map, "floats"), SerializableMeta.getList(Boolean.class, map, "flags"), SerializableMeta.getList(String.class, map, "strings"), SerializableMeta.getList(Color.class, map, "colors").stream().map((Function<? super Object, ? extends Integer>)Color::asRGB).toList());
    }
    
    @Override
    public Map<String, Object> serialize() {
        final Map<String, Object> result = new LinkedHashMap<String, Object>();
        result.put("floats", this.getFloats());
        result.put("flags", this.getFlags());
        result.put("strings", this.getStrings());
        result.put("colors", this.getColors());
        return result;
    }
    
    public CustomModelData getHandle() {
        return this.handle;
    }
    
    @Override
    public List<Float> getFloats() {
        return Collections.unmodifiableList((List<? extends Float>)this.handle.floats());
    }
    
    @Override
    public void setFloats(final List<Float> floats) {
        this.handle = new CustomModelData(List.copyOf((Collection<? extends Float>)floats), this.handle.flags(), this.handle.strings(), this.handle.colors());
    }
    
    @Override
    public List<Boolean> getFlags() {
        return Collections.unmodifiableList((List<? extends Boolean>)this.handle.flags());
    }
    
    @Override
    public void setFlags(final List<Boolean> flags) {
        this.handle = new CustomModelData(this.handle.floats(), List.copyOf((Collection<? extends Boolean>)flags), this.handle.strings(), this.handle.colors());
    }
    
    @Override
    public List<String> getStrings() {
        return Collections.unmodifiableList((List<? extends String>)this.handle.strings());
    }
    
    @Override
    public void setStrings(final List<String> strings) {
        this.handle = new CustomModelData(this.handle.floats(), this.handle.flags(), List.copyOf((Collection<? extends String>)strings), this.handle.colors());
    }
    
    @Override
    public List<Color> getColors() {
        return this.getHandle().colors().stream().map(color -> Color.fromRGB(color & 0xFFFFFF)).toList();
    }
    
    @Override
    public void setColors(final List<Color> colors) {
        this.handle = new CustomModelData(this.handle.floats(), this.handle.flags(), this.handle.strings(), colors.stream().map((Function<? super Object, ? extends Integer>)Color::asRGB).toList());
    }
    
    @Override
    public int hashCode() {
        int hash = 7;
        hash = 19 * hash + this.handle.hashCode();
        return hash;
    }
    
    @Override
    public boolean equals(final Object obj) {
        if (this == obj) {
            return true;
        }
        if (obj == null || this.getClass() != obj.getClass()) {
            return false;
        }
        final CraftCustomModelDataComponent other = (CraftCustomModelDataComponent)obj;
        return this.handle.equals(other.handle);
    }
    
    @Override
    public String toString() {
        return "CraftCustomModelDataComponent{component=" + String.valueOf(this.handle);
    }
}
