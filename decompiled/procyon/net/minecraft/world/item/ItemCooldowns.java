// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.item;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.item.component.UseCooldown;
import java.util.Iterator;
import net.minecraft.util.Mth;
import com.google.common.collect.Maps;
import net.minecraft.resources.Identifier;
import java.util.Map;

public class ItemCooldowns
{
    public final Map<Identifier, CooldownInstance> cooldowns;
    public int tickCount;
    
    public ItemCooldowns() {
        this.cooldowns = (Map<Identifier, CooldownInstance>)Maps.newHashMap();
    }
    
    public boolean isOnCooldown(final ItemStack stack) {
        return this.getCooldownPercent(stack, 0.0f) > 0.0f;
    }
    
    public float getCooldownPercent(final ItemStack stack, final float partialTick) {
        final Identifier cooldownGroup = this.getCooldownGroup(stack);
        final CooldownInstance cooldownInstance = this.cooldowns.get(cooldownGroup);
        if (cooldownInstance != null) {
            final float f = (float)(cooldownInstance.endTime - cooldownInstance.startTime);
            final float f2 = cooldownInstance.endTime - (this.tickCount + partialTick);
            return Mth.clamp(f2 / f, 0.0f, 1.0f);
        }
        return 0.0f;
    }
    
    public void tick() {
        ++this.tickCount;
        if (!this.cooldowns.isEmpty()) {
            final Iterator<Map.Entry<Identifier, CooldownInstance>> iterator = this.cooldowns.entrySet().iterator();
            while (iterator.hasNext()) {
                final Map.Entry<Identifier, CooldownInstance> entry = iterator.next();
                if (entry.getValue().endTime <= this.tickCount) {
                    iterator.remove();
                    this.onCooldownEnded(entry.getKey());
                }
            }
        }
    }
    
    public Identifier getCooldownGroup(final ItemStack stack) {
        final UseCooldown useCooldown = stack.get((DataComponentType<? extends UseCooldown>)DataComponents.USE_COOLDOWN);
        final Identifier key = BuiltInRegistries.ITEM.getKey(stack.getItem());
        return (useCooldown == null) ? key : useCooldown.cooldownGroup().orElse(key);
    }
    
    public void addCooldown(final ItemStack stack, final int cooldown) {
        this.addCooldown(this.getCooldownGroup(stack), cooldown);
    }
    
    public void addCooldown(final Identifier group, final int cooldown) {
        this.addCooldown(group, cooldown, true);
    }
    
    public void addCooldown(final Identifier group, final int cooldown, final boolean callEvent) {
        this.cooldowns.put(group, new CooldownInstance(this.tickCount, this.tickCount + cooldown));
        this.onCooldownStarted(group, cooldown);
    }
    
    public void removeCooldown(final Identifier group) {
        this.cooldowns.remove(group);
        this.onCooldownEnded(group);
    }
    
    protected void onCooldownStarted(final Identifier group, final int cooldown) {
    }
    
    protected void onCooldownEnded(final Identifier group) {
    }
    
    record CooldownInstance(int startTime, int endTime) {}
}
