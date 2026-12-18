// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.craftbukkit.legacy;

import com.google.common.base.Preconditions;
import it.unimi.dsi.fastutil.ints.Int2ObjectLinkedOpenHashMap;
import org.bukkit.block.data.BlockData;
import org.bukkit.Particle;
import org.bukkit.block.BlockState;
import org.bukkit.craftbukkit.block.CraftBlock;
import org.bukkit.block.Block;
import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.material.MaterialData;
import org.bukkit.inventory.ItemStack;
import org.bukkit.Material;
import it.unimi.dsi.fastutil.ints.Int2ObjectMap;

@Deprecated
public final class CraftEvil
{
    private static final Int2ObjectMap<Material> byId;
    
    private CraftEvil() {
    }
    
    public static void setDurability(final ItemStack itemStack, final short durability) {
        itemStack.setDurability(durability);
        final MaterialData materialData = CraftLegacy.toLegacyData(itemStack.getType(), true);
        if (materialData.getItemType().getMaxDurability() <= 0) {
            itemStack.setType(CraftLegacy.fromLegacy(new MaterialData(materialData.getItemType(), (byte)itemStack.getDurability()), true));
        }
    }
    
    public static int getBlockTypeIdAt(final World world, final int x, final int y, final int z) {
        return getId(world.getBlockAt(x, y, z).getType());
    }
    
    public static int getBlockTypeIdAt(final World world, final Location location) {
        return getId(world.getBlockAt(location).getType());
    }
    
    public static int getTypeId(final Block block) {
        return getId(block.getType());
    }
    
    public static boolean setTypeId(final Block block, final int type) {
        block.setType(getMaterial(type));
        return true;
    }
    
    public static boolean setTypeId(final Block block, final int type, final boolean applyPhysics) {
        block.setType(getMaterial(type), applyPhysics);
        return true;
    }
    
    public static boolean setTypeIdAndData(final Block block, final int type, final byte data, final boolean applyPhysics) {
        block.setType(getMaterial(type), applyPhysics);
        setData(block, data);
        return true;
    }
    
    public static void setData(final Block block, final byte data) {
        ((CraftBlock)block).setData(data);
    }
    
    public static void setData(final Block block, final byte data, final boolean applyPhysics) {
        ((CraftBlock)block).setData(data, applyPhysics);
    }
    
    public static int getTypeId(final BlockState state) {
        return getId(state.getType());
    }
    
    public static boolean setTypeId(final BlockState state, final int type) {
        state.setType(getMaterial(type));
        return true;
    }
    
    public static int getTypeId(final ItemStack stack) {
        return getId(stack.getType());
    }
    
    public static void setTypeId(final ItemStack stack, final int type) {
        stack.setType(getMaterial(type));
    }
    
    public static Material getMaterial(final int id) {
        return CraftEvil.byId.get(id);
    }
    
    public static int getId(final Material material) {
        return CraftLegacy.toLegacy(material).getId();
    }
    
    public static Class<?> getDataType(final Particle particle) {
        final Class<?> clazz = particle.getDataType();
        if (clazz == BlockData.class) {
            return MaterialData.class;
        }
        return clazz;
    }
    
    static {
        byId = new Int2ObjectLinkedOpenHashMap<Material>();
        for (final Material material : Material.values()) {
            if (material.isLegacy()) {
                Preconditions.checkState(!CraftEvil.byId.containsKey(material.getId()), "Duplicate material ID for", material);
                CraftEvil.byId.put(material.getId(), material);
            }
        }
    }
}
