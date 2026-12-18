// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.item.alchemy;

import net.minecraft.network.codec.ByteBufCodecs;
import com.mojang.datafixers.util.Function4;
import com.mojang.datafixers.kinds.Applicative;
import com.mojang.datafixers.kinds.App;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.component.DataComponentGetter;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.world.item.component.Consumable;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.world.item.component.ItemAttributeModifiers;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.world.effect.MobEffectUtil;
import com.mojang.datafixers.util.Pair;
import net.minecraft.world.level.Level;
import org.bukkit.event.entity.EntityPotionEffectEvent;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.LivingEntity;
import com.google.common.base.Function;
import com.google.common.collect.Lists;
import net.minecraft.util.ARGB;
import net.minecraft.world.effect.MobEffect;
import java.util.OptionalInt;
import net.minecraft.util.Util;
import java.util.Iterator;
import java.util.function.Consumer;
import com.google.common.collect.Iterables;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Item;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import com.mojang.serialization.Codec;
import net.minecraft.network.chat.Component;
import net.minecraft.world.effect.MobEffectInstance;
import java.util.List;
import net.minecraft.core.Holder;
import java.util.Optional;
import net.minecraft.world.item.component.TooltipProvider;
import net.minecraft.world.item.component.ConsumableListener;

record PotionContents(Optional<Holder<Potion>> potion, Optional<Integer> customColor, List<MobEffectInstance> customEffects, Optional<String> customName) implements ConsumableListener, TooltipProvider {
    public static final PotionContents EMPTY;
    private static final Component NO_EFFECT;
    public static final int BASE_POTION_COLOR = -13083194;
    private static final Codec<PotionContents> FULL_CODEC;
    public static final Codec<PotionContents> CODEC;
    public static final StreamCodec<RegistryFriendlyByteBuf, PotionContents> STREAM_CODEC;
    
    public PotionContents(final Holder<Potion> potion) {
        this(Optional.of(potion), Optional.empty(), List.of(), Optional.empty());
    }
    
    public static ItemStack createItemStack(final Item item, final Holder<Potion> potion) {
        final ItemStack itemStack = new ItemStack(item);
        itemStack.set(DataComponents.POTION_CONTENTS, new PotionContents(potion));
        return itemStack;
    }
    
    public boolean is(final Holder<Potion> potion) {
        return this.potion.isPresent() && this.potion.get().is(potion) && this.customEffects.isEmpty();
    }
    
    public Iterable<MobEffectInstance> getAllEffects() {
        if (this.potion.isEmpty()) {
            return this.customEffects;
        }
        return this.customEffects.isEmpty() ? this.potion.get().value().getEffects() : Iterables.concat((Iterable<? extends MobEffectInstance>)this.potion.get().value().getEffects(), (Iterable<? extends MobEffectInstance>)this.customEffects);
    }
    
    public void forEachEffect(final Consumer<MobEffectInstance> action, final float durationScale) {
        if (this.potion.isPresent()) {
            for (final MobEffectInstance mobEffectInstance : this.potion.get().value().getEffects()) {
                action.accept(mobEffectInstance.withScaledDuration(durationScale));
            }
        }
        for (final MobEffectInstance mobEffectInstance : this.customEffects) {
            action.accept(mobEffectInstance.withScaledDuration(durationScale));
        }
    }
    
    public PotionContents withPotion(final Holder<Potion> potion) {
        return new PotionContents(Optional.of(potion), this.customColor, this.customEffects, this.customName);
    }
    
    public PotionContents withEffectAdded(final MobEffectInstance effect) {
        return new PotionContents(this.potion, this.customColor, Util.copyAndAdd(this.customEffects, effect), this.customName);
    }
    
    public int getColor() {
        return this.getColorOr(-13083194);
    }
    
    public int getColorOr(final int defaultValue) {
        return this.customColor.isPresent() ? this.customColor.get() : getColorOptional(this.getAllEffects()).orElse(defaultValue);
    }
    
    public Component getName(final String name) {
        final String string = this.customName.or(() -> this.potion.map(potion -> potion.value().name())).orElse("empty");
        return Component.translatable(name + string);
    }
    
    public static OptionalInt getColorOptional(final Iterable<MobEffectInstance> effects) {
        int i = 0;
        int i2 = 0;
        int i3 = 0;
        int i4 = 0;
        for (final MobEffectInstance mobEffectInstance : effects) {
            if (mobEffectInstance.isVisible()) {
                final int color = mobEffectInstance.getEffect().value().getColor();
                final int i5 = mobEffectInstance.getAmplifier() + 1;
                i += i5 * ARGB.red(color);
                i2 += i5 * ARGB.green(color);
                i3 += i5 * ARGB.blue(color);
                i4 += i5;
            }
        }
        return (i4 == 0) ? OptionalInt.empty() : OptionalInt.of(ARGB.color(i / i4, i2 / i4, i3 / i4));
    }
    
    public boolean hasEffects() {
        return !this.customEffects.isEmpty() || (this.potion.isPresent() && !this.potion.get().value().getEffects().isEmpty());
    }
    
    public List<MobEffectInstance> customEffects() {
        return Lists.transform(this.customEffects, (Function<? super MobEffectInstance, ? extends MobEffectInstance>)MobEffectInstance::new);
    }
    
    public void applyToLivingEntity(final LivingEntity entity, final float durationScale) {
        final Level level = entity.level();
        if (level instanceof final ServerLevel serverLevel) {
            Player player3;
            if (entity instanceof final Player player4) {
                final Player player = player3 = player4;
            }
            else {
                player3 = null;
            }
            final Player player2 = player3;
            this.forEachEffect(effect -> {
                if (effect.getEffect().value().isInstantenous()) {
                    effect.getEffect().value().applyInstantenousEffect(serverLevel, player1, player1, entity, effect.getAmplifier(), 1.0);
                }
                else {
                    entity.addEffect(effect, EntityPotionEffectEvent.Cause.POTION_DRINK);
                }
            }, durationScale);
        }
    }
    
