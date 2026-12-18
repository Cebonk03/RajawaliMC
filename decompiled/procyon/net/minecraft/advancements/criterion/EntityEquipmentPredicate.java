// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.advancements.criterion;

import com.mojang.datafixers.util.Function7;
import com.mojang.datafixers.kinds.Applicative;
import com.mojang.datafixers.kinds.App;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Entity;
import net.minecraft.core.component.DataComponentExactPredicate;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.world.entity.raid.Raid;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.block.entity.BannerPattern;
import net.minecraft.world.item.Item;
import net.minecraft.core.HolderGetter;
import com.mojang.serialization.Codec;
import java.util.Optional;

record EntityEquipmentPredicate(Optional<ItemPredicate> head, Optional<ItemPredicate> chest, Optional<ItemPredicate> legs, Optional<ItemPredicate> feet, Optional<ItemPredicate> body, Optional<ItemPredicate> mainhand, Optional<ItemPredicate> offhand) {
    public static final Codec<EntityEquipmentPredicate> CODEC;
    
    public static EntityEquipmentPredicate captainPredicate(final HolderGetter<Item> itemRegistry, final HolderGetter<BannerPattern> patternRegistry) {
        return Builder.equipment().head(ItemPredicate.Builder.item().of(itemRegistry, Items.WHITE_BANNER).withComponents(DataComponentMatchers.Builder.components().exact(DataComponentExactPredicate.someOf(Raid.getOminousBannerInstance(patternRegistry).getComponents(), DataComponents.BANNER_PATTERNS, DataComponents.ITEM_NAME)).build())).build();
    }
    
    public boolean matches(final Entity entity) {
        if (entity instanceof final LivingEntity livingEntity) {
            if ((!this.head.isPresent() || this.head.get().test(livingEntity.getItemBySlot(EquipmentSlot.HEAD))) && (!this.chest.isPresent() || this.chest.get().test(livingEntity.getItemBySlot(EquipmentSlot.CHEST))) && (!this.legs.isPresent() || this.legs.get().test(livingEntity.getItemBySlot(EquipmentSlot.LEGS))) && (!this.feet.isPresent() || this.feet.get().test(livingEntity.getItemBySlot(EquipmentSlot.FEET))) && (!this.body.isPresent() || this.body.get().test(livingEntity.getItemBySlot(EquipmentSlot.BODY))) && (!this.mainhand.isPresent() || this.mainhand.get().test(livingEntity.getItemBySlot(EquipmentSlot.MAINHAND))) && (!this.offhand.isPresent() || this.offhand.get().test(livingEntity.getItemBySlot(EquipmentSlot.OFFHAND)))) {
                return true;
            }
        }
        return false;
    }
    
    static {
        CODEC = RecordCodecBuilder.create(instance -> instance.group(ItemPredicate.CODEC.optionalFieldOf("head").forGetter(EntityEquipmentPredicate::head), ItemPredicate.CODEC.optionalFieldOf("chest").forGetter(EntityEquipmentPredicate::chest), ItemPredicate.CODEC.optionalFieldOf("legs").forGetter(EntityEquipmentPredicate::legs), ItemPredicate.CODEC.optionalFieldOf("feet").forGetter(EntityEquipmentPredicate::feet), ItemPredicate.CODEC.optionalFieldOf("body").forGetter(EntityEquipmentPredicate::body), ItemPredicate.CODEC.optionalFieldOf("mainhand").forGetter(EntityEquipmentPredicate::mainhand), ItemPredicate.CODEC.optionalFieldOf("offhand").forGetter(EntityEquipmentPredicate::offhand)).apply(instance, EntityEquipmentPredicate::new));
    }
    
    public static class Builder
    {
        private Optional<ItemPredicate> head;
        private Optional<ItemPredicate> chest;
        private Optional<ItemPredicate> legs;
        private Optional<ItemPredicate> feet;
        private Optional<ItemPredicate> body;
        private Optional<ItemPredicate> mainhand;
        private Optional<ItemPredicate> offhand;
        
        public Builder() {
            this.head = Optional.empty();
            this.chest = Optional.empty();
            this.legs = Optional.empty();
            this.feet = Optional.empty();
            this.body = Optional.empty();
            this.mainhand = Optional.empty();
            this.offhand = Optional.empty();
        }
        
        public static Builder equipment() {
            return new Builder();
        }
        
        public Builder head(final ItemPredicate.Builder head) {
            this.head = Optional.of(head.build());
            return this;
        }
        
        public Builder chest(final ItemPredicate.Builder chest) {
            this.chest = Optional.of(chest.build());
            return this;
        }
        
        public Builder legs(final ItemPredicate.Builder legs) {
            this.legs = Optional.of(legs.build());
            return this;
        }
        
        public Builder feet(final ItemPredicate.Builder feet) {
            this.feet = Optional.of(feet.build());
            return this;
        }
        
        public Builder body(final ItemPredicate.Builder body) {
            this.body = Optional.of(body.build());
            return this;
        }
        
        public Builder mainhand(final ItemPredicate.Builder mainhand) {
            this.mainhand = Optional.of(mainhand.build());
            return this;
        }
        
        public Builder offhand(final ItemPredicate.Builder offhand) {
            this.offhand = Optional.of(offhand.build());
            return this;
        }
        
        public EntityEquipmentPredicate build() {
            return new EntityEquipmentPredicate(this.head, this.chest, this.legs, this.feet, this.body, this.mainhand, this.offhand);
        }
    }
}
