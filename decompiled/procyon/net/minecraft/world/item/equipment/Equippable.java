// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.item.equipment;

import java.util.function.Function;
import net.minecraft.network.codec.ByteBufCodecs;
import com.mojang.datafixers.util.Function11;
import com.mojang.datafixers.kinds.Applicative;
import net.minecraft.core.RegistryCodecs;
import net.minecraft.core.registries.Registries;
import com.mojang.datafixers.kinds.App;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.stats.Stat;
import net.minecraft.stats.Stats;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.item.enchantment.EnchantmentEffectComponents;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.core.HolderGetter;
import net.minecraft.tags.EntityTypeTags;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.item.DyeColor;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import com.mojang.serialization.Codec;
import net.minecraft.world.entity.EntityType;
import net.minecraft.core.HolderSet;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import java.util.Optional;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.core.Holder;
import net.minecraft.world.entity.EquipmentSlot;

record Equippable(EquipmentSlot slot, Holder<SoundEvent> equipSound, Optional<ResourceKey<EquipmentAsset>> assetId, Optional<Identifier> cameraOverlay, Optional<HolderSet<EntityType<?>>> allowedEntities, boolean dispensable, boolean swappable, boolean damageOnHurt, boolean equipOnInteract, boolean canBeSheared, Holder<SoundEvent> shearingSound) {
    public static final Codec<Equippable> CODEC;
    public static final StreamCodec<RegistryFriendlyByteBuf, Equippable> STREAM_CODEC;
    
    public static Equippable llamaSwag(final DyeColor color) {
        return builder(EquipmentSlot.BODY).setEquipSound(SoundEvents.LLAMA_SWAG).setAsset(EquipmentAssets.CARPETS.get(color)).setAllowedEntities(EntityType.LLAMA, EntityType.TRADER_LLAMA).setCanBeSheared(true).setShearingSound(SoundEvents.LLAMA_CARPET_UNEQUIP).build();
    }
    
    public static Equippable saddle() {
        final HolderGetter<EntityType<?>> holderGetter = BuiltInRegistries.acquireBootstrapRegistrationLookup(BuiltInRegistries.ENTITY_TYPE);
        return builder(EquipmentSlot.SADDLE).setEquipSound(SoundEvents.HORSE_SADDLE).setAsset(EquipmentAssets.SADDLE).setAllowedEntities(holderGetter.getOrThrow(EntityTypeTags.CAN_EQUIP_SADDLE)).setEquipOnInteract(true).setCanBeSheared(true).setShearingSound(SoundEvents.SADDLE_UNEQUIP).build();
    }
    
    public static Equippable harness(final DyeColor color) {
        final HolderGetter<EntityType<?>> holderGetter = BuiltInRegistries.acquireBootstrapRegistrationLookup(BuiltInRegistries.ENTITY_TYPE);
        return builder(EquipmentSlot.BODY).setEquipSound(SoundEvents.HARNESS_EQUIP).setAsset(EquipmentAssets.HARNESSES.get(color)).setAllowedEntities(holderGetter.getOrThrow(EntityTypeTags.CAN_EQUIP_HARNESS)).setEquipOnInteract(true).setCanBeSheared(true).setShearingSound(BuiltInRegistries.SOUND_EVENT.wrapAsHolder(SoundEvents.HARNESS_UNEQUIP)).build();
    }
    
    public static Builder builder(final EquipmentSlot slot) {
        return new Builder(slot);
    }
    
