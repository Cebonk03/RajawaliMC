// 
// Decompiled by Procyon v0.6.0
// 

package io.papermc.paper.datacomponent.item;

import org.bukkit.Keyed;
import io.papermc.paper.registry.data.util.Conversions;
import net.minecraft.core.registries.Registries;
import net.minecraft.core.Registry;
import net.minecraft.world.item.equipment.EquipmentAssets;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.sounds.SoundEvents;
import java.util.Optional;
import net.minecraft.core.Holder;
import io.papermc.paper.datacomponent.DataComponentBuilder;
import net.minecraft.core.HolderSet;
import io.papermc.paper.registry.set.PaperRegistrySets;
import io.papermc.paper.registry.RegistryKey;
import org.bukkit.entity.EntityType;
import io.papermc.paper.registry.set.RegistryKeySet;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.equipment.EquipmentAsset;
import net.minecraft.resources.ResourceKey;
import java.util.function.Function;
import io.papermc.paper.adventure.PaperAdventure;
import net.minecraft.sounds.SoundEvent;
import net.kyori.adventure.key.Key;
import org.bukkit.craftbukkit.CraftEquipmentSlot;
import org.bukkit.inventory.EquipmentSlot;
import org.bukkit.craftbukkit.util.Handleable;

record PaperEquippable(net.minecraft.world.item.equipment.Equippable impl) implements Equippable, Handleable<net.minecraft.world.item.equipment.Equippable> {
    @Override
    public net.minecraft.world.item.equipment.Equippable getHandle() {
        return this.impl;
    }
    
    @Override
    public EquipmentSlot slot() {
        return CraftEquipmentSlot.getSlot(this.impl.slot());
    }
    
    @Override
    public Key equipSound() {
        return PaperAdventure.asAdventure(this.impl.equipSound().value().location());
    }
    
    @Override
    public Key assetId() {
        return this.impl.assetId().map((Function<? super ResourceKey<EquipmentAsset>, ? extends Key>)PaperAdventure::asAdventureKey).orElse(null);
    }
    
    @Override
    public Key cameraOverlay() {
        return this.impl.cameraOverlay().map((Function<? super Identifier, ? extends Key>)PaperAdventure::asAdventure).orElse(null);
    }
    
    @Override
    public RegistryKeySet<EntityType> allowedEntities() {
        return this.impl.allowedEntities().map(set -> PaperRegistrySets.convertToApi(RegistryKey.ENTITY_TYPE, (HolderSet<Object>)set)).orElse(null);
    }
    
    @Override
    public boolean dispensable() {
        return this.impl.dispensable();
    }
    
    @Override
    public boolean swappable() {
        return this.impl.swappable();
    }
    
    @Override
    public boolean damageOnHurt() {
        return this.impl.damageOnHurt();
    }
    
    @Override
    public boolean equipOnInteract() {
        return this.impl.equipOnInteract();
    }
    
    @Override
    public boolean canBeSheared() {
        return this.impl.canBeSheared();
    }
    
    @Override
    public Key shearSound() {
        return PaperAdventure.asAdventure(this.impl.shearingSound().value().location());
    }
    
    @Override
    public Builder toBuilder() {
        return new BuilderImpl(this.slot()).equipSound(this.equipSound()).assetId(this.assetId()).cameraOverlay(this.cameraOverlay()).allowedEntities(this.allowedEntities()).dispensable(this.dispensable()).swappable(this.swappable()).damageOnHurt(this.damageOnHurt()).equipOnInteract(this.equipOnInteract()).shearSound(this.shearSound()).canBeSheared(this.canBeSheared());
    }
    
    static final class BuilderImpl implements Builder
    {
        private final net.minecraft.world.entity.EquipmentSlot equipmentSlot;
        private Holder<SoundEvent> equipSound;
        private Optional<ResourceKey<EquipmentAsset>> assetId;
        private Optional<Identifier> cameraOverlay;
        private Optional<HolderSet<net.minecraft.world.entity.EntityType<?>>> allowedEntities;
        private boolean dispensable;
        private boolean swappable;
        private boolean damageOnHurt;
        private boolean equipOnInteract;
        private boolean canBeSheared;
        private Holder<SoundEvent> shearSound;
        
        BuilderImpl(final EquipmentSlot equipmentSlot) {
            this.equipSound = SoundEvents.ARMOR_EQUIP_GENERIC;
            this.assetId = Optional.empty();
            this.cameraOverlay = Optional.empty();
            this.allowedEntities = Optional.empty();
            this.dispensable = true;
            this.swappable = true;
            this.damageOnHurt = true;
            this.canBeSheared = false;
            this.shearSound = BuiltInRegistries.SOUND_EVENT.wrapAsHolder(SoundEvents.SHEARS_SNIP);
            this.equipmentSlot = CraftEquipmentSlot.getNMS(equipmentSlot);
        }
        
        @Override
        public Builder equipSound(final Key sound) {
            this.equipSound = PaperAdventure.resolveSound(sound);
            return this;
        }
        
        @Override
        public Builder assetId(final Key assetId) {
            this.assetId = Optional.ofNullable(assetId).map(key -> PaperAdventure.asVanilla((ResourceKey<? extends Registry<Object>>)EquipmentAssets.ROOT_ID, key));
            return this;
        }
        
        @Override
        public Builder cameraOverlay(final Key cameraOverlay) {
            this.cameraOverlay = Optional.ofNullable(cameraOverlay).map((Function<? super Key, ? extends Identifier>)PaperAdventure::asVanilla);
            return this;
        }
        
        @Override
        public Builder allowedEntities(final RegistryKeySet<EntityType> allowedEntities) {
            this.allowedEntities = Optional.ofNullable(allowedEntities).map(set -> PaperRegistrySets.convertToNms((ResourceKey<? extends Registry<Object>>)Registries.ENTITY_TYPE, Conversions.global().lookup(), (RegistryKeySet<Keyed>)set));
            return this;
        }
        
        @Override
        public Builder dispensable(final boolean dispensable) {
            this.dispensable = dispensable;
            return this;
        }
        
        @Override
        public Builder swappable(final boolean swappable) {
            this.swappable = swappable;
            return this;
        }
        
        @Override
        public Builder damageOnHurt(final boolean damageOnHurt) {
            this.damageOnHurt = damageOnHurt;
            return this;
        }
        
        @Override
        public Builder equipOnInteract(final boolean equipOnInteract) {
            this.equipOnInteract = equipOnInteract;
            return this;
        }
        
        @Override
        public Builder canBeSheared(final boolean canBeSheared) {
            this.canBeSheared = canBeSheared;
            return this;
        }
        
        @Override
        public Builder shearSound(final Key shearSound) {
            this.shearSound = PaperAdventure.resolveSound(shearSound);
            return this;
        }
        
        @Override
        public Equippable build() {
            return new PaperEquippable(new net.minecraft.world.item.equipment.Equippable(this.equipmentSlot, this.equipSound, this.assetId, this.cameraOverlay, this.allowedEntities, this.dispensable, this.swappable, this.damageOnHurt, this.equipOnInteract, this.canBeSheared, this.shearSound));
        }
    }
}
