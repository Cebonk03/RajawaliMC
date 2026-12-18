// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.event.entity;

import net.kyori.adventure.text.serializer.ComponentSerializer;
import org.bukkit.entity.Entity;
import net.kyori.adventure.text.serializer.legacy.LegacyComponentSerializer;
import java.util.ArrayList;
import org.bukkit.entity.LivingEntity;
import org.jetbrains.annotations.ApiStatus;
import org.jetbrains.annotations.Nullable;
import org.bukkit.damage.DamageSource;
import org.jetbrains.annotations.NotNull;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import java.util.List;
import net.kyori.adventure.text.Component;

public class PlayerDeathEvent extends EntityDeathEvent
{
    private int newExp;
    private int newLevel;
    private int newTotalExp;
    private boolean showDeathMessages;
    private Component deathMessage;
    private Component deathScreenMessageOverride;
    private boolean doExpDrop;
    private boolean keepLevel;
    private boolean keepInventory;
    @Deprecated
    private final List<ItemStack> itemsToKeep;
    
    @ApiStatus.Internal
    public PlayerDeathEvent(@NotNull final Player player, @NotNull final DamageSource damageSource, @NotNull final List<ItemStack> drops, final int droppedExp, @Nullable final Component deathMessage, final boolean showDeathMessages) {
        this(player, damageSource, drops, droppedExp, 0, deathMessage, showDeathMessages);
    }
    
    @ApiStatus.Internal
    public PlayerDeathEvent(@NotNull final Player player, @NotNull final DamageSource damageSource, @NotNull final List<ItemStack> drops, final int droppedExp, final int newExp, @Nullable final Component deathMessage, final boolean showDeathMessages) {
        this(player, damageSource, drops, droppedExp, newExp, 0, 0, deathMessage, showDeathMessages);
    }
    
    @ApiStatus.Internal
    public PlayerDeathEvent(@NotNull final Player player, @NotNull final DamageSource damageSource, @NotNull final List<ItemStack> drops, final int droppedExp, final int newExp, final int newTotalExp, final int newLevel, @Nullable final Component deathMessage, final boolean showDeathMessages) {
        this(player, damageSource, drops, droppedExp, newExp, newTotalExp, newLevel, deathMessage, showDeathMessages, true);
    }
    
    @ApiStatus.Internal
    public PlayerDeathEvent(@NotNull final Player player, @NotNull final DamageSource damageSource, @NotNull final List<ItemStack> drops, final int droppedExp, final int newExp, final int newTotalExp, final int newLevel, @Nullable final Component deathMessage, final boolean showDeathMessages, final boolean doExpDrop) {
        super(player, damageSource, drops, droppedExp);
        this.newExp = 0;
        this.newLevel = 0;
        this.newTotalExp = 0;
        this.deathScreenMessageOverride = null;
        this.keepLevel = false;
        this.keepInventory = false;
        this.itemsToKeep = new ArrayList<ItemStack>();
        this.newExp = newExp;
        this.newTotalExp = newTotalExp;
        this.newLevel = newLevel;
        this.deathMessage = deathMessage;
        this.showDeathMessages = showDeathMessages;
        this.doExpDrop = doExpDrop;
    }
    
    @Deprecated(forRemoval = true)
    @ApiStatus.Internal
    public PlayerDeathEvent(@NotNull final Player player, @NotNull final DamageSource damageSource, @NotNull final List<ItemStack> drops, final int droppedExp, @Nullable final String deathMessage) {
        this(player, damageSource, drops, droppedExp, 0, deathMessage);
    }
    
    @Deprecated(forRemoval = true)
    @ApiStatus.Internal
    public PlayerDeathEvent(@NotNull final Player player, @NotNull final DamageSource damageSource, @NotNull final List<ItemStack> drops, final int droppedExp, final int newExp, @Nullable final String deathMessage) {
        this(player, damageSource, drops, droppedExp, newExp, 0, 0, deathMessage);
    }
    
