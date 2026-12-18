/*
 * Decompiled with CFR 0.152.
 */
package io.papermc.paper;

import com.destroystokyo.paper.SkinParts;
import io.papermc.paper.command.brigadier.CommandSourceStack;
import io.papermc.paper.datacomponent.item.ResolvableProfile;
import io.papermc.paper.world.damagesource.CombatEntry;
import io.papermc.paper.world.damagesource.FallLocationType;
import java.util.Set;
import java.util.function.Function;
import java.util.function.Predicate;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.util.Services;
import org.bukkit.GameRule;
import org.bukkit.block.Biome;
import org.bukkit.damage.DamageEffect;
import org.bukkit.damage.DamageSource;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Pose;
import org.jetbrains.annotations.ApiStatus;
import org.jetbrains.annotations.Contract;
import org.jspecify.annotations.NullMarked;
import org.jspecify.annotations.Nullable;

@NullMarked
@ApiStatus.Internal
public interface InternalAPIBridge {
    public static InternalAPIBridge get() {
        class Holder {
            public static final InternalAPIBridge INSTANCE = Services.service(InternalAPIBridge.class).orElseThrow();
            private static transient /* synthetic */ String QtGBzRAhaj = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

            Holder() {
            }
        }
        return Holder.INSTANCE;
    }

    public DamageEffect getDamageEffect(String var1);

    @Deprecated(forRemoval=true, since="1.21.5")
    @ApiStatus.ScheduledForRemoval(inVersion="1.22")
    public Biome constructLegacyCustomBiome();

    public CombatEntry createCombatEntry(LivingEntity var1, DamageSource var2, float var3);

    public CombatEntry createCombatEntry(DamageSource var1, float var2, @Nullable FallLocationType var3, float var4);

    public Predicate<CommandSourceStack> restricted(Predicate<CommandSourceStack> var1);

    public ResolvableProfile defaultMannequinProfile();

    @Contract(value="-> new", pure=true)
    public SkinParts.Mutable allSkinParts();

    public Component defaultMannequinDescription();

    public <MODERN, LEGACY> GameRule<LEGACY> legacyGameRuleBridge(GameRule<MODERN> var1, Function<LEGACY, MODERN> var2, Function<MODERN, LEGACY> var3, Class<LEGACY> var4);

    public Set<Pose> validMannequinPoses();
}