    public static void addPotionTooltip(final Iterable<MobEffectInstance> effects, final Consumer<Component> tooltipAdder, final float durationFactor, final float ticksPerSecond) {
        final List<Pair<Holder<Attribute>, AttributeModifier>> list = (List<Pair<Holder<Attribute>, AttributeModifier>>)Lists.newArrayList();
        boolean flag = true;
        for (final MobEffectInstance mobEffectInstance : effects) {
            flag = false;
            final Holder<MobEffect> effect = mobEffectInstance.getEffect();
            final int amplifier = mobEffectInstance.getAmplifier();
            effect.value().createModifiers(amplifier, (attribute, modifier) -> list.add(new Pair(attribute, modifier)));
            MutableComponent potionDescription = getPotionDescription(effect, amplifier);
            if (!mobEffectInstance.endsWithin(20)) {
                potionDescription = Component.translatable("potion.withDuration", potionDescription, MobEffectUtil.formatDuration(mobEffectInstance, durationFactor, ticksPerSecond));
            }
            tooltipAdder.accept(potionDescription.withStyle(effect.value().getCategory().getTooltipFormatting()));
        }
        if (flag) {
            tooltipAdder.accept(PotionContents.NO_EFFECT);
        }
        if (!list.isEmpty()) {
            tooltipAdder.accept(CommonComponents.EMPTY);
            tooltipAdder.accept(Component.translatable("potion.whenDrank").withStyle(ChatFormatting.DARK_PURPLE));
            for (Pair<Holder<Attribute>, AttributeModifier> pair : list) {
                final AttributeModifier attributeModifier = pair.getSecond();
                final double amount = attributeModifier.amount();
                double d;
                if (attributeModifier.operation() != AttributeModifier.Operation.ADD_MULTIPLIED_BASE && attributeModifier.operation() != AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL) {
                    d = attributeModifier.amount();
                }
                else {
                    d = attributeModifier.amount() * 100.0;
                }
                if (amount > 0.0) {
                    tooltipAdder.accept(Component.translatable("attribute.modifier.plus." + attributeModifier.operation().id(), ItemAttributeModifiers.ATTRIBUTE_MODIFIER_FORMAT.format(d), Component.translatable(pair.getFirst().value().getDescriptionId())).withStyle(ChatFormatting.BLUE));
                }
                else {
                    if (amount >= 0.0) {
                        continue;
                    }
                    d *= -1.0;
                    tooltipAdder.accept(Component.translatable("attribute.modifier.take." + attributeModifier.operation().id(), ItemAttributeModifiers.ATTRIBUTE_MODIFIER_FORMAT.format(d), Component.translatable(pair.getFirst().value().getDescriptionId())).withStyle(ChatFormatting.RED));
                }
            }
        }
    }
    
    public static MutableComponent getPotionDescription(final Holder<MobEffect> effect, final int level) {
        final MutableComponent mutableComponent = Component.translatable(effect.value().getDescriptionId());
        return (level > 0) ? Component.translatable("potion.withAmplifier", mutableComponent, Component.translatable("potion.potency." + level)) : mutableComponent;
    }
    
    @Override
    public void onConsume(final Level level, final LivingEntity entity, final ItemStack stack, final Consumable consumable) {
        this.applyToLivingEntity(entity, stack.getOrDefault(DataComponents.POTION_DURATION_SCALE, 1.0f));
    }
    
    @Override
    public void addToTooltip(final Item.TooltipContext context, final Consumer<Component> tooltipAdder, final TooltipFlag flag, final DataComponentGetter componentGetter) {
        addPotionTooltip(this.getAllEffects(), tooltipAdder, componentGetter.getOrDefault(DataComponents.POTION_DURATION_SCALE, 1.0f), context.tickRate());
    }
    
    static {
        EMPTY = new PotionContents(Optional.empty(), Optional.empty(), List.of(), Optional.empty());
        NO_EFFECT = Component.translatable("effect.none").withStyle(ChatFormatting.GRAY);
        FULL_CODEC = RecordCodecBuilder.create(instance -> instance.group(Potion.CODEC.optionalFieldOf("potion").forGetter(PotionContents::potion), Codec.INT.optionalFieldOf("custom_color").forGetter(PotionContents::customColor), MobEffectInstance.CODEC.listOf().optionalFieldOf("custom_effects", List.of()).forGetter(PotionContents::customEffects), Codec.STRING.optionalFieldOf("custom_name").forGetter(PotionContents::customName)).apply(instance, PotionContents::new));
        CODEC = Codec.withAlternative(PotionContents.FULL_CODEC, Potion.CODEC, PotionContents::new);
        STREAM_CODEC = StreamCodec.composite((StreamCodec<? super RegistryFriendlyByteBuf, Optional>)Potion.STREAM_CODEC.apply(ByteBufCodecs::optional), PotionContents::potion, (StreamCodec<? super RegistryFriendlyByteBuf, Optional>)ByteBufCodecs.INT.apply(ByteBufCodecs::optional), PotionContents::customColor, (StreamCodec<? super RegistryFriendlyByteBuf, List>)MobEffectInstance.STREAM_CODEC.apply((StreamCodec.CodecOperation<RegistryFriendlyByteBuf, MobEffectInstance, T3>)ByteBufCodecs.list()), PotionContents::customEffects, (StreamCodec<? super RegistryFriendlyByteBuf, Optional>)ByteBufCodecs.STRING_UTF8.apply(ByteBufCodecs::optional), PotionContents::customName, PotionContents::new);
    }
}
