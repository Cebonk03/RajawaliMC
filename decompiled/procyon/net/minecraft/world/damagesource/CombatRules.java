// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.damagesource;

import net.minecraft.world.level.Level;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Mth;
import com.universeprojects.config.UniverseConfig;
import net.minecraft.world.entity.LivingEntity;

public class CombatRules
{
    public static final float MAX_ARMOR = 20.0f;
    public static final float ARMOR_PROTECTION_DIVIDER = 25.0f;
    public static final float BASE_ARMOR_TOUGHNESS = 2.0f;
    public static final float MIN_ARMOR_RATIO = 0.2f;
    private static final int NUM_ARMOR_ITEMS = 4;
    
    public static float getDamageAfterAbsorb(final LivingEntity entity, final float damageAmount, final DamageSource damageSource, final float armorValue, final float armorToughness) {
        final float f = 2.0f + armorToughness / 4.0f;
        final float f2 = Mth.clamp(armorValue - damageAmount / f, armorValue * 0.2f, UniverseConfig.disableArmorReductionLimit ? Float.MAX_VALUE : 20.0f);
        final float f3 = f2 / 25.0f;
        final ItemStack weaponItem = damageSource.getWeaponItem();
        float f4 = 0.0f;
        Label_0101: {
            if (weaponItem != null) {
                final Level level = entity.level();
                if (level instanceof final ServerLevel serverLevel) {
                    f4 = Mth.clamp(EnchantmentHelper.modifyArmorEffectiveness(serverLevel, weaponItem, entity, damageSource, f3), 0.0f, 1.0f);
                    break Label_0101;
                }
            }
            f4 = f3;
        }
        final float f5 = 1.0f - f4;
        return damageAmount * f5;
    }
    
    public static float getDamageAfterMagicAbsorb(final float damageAmount, final float enchantModifiers) {
        final float f = Mth.clamp(enchantModifiers, 0.0f, UniverseConfig.disableArmorReductionLimit ? Float.MAX_VALUE : 20.0f);
        return damageAmount * (1.0f - f / 25.0f);
    }
}
