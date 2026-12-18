// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.block.entity;

import net.minecraft.core.component.DataComponentMap;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.component.DataComponentGetter;
import net.minecraft.world.entity.player.Player;
import net.minecraft.util.Mth;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.network.chat.ComponentSerialization;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.core.BlockPos;
import net.minecraft.util.RandomSource;
import net.minecraft.network.chat.Component;
import net.minecraft.world.Nameable;

public class EnchantingTableBlockEntity extends BlockEntity implements Nameable
{
    private static final Component DEFAULT_NAME;
    public int time;
    public float flip;
    public float oFlip;
    public float flipT;
    public float flipA;
    public float open;
    public float oOpen;
    public float rot;
    public float oRot;
    public float tRot;
    private static final RandomSource RANDOM;
    private Component name;
    
    public EnchantingTableBlockEntity(final BlockPos pos, final BlockState blockState) {
        super(BlockEntityType.ENCHANTING_TABLE, pos, blockState);
    }
    
    @Override
    protected void saveAdditional(final ValueOutput output) {
        super.saveAdditional(output);
        output.storeNullable("CustomName", ComponentSerialization.CODEC, this.name);
    }
    
    @Override
    protected void loadAdditional(final ValueInput input) {
        super.loadAdditional(input);
        this.name = BlockEntity.parseCustomNameSafe(input, "CustomName");
    }
    
    public static void bookAnimationTick(final Level level, final BlockPos pos, final BlockState state, final EnchantingTableBlockEntity enchantingTable) {
        enchantingTable.oOpen = enchantingTable.open;
        enchantingTable.oRot = enchantingTable.rot;
        final Player nearestPlayer = level.getNearestPlayer(pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5, 3.0, false);
        if (nearestPlayer != null) {
            final double d = nearestPlayer.getX() - (pos.getX() + 0.5);
            final double d2 = nearestPlayer.getZ() - (pos.getZ() + 0.5);
            enchantingTable.tRot = (float)Mth.atan2(d2, d);
            enchantingTable.open += 0.1f;
            if (enchantingTable.open < 0.5f || EnchantingTableBlockEntity.RANDOM.nextInt(40) == 0) {
                final float f = enchantingTable.flipT;
                do {
                    enchantingTable.flipT += EnchantingTableBlockEntity.RANDOM.nextInt(4) - EnchantingTableBlockEntity.RANDOM.nextInt(4);
                } while (f == enchantingTable.flipT);
            }
        }
        else {
            enchantingTable.tRot += 0.02f;
            enchantingTable.open -= 0.1f;
        }
        while (enchantingTable.rot >= 3.1415927f) {
            enchantingTable.rot -= 6.2831855f;
        }
        while (enchantingTable.rot < -3.1415927f) {
            enchantingTable.rot += 6.2831855f;
        }
        while (enchantingTable.tRot >= 3.1415927f) {
            enchantingTable.tRot -= 6.2831855f;
        }
        while (enchantingTable.tRot < -3.1415927f) {
            enchantingTable.tRot += 6.2831855f;
        }
        float f2;
        for (f2 = enchantingTable.tRot - enchantingTable.rot; f2 >= 3.1415927f; f2 -= 6.2831855f) {}
        while (f2 < -3.1415927f) {
            f2 += 6.2831855f;
        }
        enchantingTable.rot += f2 * 0.4f;
        enchantingTable.open = Mth.clamp(enchantingTable.open, 0.0f, 1.0f);
        ++enchantingTable.time;
        enchantingTable.oFlip = enchantingTable.flip;
        float f3 = (enchantingTable.flipT - enchantingTable.flip) * 0.4f;
        final float f4 = 0.2f;
        f3 = Mth.clamp(f3, -0.2f, 0.2f);
        enchantingTable.flipA += (f3 - enchantingTable.flipA) * 0.9f;
        enchantingTable.flip += enchantingTable.flipA;
    }
    
    @Override
    public Component getName() {
        return (this.name != null) ? this.name : EnchantingTableBlockEntity.DEFAULT_NAME;
    }
    
    public void setCustomName(final Component customName) {
        this.name = customName;
    }
    
    @Override
    public Component getCustomName() {
        return this.name;
    }
    
    @Override
    protected void applyImplicitComponents(final DataComponentGetter componentGetter) {
        super.applyImplicitComponents(componentGetter);
        this.name = componentGetter.get((DataComponentType<? extends Component>)DataComponents.CUSTOM_NAME);
    }
    
    @Override
    protected void collectImplicitComponents(final DataComponentMap.Builder components) {
        super.collectImplicitComponents(components);
        components.set(DataComponents.CUSTOM_NAME, this.name);
    }
    
    @Override
    public void removeComponentsFromTag(final ValueOutput output) {
        output.discard("CustomName");
    }
    
    static {
        DEFAULT_NAME = Component.translatable("container.enchant");
        RANDOM = RandomSource.create();
    }
}
