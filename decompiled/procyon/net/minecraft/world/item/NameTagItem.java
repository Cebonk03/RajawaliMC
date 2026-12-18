// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.item;

import net.minecraft.world.entity.Mob;
import org.bukkit.craftbukkit.entity.CraftLivingEntity;
import io.papermc.paper.event.player.PlayerNameEntityEvent;
import io.papermc.paper.adventure.PaperAdventure;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;

public class NameTagItem extends Item
{
    public NameTagItem(final Properties properties) {
        super(properties);
    }
    
    @Override
    public InteractionResult interactLivingEntity(final ItemStack stack, final Player player, final LivingEntity target, final InteractionHand hand) {
        final Component component = stack.get((DataComponentType<? extends Component>)DataComponents.CUSTOM_NAME);
        if (component != null && target.getType().canSerialize()) {
            if (!player.level().isClientSide() && target.isAlive()) {
                final PlayerNameEntityEvent event = new PlayerNameEntityEvent(((ServerPlayer)player).getBukkitEntity(), target.getBukkitLivingEntity(), PaperAdventure.asAdventure(stack.getHoverName()), true);
                if (!event.callEvent()) {
                    return InteractionResult.PASS;
                }
                final LivingEntity newEntity = ((CraftLivingEntity)event.getEntity()).getHandle();
                newEntity.setCustomName((event.getName() != null) ? PaperAdventure.asVanilla(event.getName()) : null);
                if (event.isPersistent() && newEntity instanceof Mob) {
                    final Mob mob = (Mob)newEntity;
                    mob.setPersistenceRequired();
                }
                stack.shrink(1);
            }
            return InteractionResult.SUCCESS;
        }
        return InteractionResult.PASS;
    }
}
