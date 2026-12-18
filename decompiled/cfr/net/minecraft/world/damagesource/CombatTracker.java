/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.world.damagesource;

import com.google.common.collect.Lists;
import io.papermc.paper.world.damagesource.PaperCombatTrackerWrapper;
import java.util.List;
import java.util.Objects;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.ClickEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.ComponentUtils;
import net.minecraft.network.chat.HoverEvent;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.chat.Style;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.util.CommonLinks;
import net.minecraft.world.damagesource.CombatEntry;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DeathMessageType;
import net.minecraft.world.damagesource.FallLocation;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import org.jspecify.annotations.Nullable;

public class CombatTracker {
    public static final int RESET_DAMAGE_STATUS_TIME = 100;
    public static final int RESET_COMBAT_STATUS_TIME = 300;
    private static final Style INTENTIONAL_GAME_DESIGN_STYLE = Style.EMPTY.withClickEvent(new ClickEvent.OpenUrl(CommonLinks.INTENTIONAL_GAME_DESIGN_BUG)).withHoverEvent(new HoverEvent.ShowText(Component.literal("MCPE-28723")));
    public final List<CombatEntry> entries = Lists.newArrayList();
    public final LivingEntity mob;
    private int lastDamageTime;
    private int combatStartTime;
    private int combatEndTime;
    public boolean inCombat;
    public boolean takingDamage;
    public final PaperCombatTrackerWrapper paperCombatTracker;
    private static transient /* synthetic */ String cGYhPGOOmm = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    public CombatTracker(LivingEntity mob) {
        this.mob = mob;
        this.paperCombatTracker = new PaperCombatTrackerWrapper(this);
    }

    public void recordDamage(DamageSource source, float damage) {
        this.recheckStatus();
        FallLocation currentFallLocation = FallLocation.getCurrentFallLocation(this.mob);
        CombatEntry combatEntry = new CombatEntry(source, damage, currentFallLocation, (float)this.mob.fallDistance);
        this.recordDamageAndCheckCombatState(combatEntry);
    }

    public void recordDamageAndCheckCombatState(CombatEntry combatEntry) {
        DamageSource source = combatEntry.source();
        this.entries.add(combatEntry);
        this.lastDamageTime = this.mob.tickCount;
        this.takingDamage = true;
        if (!this.inCombat && this.mob.isAlive() && CombatTracker.shouldEnterCombat(source)) {
            this.inCombat = true;
            this.combatEndTime = this.combatStartTime = this.mob.tickCount;
            this.mob.onEnterCombat();
        }
    }

    private static boolean shouldEnterCombat(DamageSource source) {
        return source.getEntity() instanceof LivingEntity;
    }

    private Component getMessageForAssistedFall(Entity entity, Component entityDisplayName, String hasWeaponTranslationKey, String noWeaponTranslationKey) {
        ItemStack itemStack;
        if (entity instanceof LivingEntity) {
            LivingEntity livingEntity = (LivingEntity)entity;
            itemStack = livingEntity.getMainHandItem();
        } else {
            itemStack = ItemStack.EMPTY;
        }
        ItemStack itemStack2 = itemStack;
        return !itemStack2.isEmpty() && itemStack2.has(DataComponents.CUSTOM_NAME) ? Component.translatable(hasWeaponTranslationKey, this.mob.getDisplayName(), entityDisplayName, itemStack2.getDisplayName()) : Component.translatable(noWeaponTranslationKey, this.mob.getDisplayName(), entityDisplayName);
    }

