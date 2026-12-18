/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.world.item;

import com.google.common.collect.Maps;
import java.util.Iterator;
import java.util.Map;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.UseCooldown;

public class ItemCooldowns {
    public final Map<Identifier, CooldownInstance> cooldowns = Maps.newHashMap();
    public int tickCount;
    private static transient /* synthetic */ String OktHqyizra = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    public boolean isOnCooldown(ItemStack stack) {
        return this.getCooldownPercent(stack, 0.0f) > 0.0f;
    }

    public float getCooldownPercent(ItemStack stack, float partialTick) {
        Identifier cooldownGroup = this.getCooldownGroup(stack);
        CooldownInstance cooldownInstance = this.cooldowns.get(cooldownGroup);
        if (cooldownInstance != null) {
            float f = cooldownInstance.endTime - cooldownInstance.startTime;
            float f1 = (float)cooldownInstance.endTime - ((float)this.tickCount + partialTick);
            return Mth.clamp(f1 / f, 0.0f, 1.0f);
        }
        return 0.0f;
    }

    public void tick() {
        ++this.tickCount;
        if (!this.cooldowns.isEmpty()) {
            Iterator<Map.Entry<Identifier, CooldownInstance>> iterator = this.cooldowns.entrySet().iterator();
            while (iterator.hasNext()) {
                Map.Entry<Identifier, CooldownInstance> entry = iterator.next();
                if (entry.getValue().endTime > this.tickCount) continue;
                iterator.remove();
                this.onCooldownEnded(entry.getKey());
            }
        }
    }

    public Identifier getCooldownGroup(ItemStack stack) {
        UseCooldown useCooldown = stack.get(DataComponents.USE_COOLDOWN);
        Identifier key = BuiltInRegistries.ITEM.getKey(stack.getItem());
        return useCooldown == null ? key : useCooldown.cooldownGroup().orElse(key);
    }

    public void addCooldown(ItemStack stack, int cooldown) {
        this.addCooldown(this.getCooldownGroup(stack), cooldown);
    }

    public void addCooldown(Identifier group, int cooldown) {
        this.addCooldown(group, cooldown, true);
    }

    public void addCooldown(Identifier group, int cooldown, boolean callEvent) {
        this.cooldowns.put(group, new CooldownInstance(this.tickCount, this.tickCount + cooldown));
        this.onCooldownStarted(group, cooldown);
    }

    public void removeCooldown(Identifier group) {
        this.cooldowns.remove(group);
        this.onCooldownEnded(group);
    }

    protected void onCooldownStarted(Identifier group, int cooldown) {
    }

    protected void onCooldownEnded(Identifier group) {
    }

    public record CooldownInstance(int startTime, int endTime) {
        private static transient /* synthetic */ String INtsTupzXz = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";
    }
}