    @Deprecated(forRemoval = true)
    @ApiStatus.Internal
    public PlayerDeathEvent(@NotNull final Player player, @NotNull final DamageSource damageSource, @NotNull final List<ItemStack> drops, final int droppedExp, final int newExp, final int newTotalExp, final int newLevel, @Nullable final String deathMessage) {
        this(player, damageSource, drops, droppedExp, newExp, newTotalExp, newLevel, deathMessage, true);
    }
    
    @Deprecated(forRemoval = true)
    @ApiStatus.Internal
    public PlayerDeathEvent(@NotNull final Player player, @NotNull final DamageSource damageSource, @NotNull final List<ItemStack> drops, final int droppedExp, final int newExp, final int newTotalExp, final int newLevel, @Nullable final String deathMessage, final boolean doExpDrop) {
        super(player, damageSource, drops, droppedExp);
        this.newExp = 0;
        this.newLevel = 0;
        this.newTotalExp = 0;
        this.deathScreenMessageOverride = null;
        this.keepLevel = false;
        this.keepInventory = false;
        this.itemsToKeep = new ArrayList<ItemStack>();
        this.newExp = newExp;
        this.newTotalExp = newTotalExp;
        this.newLevel = newLevel;
        this.showDeathMessages = true;
        this.deathMessage = ((ComponentSerializer<I, Component, String>)LegacyComponentSerializer.legacySection()).deserializeOrNull(deathMessage);
        this.doExpDrop = doExpDrop;
    }
    
    @NotNull
    @Override
    public Player getEntity() {
        return (Player)this.entity;
    }
    
    public boolean getShowDeathMessages() {
        return this.showDeathMessages;
    }
    
    public void setShowDeathMessages(final boolean displayDeathMessage) {
        this.showDeathMessages = displayDeathMessage;
    }
    
    @NotNull
    public Player getPlayer() {
        return this.getEntity();
    }
    
    public int getNewExp() {
        return this.newExp;
    }
    
    public void setNewExp(final int exp) {
        this.newExp = exp;
    }
    
    public int getNewLevel() {
        return this.newLevel;
    }
    
    public void setNewLevel(final int level) {
        this.newLevel = level;
    }
    
    public int getNewTotalExp() {
        return this.newTotalExp;
    }
    
    public void setNewTotalExp(final int totalExp) {
        this.newTotalExp = totalExp;
    }
    
    public void deathMessage(@Nullable final Component deathMessage) {
        this.deathMessage = deathMessage;
    }
    
    @Nullable
    public Component deathMessage() {
        return this.deathMessage;
    }
    
    @Deprecated
    public void setDeathMessage(@Nullable final String deathMessage) {
        this.deathMessage = ((ComponentSerializer<I, Component, String>)LegacyComponentSerializer.legacySection()).deserializeOrNull(deathMessage);
    }
    
    @Deprecated
    @Nullable
    public String getDeathMessage() {
        return ((ComponentSerializer<Component, O, String>)LegacyComponentSerializer.legacySection()).serializeOrNull(this.deathMessage);
    }
    
    public void deathScreenMessageOverride(@Nullable final Component deathScreenMessageOverride) {
        this.deathScreenMessageOverride = deathScreenMessageOverride;
    }
    
    @Nullable
    public Component deathScreenMessageOverride() {
        return this.deathScreenMessageOverride;
    }
    
    public boolean shouldDropExperience() {
        return this.doExpDrop;
    }
    
    public void setShouldDropExperience(final boolean doExpDrop) {
        this.doExpDrop = doExpDrop;
    }
    
    public boolean getKeepLevel() {
        return this.keepLevel;
    }
    
    public void setKeepLevel(final boolean keepLevel) {
        this.keepLevel = keepLevel;
    }
    
    public void setKeepInventory(final boolean keepInventory) {
        this.keepInventory = keepInventory;
    }
    
    public boolean getKeepInventory() {
        return this.keepInventory;
    }
    
    @NotNull
    public List<ItemStack> getItemsToKeep() {
        return this.itemsToKeep;
    }
}
