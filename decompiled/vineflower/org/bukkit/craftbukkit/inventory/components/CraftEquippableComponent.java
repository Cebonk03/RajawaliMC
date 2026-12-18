package org.bukkit.craftbukkit.inventory.components;

import com.google.common.base.Preconditions;
import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderSet;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.equipment.EquipmentAssets;
import net.minecraft.world.item.equipment.Equippable;
import org.bukkit.NamespacedKey;
import org.bukkit.Registry;
import org.bukkit.Sound;
import org.bukkit.Tag;
import org.bukkit.configuration.serialization.SerializableAs;
import org.bukkit.craftbukkit.CraftEquipmentSlot;
import org.bukkit.craftbukkit.CraftSound;
import org.bukkit.craftbukkit.configuration.ConfigSerializationUtil;
import org.bukkit.craftbukkit.entity.CraftEntityType;
import org.bukkit.craftbukkit.inventory.SerializableMeta;
import org.bukkit.craftbukkit.tag.CraftEntityTag;
import org.bukkit.craftbukkit.util.CraftNamespacedKey;
import org.bukkit.inventory.meta.components.EquippableComponent;

@SerializableAs("Equippable")
public final class CraftEquippableComponent implements EquippableComponent {
   private Equippable handle;

   public CraftEquippableComponent(Equippable handle) {
      this.handle = handle;
   }

   public CraftEquippableComponent(CraftEquippableComponent craft) {
      this.handle = craft.handle;
   }

   public CraftEquippableComponent(Map<String, Object> map) {
      EquipmentSlot slot = CraftEquipmentSlot.getNMS(org.bukkit.inventory.EquipmentSlot.valueOf(SerializableMeta.getString(map, "slot", false)));
      Sound equipSound = null;
      String equipSoundKey = SerializableMeta.getString(map, "equip-sound", true);
      if (equipSoundKey != null) {
         equipSound = Registry.SOUNDS.get(NamespacedKey.fromString(equipSoundKey));
      }

      String model = SerializableMeta.getString(map, "model", true);
      String cameraOverlay = SerializableMeta.getString(map, "camera-overlay", true);
      HolderSet<EntityType<?>> allowedEntities = null;
      Object allowed = SerializableMeta.getObject(Object.class, map, "allowed-entities", true);
      if (allowed != null) {
         allowedEntities = ConfigSerializationUtil.getHolderSet(allowed, Registries.ENTITY_TYPE);
      }

      Boolean dispensable = SerializableMeta.getObject(Boolean.class, map, "dispensable", true);
      Boolean swappable = SerializableMeta.getObject(Boolean.class, map, "swappable", true);
      Boolean damageOnHurt = SerializableMeta.getObject(Boolean.class, map, "damage-on-hurt", true);
      Boolean equipOnInteract = SerializableMeta.getObject(Boolean.class, map, "equip-on-interact", true);
      this.handle = new Equippable(
         slot,
         equipSound != null ? CraftSound.bukkitToMinecraftHolder(equipSound) : SoundEvents.ARMOR_EQUIP_GENERIC,
         Optional.ofNullable(model).map(Identifier::parse).map(k -> ResourceKey.create(EquipmentAssets.ROOT_ID, k)),
         Optional.ofNullable(cameraOverlay).map(Identifier::parse),
         Optional.ofNullable(allowedEntities),
         dispensable != null ? dispensable : true,
         swappable != null ? swappable : true,
         damageOnHurt != null ? damageOnHurt : true,
         equipOnInteract != null ? equipOnInteract : false,
         false,
         BuiltInRegistries.SOUND_EVENT.wrapAsHolder(SoundEvents.SHEARS_SNIP)
      );
   }

