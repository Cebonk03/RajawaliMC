// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.craftbukkit.attribute;

import com.google.common.base.Preconditions;
import org.bukkit.attribute.AttributeInstance;
import org.bukkit.attribute.Attribute;
import java.util.Locale;
import com.google.common.collect.ImmutableMap;
import net.minecraft.world.entity.ai.attributes.AttributeMap;
import org.bukkit.attribute.Attributable;

public class CraftAttributeMap implements Attributable
{
    private final AttributeMap handle;
    private static final ImmutableMap<String, String> LEGACY_ATTRIBUTE_MAP;
    
    public static String convertIfNeeded(String nms) {
        nms = CraftAttributeMap.LEGACY_ATTRIBUTE_MAP.getOrDefault(nms, nms);
        if (!nms.toLowerCase(Locale.ROOT).equals(nms) || nms.indexOf(32) != -1) {
            return null;
        }
        return nms;
    }
    
    public CraftAttributeMap(final AttributeMap handle) {
        this.handle = handle;
    }
    
    @Override
    public AttributeInstance getAttribute(final Attribute attribute) {
        Preconditions.checkArgument(attribute != null, (Object)"attribute");
        final net.minecraft.world.entity.ai.attributes.AttributeInstance nms = this.handle.getInstance(CraftAttribute.bukkitToMinecraftHolder(attribute));
        return (nms == null) ? null : new CraftAttributeInstance(nms, attribute);
    }
    
    @Override
    public void registerAttribute(final Attribute attribute) {
        Preconditions.checkArgument(attribute != null, (Object)"attribute");
        this.handle.registerAttribute(CraftAttribute.bukkitToMinecraftHolder(attribute));
    }
    
    static {
        LEGACY_ATTRIBUTE_MAP = ImmutableMap.builder().put("generic.maxHealth", "generic.max_health").put("Max Health", "generic.max_health").put("zombie.spawnReinforcements", "zombie.spawn_reinforcements").put("Spawn Reinforcements Chance", "zombie.spawn_reinforcements").put("horse.jumpStrength", "horse.jump_strength").put("Jump Strength", "horse.jump_strength").put("generic.followRange", "generic.follow_range").put("Follow Range", "generic.follow_range").put("generic.knockbackResistance", "generic.knockback_resistance").put("Knockback Resistance", "generic.knockback_resistance").put("generic.movementSpeed", "generic.movement_speed").put("Movement Speed", "generic.movement_speed").put("generic.flyingSpeed", "generic.flying_speed").put("Flying Speed", "generic.flying_speed").put("generic.attackDamage", "generic.attack_damage").put("generic.attackKnockback", "generic.attack_knockback").put("generic.attackSpeed", "generic.attack_speed").put("generic.armorToughness", "generic.armor_toughness").buildOrThrow();
    }
}
