// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.item;

import com.google.common.collect.Maps;
import net.minecraft.world.level.block.entity.SignText;
import net.minecraft.world.level.block.entity.SignBlockEntity;
import net.minecraft.world.level.Level;
import org.bukkit.event.Event;
import org.bukkit.event.entity.SheepDyeWoolEvent;
import net.minecraft.world.entity.Entity;
import net.minecraft.sounds.SoundSource;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.animal.sheep.Sheep;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import java.util.Map;

public class DyeItem extends Item implements SignApplicator
{
    private static final Map<DyeColor, DyeItem> ITEM_BY_COLOR;
    private final DyeColor dyeColor;
    
    public DyeItem(final DyeColor dyeColor, final Properties properties) {
        super(properties);
        this.dyeColor = dyeColor;
        DyeItem.ITEM_BY_COLOR.put(dyeColor, this);
    }
    
    @Override
    public InteractionResult interactLivingEntity(final ItemStack stack, final Player player, final LivingEntity target, final InteractionHand hand) {
        if (target instanceof final Sheep sheep) {
            if (sheep.isAlive() && !sheep.isSheared() && sheep.getColor() != this.dyeColor) {
                sheep.level().playSound(player, sheep, SoundEvents.DYE_USE, SoundSource.PLAYERS, 1.0f, 1.0f);
                if (!player.level().isClientSide()) {
                    final byte bColor = (byte)this.dyeColor.getId();
                    final SheepDyeWoolEvent event = new SheepDyeWoolEvent((org.bukkit.entity.Sheep)sheep.getBukkitEntity(), org.bukkit.DyeColor.getByWoolData(bColor), (org.bukkit.entity.Player)player.getBukkitEntity());
                    sheep.level().getCraftServer().getPluginManager().callEvent(event);
                    if (event.isCancelled()) {
                        return InteractionResult.PASS;
                    }
                    sheep.setColor(DyeColor.byId(event.getColor().getWoolData()));
                    stack.shrink(1);
                }
                return InteractionResult.SUCCESS;
            }
        }
        return InteractionResult.PASS;
    }
    
    public DyeColor getDyeColor() {
        return this.dyeColor;
    }
    
    public static DyeItem byColor(final DyeColor color) {
        return DyeItem.ITEM_BY_COLOR.get(color);
    }
    
    @Override
    public boolean tryApplyToSign(final Level level, final SignBlockEntity sign, final boolean isFront, final Player player) {
        if (sign.updateText(signText -> signText.setColor(this.getDyeColor()), isFront)) {
            level.playSound(null, sign.getBlockPos(), SoundEvents.DYE_USE, SoundSource.BLOCKS, 1.0f, 1.0f);
            return true;
        }
        return false;
    }
    
    static {
        ITEM_BY_COLOR = Maps.newEnumMap(DyeColor.class);
    }
}