    private Component getFallMessage(CombatEntry combatEntry, @Nullable Entity entity) {
        DamageSource damageSource = combatEntry.source();
        if (!damageSource.is(DamageTypeTags.IS_FALL) && !damageSource.is(DamageTypeTags.ALWAYS_MOST_SIGNIFICANT_FALL)) {
            Component displayName = CombatTracker.getDisplayName(entity);
            Entity entity1 = damageSource.getEntity();
            Component displayName1 = CombatTracker.getDisplayName(entity1);
            if (displayName1 != null && !displayName1.equals(displayName)) {
                return this.getMessageForAssistedFall(entity1, displayName1, "death.fell.assist.item", "death.fell.assist");
            }
            return displayName != null ? this.getMessageForAssistedFall(entity, displayName, "death.fell.finish.item", "death.fell.finish") : Component.translatable("death.fell.killer", this.mob.getDisplayName());
        }
        FallLocation fallLocation = Objects.requireNonNullElse(combatEntry.fallLocation(), FallLocation.GENERIC);
        return Component.translatable(fallLocation.languageKey(), this.mob.getDisplayName());
    }

    private static @Nullable Component getDisplayName(@Nullable Entity entity) {
        return entity == null ? null : entity.getDisplayName();
    }

    public Component getDeathMessage() {
        if (this.entries.isEmpty()) {
            return Component.translatable("death.attack.generic", this.mob.getDisplayName());
        }
        CombatEntry combatEntry = this.entries.get(this.entries.size() - 1);
        DamageSource damageSource = combatEntry.source();
        CombatEntry mostSignificantFall = this.getMostSignificantFall();
        DeathMessageType deathMessageType = damageSource.type().deathMessageType();
        if (deathMessageType == DeathMessageType.FALL_VARIANTS && mostSignificantFall != null) {
            return this.getFallMessage(mostSignificantFall, damageSource.getEntity());
        }
        if (deathMessageType == DeathMessageType.INTENTIONAL_GAME_DESIGN) {
            String string = "death.attack." + damageSource.getMsgId();
            MutableComponent component = ComponentUtils.wrapInSquareBrackets(Component.translatable(string + ".link")).withStyle(INTENTIONAL_GAME_DESIGN_STYLE);
            return Component.translatable(string + ".message", this.mob.getDisplayName(), component);
        }
        return damageSource.getLocalizedDeathMessage(this.mob);
    }

    public @Nullable CombatEntry getMostSignificantFall() {
        CombatEntry combatEntry = null;
        CombatEntry combatEntry1 = null;
        float f = 0.0f;
        float f1 = 0.0f;
        for (int i = 0; i < this.entries.size(); ++i) {
            float f2;
            CombatEntry combatEntry2 = this.entries.get(i);
            CombatEntry combatEntry3 = i > 0 ? this.entries.get(i - 1) : null;
            DamageSource damageSource = combatEntry2.source();
            boolean isAlwaysMostSignificantFall = damageSource.is(DamageTypeTags.ALWAYS_MOST_SIGNIFICANT_FALL);
            float f3 = f2 = isAlwaysMostSignificantFall ? Float.MAX_VALUE : combatEntry2.fallDistance();
            if ((damageSource.is(DamageTypeTags.IS_FALL) || isAlwaysMostSignificantFall) && f2 > 0.0f && (combatEntry == null || f2 > f1)) {
                combatEntry = i > 0 ? combatEntry3 : combatEntry2;
                f1 = f2;
            }
            if (combatEntry2.fallLocation() == null || combatEntry1 != null && !(combatEntry2.damage() > f)) continue;
            combatEntry1 = combatEntry2;
            f = combatEntry2.damage();
        }
        if (f1 > 5.0f && combatEntry != null) {
            return combatEntry;
        }
        return f > 5.0f && combatEntry1 != null ? combatEntry1 : null;
    }

    public int getCombatDuration() {
        return this.inCombat ? this.mob.tickCount - this.combatStartTime : this.combatEndTime - this.combatStartTime;
    }

    public void recheckStatus() {
        int i;
        int n = i = this.inCombat ? 300 : 100;
        if (this.takingDamage && (!this.mob.isAlive() || this.mob.tickCount - this.lastDamageTime > i)) {
            this.resetCombatState();
        }
    }

    public void resetCombatState() {
        boolean flag = this.inCombat;
        this.takingDamage = false;
        this.inCombat = false;
        this.combatEndTime = this.mob.tickCount;
        if (flag) {
            this.mob.onLeaveCombat();
        }
        this.entries.clear();
    }
}

