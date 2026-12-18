// 
// Decompiled by Procyon v0.6.0
// 

package io.papermc.paper.world.damagesource;

import net.minecraft.util.Util;
import com.google.common.collect.HashBiMap;
import net.minecraft.Optionull;
import io.papermc.paper.adventure.PaperAdventure;
import net.kyori.adventure.text.Component;
import java.util.ArrayList;
import java.util.List;
import org.bukkit.entity.LivingEntity;
import net.minecraft.world.damagesource.FallLocation;
import com.google.common.collect.BiMap;
import org.jspecify.annotations.NullMarked;

@NullMarked
record PaperCombatTrackerWrapper(net.minecraft.world.damagesource.CombatTracker handle) implements CombatTracker {
    private static final BiMap<FallLocation, FallLocationType> FALL_LOCATION_MAPPING;
    
    @Override
    public LivingEntity getEntity() {
        return this.handle.mob.getBukkitLivingEntity();
    }
    
    @Override
    public List<CombatEntry> getCombatEntries() {
        final List<CombatEntry> combatEntries = new ArrayList<CombatEntry>(this.handle.entries.size());
        this.handle.entries.forEach(combatEntry -> combatEntries.add(new PaperCombatEntryWrapper(combatEntry)));
        return combatEntries;
    }
    
    @Override
    public void setCombatEntries(final List<CombatEntry> combatEntries) {
        this.handle.entries.clear();
        combatEntries.forEach(combatEntry -> this.handle.entries.add(((PaperCombatEntryWrapper)combatEntry).handle()));
    }
    
    @Override
    public CombatEntry computeMostSignificantFall() {
        final net.minecraft.world.damagesource.CombatEntry combatEntry = this.handle.getMostSignificantFall();
        return (combatEntry == null) ? null : new PaperCombatEntryWrapper(combatEntry);
    }
    
    @Override
    public boolean isInCombat() {
        return this.handle.inCombat;
    }
    
    @Override
    public boolean isTakingDamage() {
        return this.handle.takingDamage;
    }
    
    @Override
    public int getCombatDuration() {
        return this.handle.getCombatDuration();
    }
    
    @Override
    public void addCombatEntry(final CombatEntry combatEntry) {
        final net.minecraft.world.damagesource.CombatEntry entry = ((PaperCombatEntryWrapper)combatEntry).handle();
        this.handle.recordDamageAndCheckCombatState(entry);
    }
    
    @Override
    public Component getDeathMessage() {
        return PaperAdventure.asAdventure(this.handle.getDeathMessage());
    }
    
    @Override
    public void resetCombatState() {
        this.handle.resetCombatState();
    }
    
    @Override
    public FallLocationType calculateFallLocationType() {
        final FallLocation fallLocation = FallLocation.getCurrentFallLocation(this.handle().mob);
        return Optionull.map(fallLocation, PaperCombatTrackerWrapper::minecraftToPaper);
    }
    
    public static FallLocation paperToMinecraft(final FallLocationType fallLocationType) {
        final FallLocation fallLocation = PaperCombatTrackerWrapper.FALL_LOCATION_MAPPING.inverse().get(fallLocationType);
        if (fallLocation == null) {
            throw new IllegalArgumentException("Unknown fall location type: " + fallLocationType.id());
        }
        return fallLocation;
    }
    
    public static FallLocationType minecraftToPaper(final FallLocation fallLocation) {
        final FallLocationType fallLocationType = PaperCombatTrackerWrapper.FALL_LOCATION_MAPPING.get(fallLocation);
        if (fallLocationType == null) {
            throw new IllegalArgumentException("Unknown fall location: " + fallLocation.id());
        }
        return fallLocationType;
    }
    
    static {
        FALL_LOCATION_MAPPING = Util.make(() -> {
            final HashBiMap<Object, Object> map = HashBiMap.create(8);
            map.put(FallLocation.GENERIC, FallLocationType.GENERIC);
            map.put(FallLocation.LADDER, FallLocationType.LADDER);
            map.put(FallLocation.VINES, FallLocationType.VINES);
            map.put(FallLocation.WEEPING_VINES, FallLocationType.WEEPING_VINES);
            map.put(FallLocation.TWISTING_VINES, FallLocationType.TWISTING_VINES);
            map.put(FallLocation.SCAFFOLDING, FallLocationType.SCAFFOLDING);
            map.put(FallLocation.OTHER_CLIMBABLE, FallLocationType.OTHER_CLIMBABLE);
            map.put(FallLocation.WATER, FallLocationType.WATER);
            return (BiMap<FallLocation, FallLocationType>)map;
        });
    }
}
