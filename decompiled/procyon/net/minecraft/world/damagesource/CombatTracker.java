// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.damagesource;

import net.minecraft.network.chat.HoverEvent;
import net.minecraft.network.chat.ClickEvent;
import net.minecraft.util.CommonLinks;
import net.minecraft.network.chat.ComponentUtils;
import java.util.Objects;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.item.ItemStack;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.Entity;
import com.google.common.collect.Lists;
import io.papermc.paper.world.damagesource.PaperCombatTrackerWrapper;
import net.minecraft.world.entity.LivingEntity;
import java.util.List;
import net.minecraft.network.chat.Style;

public class CombatTracker
{
    public static final int RESET_DAMAGE_STATUS_TIME = 100;
    public static final int RESET_COMBAT_STATUS_TIME = 300;
    private static final Style INTENTIONAL_GAME_DESIGN_STYLE;
    public final List<CombatEntry> entries;
    public final LivingEntity mob;
    private int lastDamageTime;
    private int combatStartTime;
    private int combatEndTime;
    public boolean inCombat;
    public boolean takingDamage;
    public final PaperCombatTrackerWrapper paperCombatTracker;
    
    public CombatTracker(final LivingEntity mob) {
        this.entries = (List<CombatEntry>)Lists.newArrayList();
        this.mob = mob;
        this.paperCombatTracker = new PaperCombatTrackerWrapper(this);
    }
    
    public void recordDamage(final DamageSource source, final float damage) {
        this.recheckStatus();
        final FallLocation currentFallLocation = FallLocation.getCurrentFallLocation(this.mob);
        final CombatEntry combatEntry = new CombatEntry(source, damage, currentFallLocation, (float)this.mob.fallDistance);
        this.recordDamageAndCheckCombatState(combatEntry);
    }
    
    public void recordDamageAndCheckCombatState(final CombatEntry combatEntry) {
        final DamageSource source = combatEntry.source();
        this.entries.add(combatEntry);
        this.lastDamageTime = this.mob.tickCount;
        this.takingDamage = true;
        if (!this.inCombat && this.mob.isAlive() && shouldEnterCombat(source)) {
            this.inCombat = true;
            this.combatStartTime = this.mob.tickCount;
            this.combatEndTime = this.combatStartTime;
            this.mob.onEnterCombat();
        }
    }
    
    private static boolean shouldEnterCombat(final DamageSource source) {
        return source.getEntity() instanceof LivingEntity;
    }
    
    private Component getMessageForAssistedFall(final Entity entity, final Component entityDisplayName, final String hasWeaponTranslationKey, final String noWeaponTranslationKey) {
        ItemStack itemStack2;
        if (entity instanceof final LivingEntity livingEntity) {
            itemStack2 = livingEntity.getMainHandItem();
        }
        else {
            itemStack2 = ItemStack.EMPTY;
        }
        final ItemStack itemStack = itemStack2;
        return (!itemStack.isEmpty() && itemStack.has(DataComponents.CUSTOM_NAME)) ? Component.translatable(hasWeaponTranslationKey, this.mob.getDisplayName(), entityDisplayName, itemStack.getDisplayName()) : Component.translatable(noWeaponTranslationKey, this.mob.getDisplayName(), entityDisplayName);
    }
    
    private Component getFallMessage(final CombatEntry combatEntry, final Entity entity) {
        final DamageSource damageSource = combatEntry.source();
        if (damageSource.is(DamageTypeTags.IS_FALL) || damageSource.is(DamageTypeTags.ALWAYS_MOST_SIGNIFICANT_FALL)) {
            final FallLocation fallLocation = Objects.requireNonNullElse(combatEntry.fallLocation(), FallLocation.GENERIC);
            return Component.translatable(fallLocation.languageKey(), this.mob.getDisplayName());
        }
        final Component displayName = getDisplayName(entity);
        final Entity entity2 = damageSource.getEntity();
        final Component displayName2 = getDisplayName(entity2);
        if (displayName2 != null && !displayName2.equals(displayName)) {
            return this.getMessageForAssistedFall(entity2, displayName2, "death.fell.assist.item", "death.fell.assist");
        }
        return (displayName != null) ? this.getMessageForAssistedFall(entity, displayName, "death.fell.finish.item", "death.fell.finish") : Component.translatable("death.fell.killer", this.mob.getDisplayName());
    }
    
