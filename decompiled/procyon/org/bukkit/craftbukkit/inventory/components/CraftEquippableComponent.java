// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.craftbukkit.inventory.components;

import org.bukkit.craftbukkit.tag.CraftTag;
import java.util.stream.Stream;
import com.google.common.base.Preconditions;
import org.bukkit.craftbukkit.tag.CraftEntityTag;
import org.bukkit.Tag;
import java.util.stream.Collector;
import java.util.stream.Collectors;
import org.bukkit.craftbukkit.entity.CraftEntityType;
import net.minecraft.core.Holder;
import java.util.List;
import java.util.Collection;
import org.bukkit.craftbukkit.util.CraftNamespacedKey;
import net.minecraft.sounds.SoundEvent;
import java.util.LinkedHashMap;
import net.minecraft.world.entity.EntityType;
import net.minecraft.core.HolderSet;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.equipment.EquipmentAssets;
import java.util.function.Function;
import net.minecraft.resources.Identifier;
import java.util.Optional;
import net.minecraft.sounds.SoundEvents;
import org.bukkit.craftbukkit.CraftSound;
import org.bukkit.craftbukkit.configuration.ConfigSerializationUtil;
import net.minecraft.core.registries.Registries;
import org.bukkit.NamespacedKey;
import org.bukkit.Registry;
import org.bukkit.Sound;
import org.bukkit.craftbukkit.CraftEquipmentSlot;
import org.bukkit.inventory.EquipmentSlot;
import org.bukkit.craftbukkit.inventory.SerializableMeta;
import java.util.Map;
import net.minecraft.world.item.equipment.Equippable;
import org.bukkit.configuration.serialization.SerializableAs;
import org.bukkit.inventory.meta.components.EquippableComponent;

@SerializableAs("Equippable")
public final class CraftEquippableComponent implements EquippableComponent
{
    private Equippable handle;
    
    public CraftEquippableComponent(final Equippable handle) {
        this.handle = handle;
    }
    
    public CraftEquippableComponent(final CraftEquippableComponent craft) {
        this.handle = craft.handle;
    }
    
    public CraftEquippableComponent(final Map<String, Object> map) {
        final net.minecraft.world.entity.EquipmentSlot slot = CraftEquipmentSlot.getNMS(EquipmentSlot.valueOf(SerializableMeta.getString(map, "slot", false)));
        Sound equipSound = null;
        final String equipSoundKey = SerializableMeta.getString(map, "equip-sound", true);
        if (equipSoundKey != null) {
            equipSound = Registry.SOUNDS.get(NamespacedKey.fromString(equipSoundKey));
        }
        final String model = SerializableMeta.getString(map, "model", true);
        final String cameraOverlay = SerializableMeta.getString(map, "camera-overlay", true);
        HolderSet<EntityType<?>> allowedEntities = null;
        final Object allowed = SerializableMeta.getObject(Object.class, map, "allowed-entities", true);
        if (allowed != null) {
            allowedEntities = ConfigSerializationUtil.getHolderSet(allowed, Registries.ENTITY_TYPE);
        }
        final Boolean dispensable = SerializableMeta.getObject(Boolean.class, map, "dispensable", true);
        final Boolean swappable = SerializableMeta.getObject(Boolean.class, map, "swappable", true);
        final Boolean damageOnHurt = SerializableMeta.getObject(Boolean.class, map, "damage-on-hurt", true);
        final Boolean equipOnInteract = SerializableMeta.getObject(Boolean.class, map, "equip-on-interact", true);
        this.handle = new Equippable(slot, (equipSound != null) ? CraftSound.bukkitToMinecraftHolder(equipSound) : SoundEvents.ARMOR_EQUIP_GENERIC, Optional.ofNullable(model).map((Function<? super String, ?>)Identifier::parse).map(k -> ResourceKey.create((ResourceKey<? extends net.minecraft.core.Registry<Object>>)EquipmentAssets.ROOT_ID, k)), Optional.ofNullable(cameraOverlay).map((Function<? super String, ? extends Identifier>)Identifier::parse), Optional.ofNullable(allowedEntities), dispensable == null || dispensable, swappable == null || swappable, damageOnHurt == null || damageOnHurt, equipOnInteract != null && equipOnInteract, false, BuiltInRegistries.SOUND_EVENT.wrapAsHolder(SoundEvents.SHEARS_SNIP));
    }
    
