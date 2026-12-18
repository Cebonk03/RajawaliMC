// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.item.enchantment.effects;

import com.mojang.datafixers.util.Function4;
import com.mojang.datafixers.kinds.Applicative;
import com.mojang.datafixers.kinds.App;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.google.common.collect.HashMultimap;
import net.minecraft.world.entity.EquipmentSlot;
import com.google.common.collect.Multimap;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.enchantment.EnchantedItemInUse;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.StringRepresentable;
import com.mojang.serialization.MapCodec;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.item.enchantment.LevelBasedValue;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.core.Holder;
import net.minecraft.resources.Identifier;

record EnchantmentAttributeEffect(Identifier id, Holder<Attribute> attribute, LevelBasedValue amount, AttributeModifier.Operation operation) implements EnchantmentLocationBasedEffect {
    public static final MapCodec<EnchantmentAttributeEffect> CODEC;
    
    private Identifier idForSlot(final StringRepresentable slot) {
        return this.id.withSuffix("/" + slot.getSerializedName());
    }
    
    public AttributeModifier getModifier(final int enchantmentLevel, final StringRepresentable slot) {
        return new AttributeModifier(this.idForSlot(slot), this.amount().calculate(enchantmentLevel), this.operation());
    }
    
    @Override
    public void onChangedBlock(final ServerLevel level, final int enchantmentLevel, final EnchantedItemInUse item, final Entity entity, final Vec3 pos, final boolean applyTransientEffects) {
        if (applyTransientEffects && entity instanceof LivingEntity) {
            final LivingEntity livingEntity = (LivingEntity)entity;
            livingEntity.getAttributes().addTransientAttributeModifiers(this.makeAttributeMap(enchantmentLevel, item.inSlot()));
        }
    }
    
    @Override
    public void onDeactivated(final EnchantedItemInUse item, final Entity entity, final Vec3 pos, final int enchantmentLevel) {
        if (entity instanceof final LivingEntity livingEntity) {
            livingEntity.getAttributes().removeAttributeModifiers(this.makeAttributeMap(enchantmentLevel, item.inSlot()));
        }
    }
    
    private HashMultimap<Holder<Attribute>, AttributeModifier> makeAttributeMap(final int enchantmentLevel, final EquipmentSlot slot) {
        final HashMultimap<Holder<Attribute>, AttributeModifier> hashMultimap = HashMultimap.create();
        hashMultimap.put();
        return hashMultimap;
    }
    
    @Override
    public MapCodec<EnchantmentAttributeEffect> codec() {
        return EnchantmentAttributeEffect.CODEC;
    }
    
    static {
        CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(Identifier.CODEC.fieldOf("id").forGetter(EnchantmentAttributeEffect::id), Attribute.CODEC.fieldOf("attribute").forGetter(EnchantmentAttributeEffect::attribute), LevelBasedValue.CODEC.fieldOf("amount").forGetter(EnchantmentAttributeEffect::amount), AttributeModifier.Operation.CODEC.fieldOf("operation").forGetter(EnchantmentAttributeEffect::operation)).apply(instance, EnchantmentAttributeEffect::new));
    }
}