    private static Component getDisplayName(final Entity entity) {
        return (entity == null) ? null : entity.getDisplayName();
    }
    
    public Component getDeathMessage() {
        if (this.entries.isEmpty()) {
            return Component.translatable("death.attack.generic", this.mob.getDisplayName());
        }
        final CombatEntry combatEntry = this.entries.get(this.entries.size() - 1);
        final DamageSource damageSource = combatEntry.source();
        final CombatEntry mostSignificantFall = this.getMostSignificantFall();
        final DeathMessageType deathMessageType = damageSource.type().deathMessageType();
        if (deathMessageType == DeathMessageType.FALL_VARIANTS && mostSignificantFall != null) {
            return this.getFallMessage(mostSignificantFall, damageSource.getEntity());
        }
        if (deathMessageType == DeathMessageType.INTENTIONAL_GAME_DESIGN) {
            final String string = "death.attack." + damageSource.getMsgId();
            final Component component = ComponentUtils.wrapInSquareBrackets(Component.translatable(string + ".link")).withStyle(CombatTracker.INTENTIONAL_GAME_DESIGN_STYLE);
            return Component.translatable(string + ".message", this.mob.getDisplayName(), component);
        }
        return damageSource.getLocalizedDeathMessage(this.mob);
    }
    
    public CombatEntry getMostSignificantFall() {
        CombatEntry combatEntry = null;
        CombatEntry combatEntry2 = null;
        float f = 0.0f;
        float f2 = 0.0f;
        for (int i = 0; i < this.entries.size(); ++i) {
            final CombatEntry combatEntry3 = this.entries.get(i);
            final CombatEntry combatEntry4 = (i > 0) ? this.entries.get(i - 1) : null;
            final DamageSource damageSource = combatEntry3.source();
            final boolean isAlwaysMostSignificantFall = damageSource.is(DamageTypeTags.ALWAYS_MOST_SIGNIFICANT_FALL);
            final float f3 = isAlwaysMostSignificantFall ? Float.MAX_VALUE : combatEntry3.fallDistance();
            if ((damageSource.is(DamageTypeTags.IS_FALL) || isAlwaysMostSignificantFall) && f3 > 0.0f && (combatEntry == null || f3 > f2)) {
                if (i > 0) {
                    combatEntry = combatEntry4;
                }
                else {
                    combatEntry = combatEntry3;
                }
                f2 = f3;
            }
            if (combatEntry3.fallLocation() != null && (combatEntry2 == null || combatEntry3.damage() > f)) {
                combatEntry2 = combatEntry3;
                f = combatEntry3.damage();
            }
        }
        if (f2 > 5.0f && combatEntry != null) {
            return combatEntry;
        }
        return (f > 5.0f && combatEntry2 != null) ? combatEntry2 : null;
    }
    
    public int getCombatDuration() {
        return this.inCombat ? (this.mob.tickCount - this.combatStartTime) : (this.combatEndTime - this.combatStartTime);
    }
    
    public void recheckStatus() {
        final int i = this.inCombat ? 300 : 100;
        if (this.takingDamage && (!this.mob.isAlive() || this.mob.tickCount - this.lastDamageTime > i)) {
            this.resetCombatState();
        }
    }
    
    public void resetCombatState() {
        final boolean flag = this.inCombat;
        this.takingDamage = false;
        this.inCombat = false;
        this.combatEndTime = this.mob.tickCount;
        if (flag) {
            this.mob.onLeaveCombat();
        }
        this.entries.clear();
    }
    
    static {
        INTENTIONAL_GAME_DESIGN_STYLE = Style.EMPTY.withClickEvent(new ClickEvent.OpenUrl(CommonLinks.INTENTIONAL_GAME_DESIGN_BUG)).withHoverEvent(new HoverEvent.ShowText(Component.literal("MCPE-28723")));
    }
}