    @Override
    public Map<String, Object> serialize() {
        final Map<String, Object> result = new LinkedHashMap<String, Object>();
        result.put("slot", this.getSlot().name());
        result.put("equip-sound", Registry.SOUND_EVENT.getKeyOrThrow(this.getEquipSound()).toString());
        final NamespacedKey model = this.getModel();
        if (model != null) {
            result.put("model", model.toString());
        }
        final NamespacedKey cameraOverlay = this.getCameraOverlay();
        if (cameraOverlay != null) {
            result.put("camera-overlay", cameraOverlay.toString());
        }
        this.handle.allowedEntities().ifPresent(holders -> ConfigSerializationUtil.setHolderSet(result, "allowed-entities", holders));
        result.put("dispensable", this.isDispensable());
        result.put("swappable", this.isSwappable());
        result.put("damage-on-hurt", this.isDamageOnHurt());
        result.put("equip-on-interact", this.isEquipOnInteract());
        return result;
    }
    
    public Equippable getHandle() {
        return this.handle;
    }
    
    @Override
    public EquipmentSlot getSlot() {
        return CraftEquipmentSlot.getSlot(this.handle.slot());
    }
    
    @Override
    public void setSlot(final EquipmentSlot slot) {
        this.handle = new Equippable(CraftEquipmentSlot.getNMS(slot), this.handle.equipSound(), this.handle.assetId(), this.handle.cameraOverlay(), this.handle.allowedEntities(), this.handle.dispensable(), this.handle.swappable(), this.handle.damageOnHurt(), this.handle.equipOnInteract(), this.handle.canBeSheared(), this.handle.shearingSound());
    }
    
    @Override
    public Sound getEquipSound() {
        return CraftSound.minecraftToBukkit(this.handle.equipSound().value());
    }
    
    @Override
    public void setEquipSound(final Sound sound) {
        this.handle = new Equippable(this.handle.slot(), (sound != null) ? CraftSound.bukkitToMinecraftHolder(sound) : SoundEvents.ARMOR_EQUIP_GENERIC, this.handle.assetId(), this.handle.cameraOverlay(), this.handle.allowedEntities(), this.handle.dispensable(), this.handle.swappable(), this.handle.damageOnHurt(), this.handle.equipOnInteract(), this.handle.canBeSheared(), this.handle.shearingSound());
    }
    
    @Override
    public NamespacedKey getModel() {
        return this.handle.assetId().map(a -> CraftNamespacedKey.fromMinecraft(a.identifier())).orElse(null);
    }
    
    @Override
    public void setModel(final NamespacedKey key) {
        this.handle = new Equippable(this.handle.slot(), this.handle.equipSound(), Optional.ofNullable(key).map((Function<? super NamespacedKey, ?>)CraftNamespacedKey::toMinecraft).map(k -> ResourceKey.create((ResourceKey<? extends net.minecraft.core.Registry<Object>>)EquipmentAssets.ROOT_ID, k)), this.handle.cameraOverlay(), this.handle.allowedEntities(), this.handle.dispensable(), this.handle.swappable(), this.handle.damageOnHurt(), this.handle.equipOnInteract(), this.handle.canBeSheared(), this.handle.shearingSound());
    }
    
    @Override
    public NamespacedKey getCameraOverlay() {
        return this.handle.cameraOverlay().map((Function<? super Identifier, ? extends NamespacedKey>)CraftNamespacedKey::fromMinecraft).orElse(null);
    }
    
    @Override
    public void setCameraOverlay(final NamespacedKey key) {
        this.handle = new Equippable(this.handle.slot(), this.handle.equipSound(), this.handle.assetId(), Optional.ofNullable(key).map((Function<? super NamespacedKey, ? extends Identifier>)CraftNamespacedKey::toMinecraft), this.handle.allowedEntities(), this.handle.dispensable(), this.handle.swappable(), this.handle.damageOnHurt(), this.handle.equipOnInteract(), this.handle.canBeSheared(), this.handle.shearingSound());
    }
    
    @Override
    public Collection<org.bukkit.entity.EntityType> getAllowedEntities() {
        return this.handle.allowedEntities().map((Function<? super HolderSet<EntityType<?>>, ?>)HolderSet::stream).map(stream -> stream.map(Holder::value).map((Function<? super Object, ?>)CraftEntityType::minecraftToBukkit).collect((Collector<? super Object, ?, List<Object>>)Collectors.toList())).orElse(null);
    }
    
