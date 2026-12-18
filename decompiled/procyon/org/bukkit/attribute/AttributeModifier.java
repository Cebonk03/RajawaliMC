// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.attribute;

import org.bukkit.util.NumberConversions;
import java.util.Locale;
import java.util.Objects;
import java.util.HashMap;
import java.util.Map;
import java.nio.charset.StandardCharsets;
import com.google.common.base.Preconditions;
import org.jetbrains.annotations.Nullable;
import org.bukkit.inventory.EquipmentSlot;
import java.util.UUID;
import org.jetbrains.annotations.NotNull;
import org.bukkit.inventory.EquipmentSlotGroup;
import org.bukkit.NamespacedKey;
import java.util.regex.Pattern;
import org.bukkit.Keyed;
import org.bukkit.configuration.serialization.ConfigurationSerializable;

public class AttributeModifier implements ConfigurationSerializable, Keyed
{
    private static final Pattern UUID_PATTERN;
    private final NamespacedKey key;
    private final double amount;
    private final Operation operation;
    private final EquipmentSlotGroup slot;
    
    @Deprecated(since = "1.21", forRemoval = true)
    public AttributeModifier(@NotNull final String name, final double amount, @NotNull final Operation operation) {
        this(UUID.randomUUID(), name, amount, operation);
    }
    
    @Deprecated(since = "1.21", forRemoval = true)
    public AttributeModifier(@NotNull final UUID uuid, @NotNull final String name, final double amount, @NotNull final Operation operation) {
        this(uuid, name, amount, operation, (EquipmentSlot)null);
    }
    
    @Deprecated(since = "1.21", forRemoval = true)
    public AttributeModifier(@NotNull final UUID uuid, @NotNull final String name, final double amount, @NotNull final Operation operation, @Nullable final EquipmentSlot slot) {
        this(uuid, name, amount, operation, (slot == null) ? EquipmentSlotGroup.ANY : slot.getGroup());
    }
    
    @Deprecated(since = "1.21", forRemoval = true)
    public AttributeModifier(@NotNull final UUID uuid, @NotNull final String name, final double amount, @NotNull final Operation operation, @NotNull final EquipmentSlotGroup slot) {
        this(NamespacedKey.fromString(uuid.toString()), amount, operation, slot);
    }
    
    public AttributeModifier(@NotNull final NamespacedKey key, final double amount, @NotNull final Operation operation) {
        this(key, amount, operation, EquipmentSlotGroup.ANY);
    }
    
    public AttributeModifier(@NotNull final NamespacedKey key, final double amount, @NotNull final Operation operation, @NotNull final EquipmentSlotGroup slot) {
        Preconditions.checkArgument(key != null, (Object)"Key cannot be null");
        Preconditions.checkArgument(operation != null, (Object)"Operation cannot be null");
        Preconditions.checkArgument(slot != null, (Object)"EquipmentSlotGroup cannot be null");
        this.key = key;
        this.amount = amount;
        this.operation = operation;
        this.slot = slot;
    }
    
    @Deprecated(since = "1.21", forRemoval = true)
    @NotNull
    public UUID getUniqueId() {
        final NamespacedKey namespacedKey = this.getKey();
        if (namespacedKey.getNamespace().equals("minecraft")) {
            final String key = namespacedKey.getKey();
            if (key.length() == 36 && AttributeModifier.UUID_PATTERN.matcher(key).matches()) {
                return UUID.fromString(key);
            }
        }
        return UUID.nameUUIDFromBytes(namespacedKey.toString().getBytes(StandardCharsets.UTF_8));
    }
    
    @NotNull
    @Override
    public NamespacedKey getKey() {
        return this.key;
    }
    
    @NotNull
    public String getName() {
        return this.key.getKey();
    }
    
    public double getAmount() {
        return this.amount;
    }
    
    @NotNull
    public Operation getOperation() {
        return this.operation;
    }
    
    @Deprecated(since = "1.20.5")
    @Nullable
    public EquipmentSlot getSlot() {
        return (this.slot == EquipmentSlotGroup.ANY) ? null : this.slot.getExample();
    }
    
    @NotNull
    public EquipmentSlotGroup getSlotGroup() {
        return this.slot;
    }
    
    @NotNull
    @Override
    public Map<String, Object> serialize() {
        final Map<String, Object> data = new HashMap<String, Object>();
        data.put("key", this.key.toString());
        data.put("operation", this.operation.ordinal());
        data.put("amount", this.amount);
        if (this.slot != null && this.slot != EquipmentSlotGroup.ANY) {
            data.put("slot", this.slot.toString());
        }
        return data;
    }
    
    @Override
    public boolean equals(final Object other) {
        if (!(other instanceof AttributeModifier)) {
            return false;
        }
        final AttributeModifier mod = (AttributeModifier)other;
        final boolean slots = (this.slot != null) ? (this.slot == mod.slot) : (mod.slot == null);
        return this.key.equals(mod.key) && this.amount == mod.amount && this.operation == mod.operation && slots;
    }
    
    @Override
    public int hashCode() {
        int hash = 5;
        hash = 17 * hash + Objects.hashCode(this.key);
        hash = 17 * hash + (int)(Double.doubleToLongBits(this.amount) ^ Double.doubleToLongBits(this.amount) >>> 32);
        hash = 17 * hash + Objects.hashCode(this.operation);
        hash = 17 * hash + Objects.hashCode(this.slot);
        return hash;
    }
    
    @Override
    public String toString() {
        return "AttributeModifier{key=" + this.key.toString() + ", operation=" + this.operation.name() + ", amount=" + this.amount + ", slot=" + ((this.slot != null) ? this.slot.toString() : "");
    }
    
    @NotNull
    public static AttributeModifier deserialize(@NotNull final Map<String, Object> args) {
        NamespacedKey key;
        if (args.containsKey("uuid")) {
            key = NamespacedKey.fromString(args.get("uuid"));
        }
        else {
            key = NamespacedKey.fromString(args.get("key"));
        }
        if (args.containsKey("slot")) {
            EquipmentSlotGroup slotGroup = EquipmentSlotGroup.getByName(args.get("slot").toString().toLowerCase(Locale.ROOT));
            if (slotGroup == null) {
                slotGroup = EquipmentSlotGroup.ANY;
                final EquipmentSlot slot = EquipmentSlot.valueOf(args.get("slot").toString().toUpperCase(Locale.ROOT));
                if (slot != null) {
                    slotGroup = slot.getGroup();
                }
            }
            return new AttributeModifier(key, NumberConversions.toDouble(args.get("amount")), Operation.values()[NumberConversions.toInt(args.get("operation"))], slotGroup);
        }
        return new AttributeModifier(key, NumberConversions.toDouble(args.get("amount")), Operation.values()[NumberConversions.toInt(args.get("operation"))], EquipmentSlotGroup.ANY);
    }
    
    static {
        UUID_PATTERN = Pattern.compile("^[0-9a-f]{8}-[0-9a-f]{4}-[0-9a-f]{4}-[0-9a-f]{4}-[0-9a-f]{12}$");
    }
    
    public enum Operation
    {
        ADD_NUMBER, 
        ADD_SCALAR, 
        MULTIPLY_SCALAR_1;
    }
}