    public InteractionResult swapWithEquipmentSlot(final ItemStack stack, final Player player) {
        if (!player.canUseSlot(this.slot) || !this.canBeEquippedBy(player.getType())) {
            return InteractionResult.PASS;
        }
        final ItemStack itemBySlot = player.getItemBySlot(this.slot);
        if ((EnchantmentHelper.has(itemBySlot, EnchantmentEffectComponents.PREVENT_ARMOR_CHANGE) && !player.isCreative()) || ItemStack.isSameItemSameComponents(stack, itemBySlot)) {
            return InteractionResult.FAIL;
        }
        if (!player.level().isClientSide()) {
            player.awardStat(Stats.ITEM_USED.get(stack.getItem()));
        }
        if (stack.getCount() <= 1) {
            final ItemStack itemStack = itemBySlot.isEmpty() ? stack : itemBySlot.copyAndClear();
            final ItemStack itemStack2 = player.isCreative() ? stack.copy() : stack.copyAndClear();
            player.setItemSlot(this.slot, itemStack2);
            return InteractionResult.SUCCESS.heldItemTransformedTo(itemStack);
        }
        final ItemStack itemStack = itemBySlot.copyAndClear();
        final ItemStack itemStack2 = stack.consumeAndReturn(1, player);
        player.setItemSlot(this.slot, itemStack2);
        if (!player.getInventory().add(itemStack)) {
            player.drop(itemStack, false);
        }
        return InteractionResult.SUCCESS.heldItemTransformedTo(stack);
    }
    
    public InteractionResult equipOnTarget(final Player player, final LivingEntity entity, final ItemStack stack) {
        if (entity.isEquippableInSlot(stack, this.slot) && !entity.hasItemInSlot(this.slot) && entity.isAlive()) {
            if (!player.level().isClientSide()) {
                entity.setItemSlot(this.slot, stack.split(1));
                if (entity instanceof final Mob mob) {
                    mob.setGuaranteedDrop(this.slot);
                }
            }
            return InteractionResult.SUCCESS;
        }
        return InteractionResult.PASS;
    }
    
    public boolean canBeEquippedBy(final EntityType<?> entityType) {
        return this.allowedEntities.isEmpty() || this.allowedEntities.get().contains(entityType.builtInRegistryHolder());
    }
    
    static {
        CODEC = RecordCodecBuilder.create(instance -> instance.group(EquipmentSlot.CODEC.fieldOf("slot").forGetter(Equippable::slot), SoundEvent.CODEC.optionalFieldOf("equip_sound", SoundEvents.ARMOR_EQUIP_GENERIC).forGetter(Equippable::equipSound), ResourceKey.codec((ResourceKey<? extends Registry<Object>>)EquipmentAssets.ROOT_ID).optionalFieldOf("asset_id").forGetter(Equippable::assetId), Identifier.CODEC.optionalFieldOf("camera_overlay").forGetter(Equippable::cameraOverlay), RegistryCodecs.homogeneousList((ResourceKey<? extends Registry<Object>>)Registries.ENTITY_TYPE).optionalFieldOf("allowed_entities").forGetter(Equippable::allowedEntities), Codec.BOOL.optionalFieldOf("dispensable", true).forGetter(Equippable::dispensable), Codec.BOOL.optionalFieldOf("swappable", true).forGetter(Equippable::swappable), Codec.BOOL.optionalFieldOf("damage_on_hurt", true).forGetter(Equippable::damageOnHurt), Codec.BOOL.optionalFieldOf("equip_on_interact", false).forGetter(Equippable::equipOnInteract), Codec.BOOL.optionalFieldOf("can_be_sheared", false).forGetter(Equippable::canBeSheared), SoundEvent.CODEC.optionalFieldOf("shearing_sound", BuiltInRegistries.SOUND_EVENT.wrapAsHolder(SoundEvents.SHEARS_SNIP)).forGetter(Equippable::shearingSound)).apply(instance, Equippable::new));
        STREAM_CODEC = StreamCodec.composite((StreamCodec<? super RegistryFriendlyByteBuf, EquipmentSlot>)EquipmentSlot.STREAM_CODEC, Equippable::slot, (StreamCodec<? super RegistryFriendlyByteBuf, Holder<SoundEvent>>)SoundEvent.STREAM_CODEC, Equippable::equipSound, (StreamCodec<? super RegistryFriendlyByteBuf, Optional>)ResourceKey.streamCodec((ResourceKey<? extends Registry<Object>>)EquipmentAssets.ROOT_ID).apply(ByteBufCodecs::optional), Equippable::assetId, (StreamCodec<? super RegistryFriendlyByteBuf, Optional>)Identifier.STREAM_CODEC.apply(ByteBufCodecs::optional), Equippable::cameraOverlay, (StreamCodec<? super RegistryFriendlyByteBuf, Optional>)ByteBufCodecs.holderSet((ResourceKey<? extends Registry<Object>>)Registries.ENTITY_TYPE).apply(ByteBufCodecs::optional), Equippable::allowedEntities, (StreamCodec<? super RegistryFriendlyByteBuf, Boolean>)ByteBufCodecs.BOOL, Equippable::dispensable, (StreamCodec<? super RegistryFriendlyByteBuf, Boolean>)ByteBufCodecs.BOOL, Equippable::swappable, (StreamCodec<? super RegistryFriendlyByteBuf, Boolean>)ByteBufCodecs.BOOL, Equippable::damageOnHurt, (StreamCodec<? super RegistryFriendlyByteBuf, Boolean>)ByteBufCodecs.BOOL, Equippable::equipOnInteract, (StreamCodec<? super RegistryFriendlyByteBuf, Boolean>)ByteBufCodecs.BOOL, Equippable::canBeSheared, (StreamCodec<? super RegistryFriendlyByteBuf, Holder<SoundEvent>>)SoundEvent.STREAM_CODEC, Equippable::shearingSound, Equippable::new);
    }
    