    @Override
    public void setAllowedEntities(final org.bukkit.entity.EntityType entities) {
        this.handle = new Equippable(this.handle.slot(), this.handle.equipSound(), this.handle.assetId(), this.handle.cameraOverlay(), (Optional<HolderSet<EntityType<?>>>)((entities != null) ? Optional.of(HolderSet.direct(CraftEntityType.bukkitToMinecraftHolder(entities))) : Optional.empty()), this.handle.dispensable(), this.handle.swappable(), this.handle.damageOnHurt(), this.handle.equipOnInteract(), this.handle.canBeSheared(), this.handle.shearingSound());
    }
    
    @Override
    public void setAllowedEntities(final Collection<org.bukkit.entity.EntityType> entities) {
        this.handle = new Equippable(this.handle.slot(), this.handle.equipSound(), this.handle.assetId(), this.handle.cameraOverlay(), (Optional<HolderSet<EntityType<?>>>)((entities != null) ? Optional.of(HolderSet.direct((List<? extends Holder<Object>>)entities.stream().map((Function<? super org.bukkit.entity.EntityType, ?>)CraftEntityType::bukkitToMinecraftHolder).collect((Collector<? super Object, ?, List<? extends Holder<T>>>)Collectors.toList()))) : Optional.empty()), this.handle.dispensable(), this.handle.swappable(), this.handle.damageOnHurt(), this.handle.equipOnInteract(), this.handle.canBeSheared(), this.handle.shearingSound());
    }
    
    @Override
    public void setAllowedEntities(final Tag<org.bukkit.entity.EntityType> tag) {
        Preconditions.checkArgument(tag == null || tag instanceof CraftEntityTag, (Object)"tag must be an entity tag");
        this.handle = new Equippable(this.handle.slot(), this.handle.equipSound(), this.handle.assetId(), this.handle.cameraOverlay(), (Optional<HolderSet<EntityType<?>>>)((tag != null) ? Optional.of(((CraftTag<EntityType<?>, B>)tag).getHandle()) : Optional.empty()), this.handle.dispensable(), this.handle.swappable(), this.handle.damageOnHurt(), this.handle.equipOnInteract(), this.handle.canBeSheared(), this.handle.shearingSound());
    }
    
    @Override
    public boolean isDispensable() {
        return this.handle.dispensable();
    }
    
    @Override
    public void setDispensable(final boolean dispensable) {
        this.handle = new Equippable(this.handle.slot(), this.handle.equipSound(), this.handle.assetId(), this.handle.cameraOverlay(), this.handle.allowedEntities(), dispensable, this.handle.swappable(), this.handle.damageOnHurt(), this.handle.equipOnInteract(), this.handle.canBeSheared(), this.handle.shearingSound());
    }
    
    @Override
    public boolean isSwappable() {
        return this.handle.swappable();
    }
    
    @Override
    public void setSwappable(final boolean swappable) {
        this.handle = new Equippable(this.handle.slot(), this.handle.equipSound(), this.handle.assetId(), this.handle.cameraOverlay(), this.handle.allowedEntities(), this.handle.dispensable(), swappable, this.handle.damageOnHurt(), this.handle.equipOnInteract(), this.handle.canBeSheared(), this.handle.shearingSound());
    }
    
    @Override
    public boolean isDamageOnHurt() {
        return this.handle.damageOnHurt();
    }
    
    @Override
    public void setDamageOnHurt(final boolean damage) {
        this.handle = new Equippable(this.handle.slot(), this.handle.equipSound(), this.handle.assetId(), this.handle.cameraOverlay(), this.handle.allowedEntities(), this.handle.dispensable(), this.handle.swappable(), damage, this.handle.equipOnInteract(), this.handle.canBeSheared(), this.handle.shearingSound());
    }
    
    @Override
    public boolean isEquipOnInteract() {
        return this.handle.equipOnInteract();
    }
    
    @Override
    public void setEquipOnInteract(final boolean equip) {
        this.handle = new Equippable(this.handle.slot(), this.handle.equipSound(), this.handle.assetId(), this.handle.cameraOverlay(), this.handle.allowedEntities(), this.handle.dispensable(), this.handle.swappable(), this.handle.damageOnHurt(), equip, this.handle.canBeSheared(), this.handle.shearingSound());
    }
    
    @Override
    public int hashCode() {
        int hash = 7;
        hash = 19 * hash + this.handle.hashCode();
        return hash;
    }
    
    @Override
    public boolean equals(final Object obj) {
        if (this == obj) {
            return true;
        }
        if (obj == null || this.getClass() != obj.getClass()) {
            return false;
        }
        final CraftEquippableComponent other = (CraftEquippableComponent)obj;
        return this.handle.equals(other.handle);
    }
    
    @Override
    public String toString() {
        return "CraftEquippableComponent{component" + String.valueOf(this.handle);
    }
}
