// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.craftbukkit.inventory.components;

import org.bukkit.craftbukkit.util.CraftNamespacedKey;
import org.bukkit.NamespacedKey;
import com.google.common.base.Preconditions;
import java.util.LinkedHashMap;
import java.util.function.Function;
import net.minecraft.resources.Identifier;
import java.util.Optional;
import org.bukkit.craftbukkit.inventory.SerializableMeta;
import java.util.Map;
import net.minecraft.world.item.component.UseCooldown;
import org.bukkit.configuration.serialization.SerializableAs;
import org.bukkit.inventory.meta.components.UseCooldownComponent;

@SerializableAs("UseCooldown")
public final class CraftUseCooldownComponent implements UseCooldownComponent
{
    private UseCooldown handle;
    
    public CraftUseCooldownComponent(final UseCooldown cooldown) {
        this.handle = cooldown;
    }
    
    public CraftUseCooldownComponent(final CraftUseCooldownComponent food) {
        this.handle = food.handle;
    }
    
    public CraftUseCooldownComponent(final Map<String, Object> map) {
        final Float seconds = SerializableMeta.getObject(Float.class, map, "seconds", false);
        final String cooldownGroup = SerializableMeta.getString(map, "cooldown-group", true);
        this.handle = new UseCooldown(seconds, Optional.ofNullable(cooldownGroup).map((Function<? super String, ? extends Identifier>)Identifier::parse));
    }
    
    @Override
    public Map<String, Object> serialize() {
        final Map<String, Object> result = new LinkedHashMap<String, Object>();
        result.put("seconds", this.getCooldownSeconds());
        if (this.getCooldownGroup() != null) {
            result.put("cooldown-group", this.getCooldownGroup().toString());
        }
        return result;
    }
    
    public UseCooldown getHandle() {
        return this.handle;
    }
    
    @Override
    public float getCooldownSeconds() {
        return this.handle.seconds();
    }
    
    @Override
    public void setCooldownSeconds(final float cooldown) {
        Preconditions.checkArgument(cooldown > 0.0f, (Object)"cooldown must be greater than 0");
        this.handle = new UseCooldown(cooldown, this.handle.cooldownGroup());
    }
    
    @Override
    public NamespacedKey getCooldownGroup() {
        return this.handle.cooldownGroup().map((Function<? super Identifier, ? extends NamespacedKey>)CraftNamespacedKey::fromMinecraft).orElse(null);
    }
    
    @Override
    public void setCooldownGroup(final NamespacedKey song) {
        this.handle = new UseCooldown(this.handle.seconds(), Optional.ofNullable(song).map((Function<? super NamespacedKey, ? extends Identifier>)CraftNamespacedKey::toMinecraft));
    }
    
    @Override
    public int hashCode() {
        int hash = 7;
        hash = 73 * hash + this.handle.hashCode();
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
        final CraftUseCooldownComponent other = (CraftUseCooldownComponent)obj;
        return this.handle.equals(other.handle);
    }
    
    @Override
    public String toString() {
        return "CraftUseCooldownComponent{component=" + String.valueOf(this.handle);
    }
}
