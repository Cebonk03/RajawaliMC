// 
// Decompiled by Procyon v0.6.0
// 

package io.papermc.paper;

import org.bukkit.entity.Pose;
import java.util.Set;
import java.util.function.Function;
import org.bukkit.GameRule;
import net.kyori.adventure.text.Component;
import org.jetbrains.annotations.Contract;
import com.destroystokyo.paper.SkinParts;
import io.papermc.paper.datacomponent.item.ResolvableProfile;
import io.papermc.paper.command.brigadier.CommandSourceStack;
import java.util.function.Predicate;
import io.papermc.paper.world.damagesource.FallLocationType;
import io.papermc.paper.world.damagesource.CombatEntry;
import org.bukkit.damage.DamageSource;
import org.bukkit.entity.LivingEntity;
import org.bukkit.block.Biome;
import org.bukkit.damage.DamageEffect;
import net.kyori.adventure.util.Services;
import org.jetbrains.annotations.ApiStatus;
import org.jspecify.annotations.NullMarked;

@NullMarked
@ApiStatus.Internal
public interface InternalAPIBridge
{
    default InternalAPIBridge get() {
        class Holder
        {
            public static final InternalAPIBridge INSTANCE;
            
            static {
                INSTANCE = Services.service(InternalAPIBridge.class).orElseThrow();
            }
        }
        
        return Holder.INSTANCE;
    }
    
    DamageEffect getDamageEffect(final String p0);
    
    @Deprecated(forRemoval = true, since = "1.21.5")
    @ApiStatus.ScheduledForRemoval(inVersion = "1.22")
    Biome constructLegacyCustomBiome();
    
    CombatEntry createCombatEntry(final LivingEntity p0, final DamageSource p1, final float p2);
    
    CombatEntry createCombatEntry(final DamageSource p0, final float p1, final FallLocationType p2, final float p3);
    
    Predicate<CommandSourceStack> restricted(final Predicate<CommandSourceStack> p0);
    
    ResolvableProfile defaultMannequinProfile();
    
    @Contract(value = "-> new", pure = true)
    SkinParts.Mutable allSkinParts();
    
    Component defaultMannequinDescription();
    
     <MODERN, LEGACY> GameRule<LEGACY> legacyGameRuleBridge(final GameRule<MODERN> p0, final Function<LEGACY, MODERN> p1, final Function<MODERN, LEGACY> p2, final Class<LEGACY> p3);
    
    Set<Pose> validMannequinPoses();
}
