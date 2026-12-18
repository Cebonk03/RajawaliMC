// 
// Decompiled by Procyon v0.6.0
// 

package io.papermc.paper;

import org.bukkit.craftbukkit.entity.CraftMannequin;
import org.bukkit.entity.Pose;
import java.util.Set;
import org.bukkit.craftbukkit.CraftGameRule;
import java.util.function.Function;
import org.bukkit.GameRule;
import io.papermc.paper.adventure.PaperAdventure;
import net.kyori.adventure.text.Component;
import com.destroystokyo.paper.PaperSkinParts;
import com.destroystokyo.paper.SkinParts;
import io.papermc.paper.datacomponent.item.PaperResolvableProfile;
import net.minecraft.world.entity.decoration.Mannequin;
import io.papermc.paper.datacomponent.item.ResolvableProfile;
import net.minecraft.commands.Commands;
import io.papermc.paper.command.brigadier.CommandSourceStack;
import java.util.function.Predicate;
import io.papermc.paper.world.damagesource.PaperCombatEntryWrapper;
import net.minecraft.Optionull;
import io.papermc.paper.world.damagesource.PaperCombatTrackerWrapper;
import io.papermc.paper.world.damagesource.FallLocationType;
import org.bukkit.craftbukkit.damage.CraftDamageSource;
import net.minecraft.world.damagesource.FallLocation;
import org.bukkit.craftbukkit.entity.CraftLivingEntity;
import io.papermc.paper.world.damagesource.CombatEntry;
import org.bukkit.damage.DamageSource;
import org.bukkit.entity.LivingEntity;
import org.bukkit.craftbukkit.block.CraftBiome;
import org.bukkit.block.Biome;
import org.bukkit.craftbukkit.damage.CraftDamageEffect;
import org.bukkit.damage.DamageEffect;
import org.jspecify.annotations.NullMarked;

@NullMarked
public class PaperServerInternalAPIBridge implements InternalAPIBridge
{
    public static final PaperServerInternalAPIBridge INSTANCE;
    
    @Override
    public DamageEffect getDamageEffect(final String key) {
        return CraftDamageEffect.getById(key);
    }
    
    @Override
    public Biome constructLegacyCustomBiome() {
        class Holder
        {
            static final Biome LEGACY_CUSTOM;
            
            Holder(final PaperServerInternalAPIBridge this$0) {
            }
            
            static {
                LEGACY_CUSTOM = new CraftBiome.LegacyCustomBiomeImpl();
            }
        }
        return Holder.LEGACY_CUSTOM;
    }
    
    @Override
    public CombatEntry createCombatEntry(final LivingEntity entity, final DamageSource damageSource, final float damage) {
        final net.minecraft.world.entity.LivingEntity mob = ((CraftLivingEntity)entity).getHandle();
        final FallLocation fallLocation = FallLocation.getCurrentFallLocation(mob);
        return this.createCombatEntry(((CraftDamageSource)damageSource).getHandle(), damage, fallLocation, (float)mob.fallDistance);
    }
    
    @Override
    public CombatEntry createCombatEntry(final DamageSource damageSource, final float damage, final FallLocationType fallLocationType, final float fallDistance) {
        return this.createCombatEntry(((CraftDamageSource)damageSource).getHandle(), damage, Optionull.map(fallLocationType, PaperCombatTrackerWrapper::paperToMinecraft), fallDistance);
    }
    
    private CombatEntry createCombatEntry(final net.minecraft.world.damagesource.DamageSource damageSource, final float damage, final FallLocation fallLocation, final float fallDistance) {
        return new PaperCombatEntryWrapper(new net.minecraft.world.damagesource.CombatEntry(damageSource, damage, fallLocation, fallDistance));
    }
    
    @Override
    public Predicate<CommandSourceStack> restricted(final Predicate<CommandSourceStack> predicate) {
        record RestrictedPredicate(Predicate<CommandSourceStack> predicate) implements Predicate<CommandSourceStack>, Commands.RestrictedMarker {
            @Override
            public boolean test(final CommandSourceStack commandSourceStack) {
                return this.predicate.test(commandSourceStack);
            }
        }
        return new RestrictedPredicate(predicate);
    }
    
    @Override
    public ResolvableProfile defaultMannequinProfile() {
        return new PaperResolvableProfile(Mannequin.DEFAULT_PROFILE);
    }
    
    @Override
    public SkinParts.Mutable allSkinParts() {
        return new PaperSkinParts.Mutable(Mannequin.ALL_LAYERS);
    }
    
    @Override
    public Component defaultMannequinDescription() {
        return PaperAdventure.asAdventure(Mannequin.DEFAULT_DESCRIPTION);
    }
    
    @Override
    public <MODERN, LEGACY> GameRule<LEGACY> legacyGameRuleBridge(final GameRule<MODERN> rule, final Function<LEGACY, MODERN> fromLegacyToModern, final Function<MODERN, LEGACY> toLegacyFromModern, final Class<LEGACY> legacyClass) {
        return CraftGameRule.wrap(rule, fromLegacyToModern, toLegacyFromModern, legacyClass);
    }
    
    @Override
    public Set<Pose> validMannequinPoses() {
        return CraftMannequin.VALID_POSES;
    }
    
    static {
        INSTANCE = new PaperServerInternalAPIBridge();
    }
}