   @Override
   public Map<String, Object> serialize() {
      Map<String, Object> result = new LinkedHashMap<>();
      result.put("slot", this.getSlot().name());
      result.put("equip-sound", Registry.SOUND_EVENT.getKeyOrThrow(this.getEquipSound()).toString());
      NamespacedKey model = this.getModel();
      if (model != null) {
         result.put("model", model.toString());
      }

      NamespacedKey cameraOverlay = this.getCameraOverlay();
      if (cameraOverlay != null) {
         result.put("camera-overlay", cameraOverlay.toString());
      }

      this.handle.allowedEntities().ifPresent(holders -> ConfigSerializationUtil.setHolderSet(result, "allowed-entities", (HolderSet<?>)holders));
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
   public org.bukkit.inventory.EquipmentSlot getSlot() {
      return CraftEquipmentSlot.getSlot(this.handle.slot());
   }

   @Override
   public void setSlot(org.bukkit.inventory.EquipmentSlot slot) {
      this.handle = new Equippable(
         CraftEquipmentSlot.getNMS(slot),
         this.handle.equipSound(),
         this.handle.assetId(),
         this.handle.cameraOverlay(),
         this.handle.allowedEntities(),
         this.handle.dispensable(),
         this.handle.swappable(),
         this.handle.damageOnHurt(),
         this.handle.equipOnInteract(),
         this.handle.canBeSheared(),
         this.handle.shearingSound()
      );
   }

   @Override
   public Sound getEquipSound() {
      return CraftSound.minecraftToBukkit(this.handle.equipSound().value());
   }

   @Override
   public void setEquipSound(Sound sound) {
      this.handle = new Equippable(
         this.handle.slot(),
         sound != null ? CraftSound.bukkitToMinecraftHolder(sound) : SoundEvents.ARMOR_EQUIP_GENERIC,
         this.handle.assetId(),
         this.handle.cameraOverlay(),
         this.handle.allowedEntities(),
         this.handle.dispensable(),
         this.handle.swappable(),
         this.handle.damageOnHurt(),
         this.handle.equipOnInteract(),
         this.handle.canBeSheared(),
         this.handle.shearingSound()
      );
   }

   @Override
   public NamespacedKey getModel() {
      return this.handle.assetId().map(a -> CraftNamespacedKey.fromMinecraft(a.identifier())).orElse(null);
   }

   @Override
   public void setModel(NamespacedKey key) {
      this.handle = new Equippable(
         this.handle.slot(),
         this.handle.equipSound(),
         Optional.ofNullable(key).map(CraftNamespacedKey::toMinecraft).map(k -> ResourceKey.create(EquipmentAssets.ROOT_ID, k)),
         this.handle.cameraOverlay(),
         this.handle.allowedEntities(),
         this.handle.dispensable(),
         this.handle.swappable(),
         this.handle.damageOnHurt(),
         this.handle.equipOnInteract(),
         this.handle.canBeSheared(),
         this.handle.shearingSound()
      );
   }

   @Override
   public NamespacedKey getCameraOverlay() {
      return this.handle.cameraOverlay().map(CraftNamespacedKey::fromMinecraft).orElse(null);
   }

   @Override
   public void setCameraOverlay(NamespacedKey key) {
      this.handle = new Equippable(
         this.handle.slot(),
         this.handle.equipSound(),
         this.handle.assetId(),
         Optional.ofNullable(key).map(CraftNamespacedKey::toMinecraft),
         this.handle.allowedEntities(),
         this.handle.dispensable(),
         this.handle.swappable(),
         this.handle.damageOnHurt(),
         this.handle.equipOnInteract(),
         this.handle.canBeSheared(),
         this.handle.shearingSound()
      );
   }

   @Override
   public Collection<org.bukkit.entity.EntityType> getAllowedEntities() {
      return this.handle
         .allowedEntities()
         .map(HolderSet::stream)
         .map(stream -> stream.map(Holder::value).map(CraftEntityType::minecraftToBukkit).collect(Collectors.toList()))
         .orElse(null);
   }

   @Override
   public void setAllowedEntities(org.bukkit.entity.EntityType entities) {
      this.handle = new Equippable(
         this.handle.slot(),
         this.handle.equipSound(),
         this.handle.assetId(),
         this.handle.cameraOverlay(),
         entities != null ? Optional.of(HolderSet.direct(CraftEntityType.bukkitToMinecraftHolder(entities))) : Optional.empty(),
         this.handle.dispensable(),
         this.handle.swappable(),
         this.handle.damageOnHurt(),
         this.handle.equipOnInteract(),
         this.handle.canBeSheared(),
         this.handle.shearingSound()
      );
   }

   @Override
   public void setAllowedEntities(Collection<org.bukkit.entity.EntityType> entities) {
      this.handle = new Equippable(
         this.handle.slot(),
         this.handle.equipSound(),
         this.handle.assetId(),
         this.handle.cameraOverlay(),
         entities != null
            ? Optional.of(HolderSet.direct(entities.stream().map(CraftEntityType::bukkitToMinecraftHolder).collect(Collectors.toList())))
            : Optional.empty(),
         this.handle.dispensable(),
         this.handle.swappable(),
         this.handle.damageOnHurt(),
         this.handle.equipOnInteract(),
         this.handle.canBeSheared(),
         this.handle.shearingSound()
      );
   }

   @Override
   public void setAllowedEntities(Tag<org.bukkit.entity.EntityType> tag) {
      Preconditions.checkArgument(tag == null || tag instanceof CraftEntityTag, "tag must be an entity tag");
      this.handle = new Equippable(
         this.handle.slot(),
         this.handle.equipSound(),
         this.handle.assetId(),
         this.handle.cameraOverlay(),
         tag != null ? Optional.of(((CraftEntityTag)tag).getHandle()) : Optional.empty(),
         this.handle.dispensable(),
         this.handle.swappable(),
         this.handle.damageOnHurt(),
         this.handle.equipOnInteract(),
         this.handle.canBeSheared(),
         this.handle.shearingSound()
      );
   }

   @Override
   public boolean isDispensable() {
      return this.handle.dispensable();
   }

   @Override
   public void setDispensable(boolean dispensable) {
      this.handle = new Equippable(
         this.handle.slot(),
         this.handle.equipSound(),
         this.handle.assetId(),
         this.handle.cameraOverlay(),
         this.handle.allowedEntities(),
         dispensable,
         this.handle.swappable(),
         this.handle.damageOnHurt(),
         this.handle.equipOnInteract(),
         this.handle.canBeSheared(),
         this.handle.shearingSound()
      );
   }

   @Override
   public boolean isSwappable() {
      return this.handle.swappable();
   }

   @Override
   public void setSwappable(boolean swappable) {
      this.handle = new Equippable(
         this.handle.slot(),
         this.handle.equipSound(),
         this.handle.assetId(),
         this.handle.cameraOverlay(),
         this.handle.allowedEntities(),
         this.handle.dispensable(),
         swappable,
         this.handle.damageOnHurt(),
         this.handle.equipOnInteract(),
         this.handle.canBeSheared(),
         this.handle.shearingSound()
      );
   }

   @Override
   public boolean isDamageOnHurt() {
      return this.handle.damageOnHurt();
   }

   @Override
   public void setDamageOnHurt(boolean damage) {
      this.handle = new Equippable(
         this.handle.slot(),
         this.handle.equipSound(),
         this.handle.assetId(),
         this.handle.cameraOverlay(),
         this.handle.allowedEntities(),
         this.handle.dispensable(),
         this.handle.swappable(),
         damage,
         this.handle.equipOnInteract(),
         this.handle.canBeSheared(),
         this.handle.shearingSound()
      );
   }

   @Override
   public boolean isEquipOnInteract() {
      return this.handle.equipOnInteract();
   }

   @Override
   public void setEquipOnInteract(boolean equip) {
      this.handle = new Equippable(
         this.handle.slot(),
         this.handle.equipSound(),
         this.handle.assetId(),
         this.handle.cameraOverlay(),
         this.handle.allowedEntities(),
         this.handle.dispensable(),
         this.handle.swappable(),
         this.handle.damageOnHurt(),
         equip,
         this.handle.canBeSheared(),
         this.handle.shearingSound()
      );
   }

   @Override
   public int hashCode() {
      int hash = 7;
      return 19 * hash + this.handle.hashCode();
   }

   @Override
   public boolean equals(Object obj) {
      if (this == obj) {
         return true;
      } else if (obj != null && this.getClass() == obj.getClass()) {
         CraftEquippableComponent other = (CraftEquippableComponent)obj;
         return this.handle.equals(other.handle);
      } else {
         return false;
      }
   }

   @Override
   public String toString() {
      return "CraftEquippableComponent{component" + this.handle + "}";
   }
}
