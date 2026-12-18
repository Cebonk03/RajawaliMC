// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.item.enchantment.effects;

import java.util.function.Function;
import com.mojang.datafixers.kinds.Applicative;
import com.mojang.datafixers.kinds.App;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import org.bukkit.event.Event;
import org.bukkit.Bukkit;
import org.bukkit.event.entity.EntityCombustEvent;
import org.bukkit.event.entity.EntityCombustByEntityEvent;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.enchantment.EnchantedItemInUse;
import net.minecraft.server.level.ServerLevel;
import com.mojang.serialization.MapCodec;
import net.minecraft.world.item.enchantment.LevelBasedValue;

record Ignite(LevelBasedValue duration) implements EnchantmentEntityEffect {
    public static final MapCodec<Ignite> CODEC;
    
    @Override
    public void apply(final ServerLevel level, final int enchantmentLevel, final EnchantedItemInUse item, final Entity entity, final Vec3 origin) {
        EntityCombustEvent entityCombustEvent;
        if (item.owner() != null) {
            entityCombustEvent = new EntityCombustByEntityEvent(item.owner().getBukkitEntity(), entity.getBukkitEntity(), this.duration.calculate(enchantmentLevel));
        }
        else {
            entityCombustEvent = new EntityCombustEvent(entity.getBukkitEntity(), this.duration.calculate(enchantmentLevel));
        }
        Bukkit.getPluginManager().callEvent(entityCombustEvent);
        if (entityCombustEvent.isCancelled()) {
            return;
        }
        entity.igniteForSeconds(entityCombustEvent.getDuration(), false);
    }
    
    @Override
    public MapCodec<Ignite> codec() {
        return Ignite.CODEC;
    }
    
    static {
        CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(LevelBasedValue.CODEC.fieldOf("duration").forGetter(ignite -> ignite.duration)).apply(instance, Ignite::new));
    }
}
