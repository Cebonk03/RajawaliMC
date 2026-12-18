/*
 * Decompiled with CFR 0.152.
 */
package org.bukkit.potion;

import java.util.Map;
import org.bukkit.Color;
import org.bukkit.NamespacedKey;
import org.bukkit.attribute.Attribute;
import org.bukkit.attribute.AttributeModifier;
import org.bukkit.potion.PotionEffectType;
import org.jetbrains.annotations.NotNull;

@Deprecated(since="1.20.3", forRemoval=true)
public abstract class PotionEffectTypeWrapper
extends PotionEffectType {
    protected PotionEffectTypeWrapper() {
    }

    @NotNull
    public PotionEffectType getType() {
        return this;
    }

    @Override
    public boolean isInstant() {
        return this.getType().isInstant();
    }

    @Override
    @NotNull
    public Color getColor() {
        return this.getType().getColor();
    }

    @Override
    @NotNull
    public NamespacedKey getKey() {
        return this.getType().getKey();
    }

    @Override
    @NotNull
    public Map<Attribute, AttributeModifier> getEffectAttributes() {
        return this.getType().getEffectAttributes();
    }

    @Override
    public double getAttributeModifierAmount(@NotNull Attribute attribute, int effectAmplifier) {
        return this.getType().getAttributeModifierAmount(attribute, effectAmplifier);
    }

    @Override
    @NotNull
    public PotionEffectType.Category getEffectCategory() {
        return this.getType().getEffectCategory();
    }

    @Override
    @NotNull
    public String translationKey() {
        return this.getType().translationKey();
    }
}

