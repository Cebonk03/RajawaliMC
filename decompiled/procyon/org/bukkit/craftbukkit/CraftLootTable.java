// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.craftbukkit;

import org.bukkit.entity.HumanEntity;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.entity.player.Player;
import net.minecraft.server.level.ServerLevel;
import org.bukkit.Location;
import net.minecraft.util.context.ContextKey;
import net.minecraft.util.context.ContextKeySet;
import net.minecraft.world.entity.Entity;
import org.bukkit.craftbukkit.entity.CraftHumanEntity;
import org.bukkit.craftbukkit.entity.CraftEntity;
import org.bukkit.craftbukkit.util.CraftLocation;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.Container;
import org.bukkit.craftbukkit.inventory.CraftInventory;
import org.bukkit.inventory.Inventory;
import java.util.Iterator;
import java.util.List;
import net.minecraft.world.level.storage.loot.LootParams;
import org.bukkit.craftbukkit.inventory.CraftItemStack;
import java.util.ArrayList;
import net.minecraft.util.RandomSource;
import org.bukkit.craftbukkit.util.RandomSourceWrapper;
import com.google.common.base.Preconditions;
import org.bukkit.inventory.ItemStack;
import java.util.Collection;
import org.bukkit.loot.LootContext;
import java.util.Random;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import org.bukkit.Bukkit;
import org.bukkit.craftbukkit.util.CraftNamespacedKey;
import net.minecraft.resources.Identifier;
import org.bukkit.NamespacedKey;
import org.bukkit.loot.LootTable;

public class CraftLootTable implements LootTable
{
    private final net.minecraft.world.level.storage.loot.LootTable handle;
    private final NamespacedKey key;
    
    public static LootTable minecraftToBukkit(final Identifier minecraft) {
        return (minecraft == null) ? null : Bukkit.getLootTable(CraftNamespacedKey.fromMinecraft(minecraft));
    }
    
    public static LootTable minecraftToBukkit(final ResourceKey<net.minecraft.world.level.storage.loot.LootTable> minecraft) {
        return (minecraft == null) ? null : Bukkit.getLootTable(minecraftToBukkitKey(minecraft));
    }
    
    public static NamespacedKey minecraftToBukkitKey(final ResourceKey<net.minecraft.world.level.storage.loot.LootTable> minecraft) {
        return (minecraft == null) ? null : CraftNamespacedKey.fromMinecraft(minecraft.identifier());
    }
    
    public static ResourceKey<net.minecraft.world.level.storage.loot.LootTable> bukkitToMinecraft(final LootTable table) {
        return (table == null) ? null : bukkitKeyToMinecraft(table.getKey());
    }
    
    public static ResourceKey<net.minecraft.world.level.storage.loot.LootTable> bukkitKeyToMinecraft(final NamespacedKey key) {
        return (key == null) ? null : ResourceKey.create((ResourceKey<? extends Registry<net.minecraft.world.level.storage.loot.LootTable>>)Registries.LOOT_TABLE, CraftNamespacedKey.toMinecraft(key));
    }
    
    public CraftLootTable(final NamespacedKey key, final net.minecraft.world.level.storage.loot.LootTable handle) {
        this.handle = handle;
        this.key = key;
    }
    
    public net.minecraft.world.level.storage.loot.LootTable getHandle() {
        return this.handle;
    }
    
    @Override
    public Collection<ItemStack> populateLoot(final Random random, final LootContext context) {
        Preconditions.checkArgument(context != null, (Object)"LootContext cannot be null");
        final LootParams nmsContext = this.convertContext(context);
        final List<net.minecraft.world.item.ItemStack> nmsItems = this.handle.getRandomItems(nmsContext, (random == null) ? null : new RandomSourceWrapper(random));
        final Collection<ItemStack> bukkit = new ArrayList<ItemStack>(nmsItems.size());
        for (final net.minecraft.world.item.ItemStack item : nmsItems) {
            if (item.isEmpty()) {
                continue;
            }
            bukkit.add(CraftItemStack.asBukkitCopy(item));
        }
        return bukkit;
    }
    