    public static class Builder
    {
        private final EquipmentSlot slot;
        private Holder<SoundEvent> equipSound;
        private Optional<ResourceKey<EquipmentAsset>> assetId;
        private Optional<Identifier> cameraOverlay;
        private Optional<HolderSet<EntityType<?>>> allowedEntities;
        private boolean dispensable;
        private boolean swappable;
        private boolean damageOnHurt;
        private boolean equipOnInteract;
        private boolean canBeSheared;
        private Holder<SoundEvent> shearingSound;
        
        Builder(final EquipmentSlot slot) {
            this.equipSound = SoundEvents.ARMOR_EQUIP_GENERIC;
            this.assetId = Optional.empty();
            this.cameraOverlay = Optional.empty();
            this.allowedEntities = Optional.empty();
            this.dispensable = true;
            this.swappable = true;
            this.damageOnHurt = true;
            this.shearingSound = BuiltInRegistries.SOUND_EVENT.wrapAsHolder(SoundEvents.SHEARS_SNIP);
            this.slot = slot;
        }
        
        public Builder setEquipSound(final Holder<SoundEvent> equipSound) {
            this.equipSound = equipSound;
            return this;
        }
        
        public Builder setAsset(final ResourceKey<EquipmentAsset> asset) {
            this.assetId = Optional.of(asset);
            return this;
        }
        
        public Builder setCameraOverlay(final Identifier cameraOverlay) {
            this.cameraOverlay = Optional.of(cameraOverlay);
            return this;
        }
        
        public Builder setAllowedEntities(final EntityType<?>... allowedEntities) {
            return this.setAllowedEntities((HolderSet<EntityType<?>>)HolderSet.direct((Function<EntityType<?>, Holder<Object>>)EntityType::builtInRegistryHolder, allowedEntities));
        }
        
        public Builder setAllowedEntities(final HolderSet<EntityType<?>> allowedEntities) {
            this.allowedEntities = Optional.of(allowedEntities);
            return this;
        }
        
        public Builder setDispensable(final boolean dispensable) {
            this.dispensable = dispensable;
            return this;
        }
        
        public Builder setSwappable(final boolean swappable) {
            this.swappable = swappable;
            return this;
        }
        
        public Builder setDamageOnHurt(final boolean damageOnHurt) {
            this.damageOnHurt = damageOnHurt;
            return this;
        }
        
        public Builder setEquipOnInteract(final boolean equipOnInteract) {
            this.equipOnInteract = equipOnInteract;
            return this;
        }
        
        public Builder setCanBeSheared(final boolean canBeSheared) {
            this.canBeSheared = canBeSheared;
            return this;
        }
        
        public Builder setShearingSound(final Holder<SoundEvent> shearingSound) {
            this.shearingSound = shearingSound;
            return this;
        }
        
        public Equippable build() {
            return new Equippable(this.slot, this.equipSound, this.assetId, this.cameraOverlay, this.allowedEntities, this.dispensable, this.swappable, this.damageOnHurt, this.equipOnInteract, this.canBeSheared, this.shearingSound);
        }
    }
}
