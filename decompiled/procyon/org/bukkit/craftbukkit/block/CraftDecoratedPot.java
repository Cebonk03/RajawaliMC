// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.craftbukkit.block;

import org.bukkit.inventory.Inventory;
import org.bukkit.block.BlockState;
import org.jetbrains.annotations.NotNull;
import java.util.stream.Collector;
import java.util.stream.Collectors;
import java.util.function.Function;
import java.util.List;
import java.util.EnumMap;
import java.util.Map;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.entity.PotDecorations;
import net.minecraft.world.item.Items;
import java.util.Optional;
import org.bukkit.craftbukkit.inventory.CraftItemType;
import org.bukkit.Tag;
import com.google.common.base.Preconditions;
import org.bukkit.Material;
import org.bukkit.craftbukkit.CraftLootTable;
import org.bukkit.loot.LootTable;
import org.bukkit.craftbukkit.inventory.CraftInventoryDecoratedPot;
import net.minecraft.world.Container;
import org.bukkit.inventory.DecoratedPotInventory;
import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.block.DecoratedPot;
import net.minecraft.world.level.block.entity.DecoratedPotBlockEntity;

public class CraftDecoratedPot extends CraftBlockEntityState<DecoratedPotBlockEntity> implements DecoratedPot
{
    public CraftDecoratedPot(final World world, final DecoratedPotBlockEntity blockEntity) {
        super(world, blockEntity);
    }
    
    protected CraftDecoratedPot(final CraftDecoratedPot state, final Location location) {
        super(state, location);
    }
    
    @Override
    public DecoratedPotInventory getSnapshotInventory() {
        return new CraftInventoryDecoratedPot(((CraftBlockEntityState<Container>)this).getSnapshot());
    }
    
    @Override
    public DecoratedPotInventory getInventory() {
        if (!this.isPlaced()) {
            return this.getSnapshotInventory();
        }
        return new CraftInventoryDecoratedPot(((CraftBlockEntityState<Container>)this).getBlockEntity());
    }
    
    @Override
    public void setLootTable(final LootTable table) {
        this.setLootTable(table, this.getSeed());
    }
    
    @Override
    public void setLootTable(final LootTable table, final long seed) {
        this.getSnapshot().setLootTable(CraftLootTable.bukkitToMinecraft(table), seed);
    }
    
    @Override
    public LootTable getLootTable() {
        return CraftLootTable.minecraftToBukkit(this.getSnapshot().getLootTable());
    }
    
    @Override
    public void setSeed(final long seed) {
        this.getSnapshot().setLootTableSeed(seed);
    }
    
    @Override
    public long getSeed() {
        return this.getSnapshot().getLootTableSeed();
    }
    
    @Override
    public void setSherd(final Side face, final Material sherd) {
        Preconditions.checkArgument(face != null, (Object)"face must not be null");
        Preconditions.checkArgument(sherd == null || sherd == Material.BRICK || Tag.ITEMS_DECORATED_POT_SHERDS.isTagged(sherd), "sherd is not a valid sherd material: %s", sherd);
        final Optional<Item> sherdItem = (sherd != null) ? Optional.of(CraftItemType.bukkitToMinecraft(sherd)) : Optional.of(Items.BRICK);
        final PotDecorations decorations = this.getSnapshot().getDecorations();
        switch (face) {
            case BACK: {
                this.getSnapshot().decorations = new PotDecorations(sherdItem, decorations.left(), decorations.right(), decorations.front());
                break;
            }
            case LEFT: {
                this.getSnapshot().decorations = new PotDecorations(decorations.back(), sherdItem, decorations.right(), decorations.front());
                break;
            }
            case RIGHT: {
                this.getSnapshot().decorations = new PotDecorations(decorations.back(), decorations.left(), sherdItem, decorations.front());
                break;
            }
            case FRONT: {
                this.getSnapshot().decorations = new PotDecorations(decorations.back(), decorations.left(), decorations.right(), sherdItem);
                break;
            }
            default: {
                throw new IllegalArgumentException("Unexpected value: " + String.valueOf(face));
            }
        }
    }
    
    @Override
    public Material getSherd(final Side face) {
        Preconditions.checkArgument(face != null, (Object)"face must not be null");
        final PotDecorations decorations = this.getSnapshot().getDecorations();
        final Optional<Item> sherdItem = switch (face) {
            case BACK -> decorations.back();
            case LEFT -> decorations.left();
            case RIGHT -> decorations.right();
            case FRONT -> decorations.front();
            default -> throw new IllegalArgumentException("Unexpected value: " + String.valueOf(face));
        };
        return CraftItemType.minecraftToBukkit(sherdItem.orElse(Items.BRICK));
    }
    
    @Override
    public Map<Side, Material> getSherds() {
        final PotDecorations decorations = this.getSnapshot().getDecorations();
        final Map<Side, Material> sherds = new EnumMap<Side, Material>(Side.class);
        sherds.put(Side.BACK, CraftItemType.minecraftToBukkit(decorations.back().orElse(Items.BRICK)));
        sherds.put(Side.LEFT, CraftItemType.minecraftToBukkit(decorations.left().orElse(Items.BRICK)));
        sherds.put(Side.RIGHT, CraftItemType.minecraftToBukkit(decorations.right().orElse(Items.BRICK)));
        sherds.put(Side.FRONT, CraftItemType.minecraftToBukkit(decorations.front().orElse(Items.BRICK)));
        return sherds;
    }
    
    @Override
    public List<Material> getShards() {
        return this.getSnapshot().getDecorations().ordered().stream().map((Function<? super Object, ?>)CraftItemType::minecraftToBukkit).collect((Collector<? super Object, ?, List<Material>>)Collectors.toUnmodifiableList());
    }
    
    @Override
    public CraftDecoratedPot copy() {
        return new CraftDecoratedPot(this, null);
    }
    
    @Override
    public CraftDecoratedPot copy(final Location location) {
        return new CraftDecoratedPot(this, location);
    }
    
    @Override
    public void startWobble(@NotNull final WobbleStyle style) {
        Preconditions.checkArgument(style != null, (Object)"style must not be null");
        this.requirePlaced();
        final DecoratedPotBlockEntity.WobbleStyle originalStyle = switch (style) {
            default -> throw new MatchException(null, null);
            case POSITIVE -> DecoratedPotBlockEntity.WobbleStyle.POSITIVE;
            case NEGATIVE -> DecoratedPotBlockEntity.WobbleStyle.NEGATIVE;
        };
        this.getBlockEntity().wobble(originalStyle);
    }
}