    @Override
    public void fillInventory(final Inventory inventory, final Random random, final LootContext context) {
        Preconditions.checkArgument(inventory != null, (Object)"Inventory cannot be null");
        Preconditions.checkArgument(context != null, (Object)"LootContext cannot be null");
        final LootParams nmsContext = this.convertContext(context);
        final CraftInventory craftInventory = (CraftInventory)inventory;
        final Container handle = craftInventory.getInventory();
        this.getHandle().fill(handle, nmsContext, (random == null) ? null : new RandomSourceWrapper(random), true);
    }
    
    @Override
    public NamespacedKey getKey() {
        return this.key;
    }
    
    private LootParams convertContext(final LootContext context) {
        Preconditions.checkArgument(context != null, (Object)"LootContext cannot be null");
        final Location loc = context.getLocation();
        Preconditions.checkArgument(loc.getWorld() != null, (Object)"LootContext.getLocation#getWorld cannot be null");
        final ServerLevel handle = ((CraftWorld)loc.getWorld()).getHandle();
        final LootParams.Builder builder = new LootParams.Builder(handle);
        this.setMaybe(builder, LootContextParams.ORIGIN, CraftLocation.toVec3(loc));
        if (this.getHandle() != net.minecraft.world.level.storage.loot.LootTable.EMPTY) {
            builder.withLuck(context.getLuck());
            if (context.getLootedEntity() != null) {
                final Entity nmsLootedEntity = ((CraftEntity)context.getLootedEntity()).getHandle();
                this.setMaybe(builder, LootContextParams.THIS_ENTITY, nmsLootedEntity);
                this.setMaybe(builder, LootContextParams.DAMAGE_SOURCE, handle.damageSources().generic());
                this.setMaybe(builder, LootContextParams.ORIGIN, nmsLootedEntity.position());
            }
            if (context.getKiller() != null) {
                final Player nmsKiller = ((CraftHumanEntity)context.getKiller()).getHandle();
                this.setMaybe(builder, LootContextParams.ATTACKING_ENTITY, nmsKiller);
                this.setMaybe(builder, LootContextParams.DAMAGE_SOURCE, handle.damageSources().playerAttack(nmsKiller));
                this.setMaybe(builder, LootContextParams.LAST_DAMAGE_PLAYER, nmsKiller);
                this.setMaybe(builder, LootContextParams.TOOL, nmsKiller.getUseItem());
            }
        }
        final ContextKeySet.Builder nmsBuilder = new ContextKeySet.Builder();
        for (final ContextKey<?> param : this.getHandle().getParamSet().required()) {
            nmsBuilder.required(param);
        }
        for (final ContextKey<?> param : this.getHandle().getParamSet().allowed()) {
            if (!this.getHandle().getParamSet().required().contains(param)) {
                nmsBuilder.optional(param);
            }
        }
        return builder.create(this.getHandle().getParamSet());
    }
    
    private <T> void setMaybe(final LootParams.Builder builder, final ContextKey<T> param, final T value) {
        if (this.getHandle().getParamSet().required().contains(param) || this.getHandle().getParamSet().allowed().contains(param)) {
            builder.withParameter(param, value);
        }
    }
    
    public static LootContext convertContext(final net.minecraft.world.level.storage.loot.LootContext info) {
        Vec3 position = info.getOptionalParameter(LootContextParams.ORIGIN);
        if (position == null) {
            position = info.getOptionalParameter(LootContextParams.THIS_ENTITY).position();
        }
        final Location location = CraftLocation.toBukkit(position, info.getLevel());
        final LootContext.Builder contextBuilder = new LootContext.Builder(location);
        if (info.hasParameter(LootContextParams.ATTACKING_ENTITY)) {
            final CraftEntity killer = info.getOptionalParameter(LootContextParams.ATTACKING_ENTITY).getBukkitEntity();
            if (killer instanceof CraftHumanEntity) {
                contextBuilder.killer((HumanEntity)killer);
            }
        }
        if (info.hasParameter(LootContextParams.THIS_ENTITY)) {
            contextBuilder.lootedEntity(info.getOptionalParameter(LootContextParams.THIS_ENTITY).getBukkitEntity());
        }
        contextBuilder.luck(info.getLuck());
        return contextBuilder.build();
    }
    
    @Override
    public String toString() {
        return this.key.toString();
    }
    
    @Override
    public boolean equals(final Object obj) {
        if (!(obj instanceof LootTable)) {
            return false;
        }
        final LootTable table = (LootTable)obj;
        return table.getKey().equals(this.key);
    }
    
    @Override
    public int hashCode() {
        return this.key.hashCode();
    }
}
