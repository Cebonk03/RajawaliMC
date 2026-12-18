// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.server.level;

import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.core.Direction;
import net.minecraft.network.protocol.game.ServerboundPlayerActionPacket;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientboundGameEventPacket;

public class DemoMode extends ServerPlayerGameMode
{
    public static final int DEMO_DAYS = 5;
    public static final int TOTAL_PLAY_TICKS = 120500;
    private boolean displayedIntro;
    private boolean demoHasEnded;
    private int demoEndedReminder;
    private int gameModeTicks;
    
    public DemoMode(final ServerPlayer player) {
        super(player);
    }
    
    @Override
    public void tick() {
        super.tick();
        ++this.gameModeTicks;
        final long gameTime = super.level.getGameTime();
        final long l = gameTime / 24000L + 1L;
        if (!this.displayedIntro && this.gameModeTicks > 20) {
            this.displayedIntro = true;
            super.player.connection.send(new ClientboundGameEventPacket(ClientboundGameEventPacket.DEMO_EVENT, 0.0f));
        }
        this.demoHasEnded = (gameTime > 120500L);
        if (this.demoHasEnded) {
            ++this.demoEndedReminder;
        }
        if (gameTime % 24000L == 500L) {
            if (l <= 6L) {
                if (l == 6L) {
                    super.player.connection.send(new ClientboundGameEventPacket(ClientboundGameEventPacket.DEMO_EVENT, 104.0f));
                }
                else {
                    super.player.sendSystemMessage(Component.translatable("demo.day." + l));
                }
            }
        }
        else if (l == 1L) {
            if (gameTime == 100L) {
                super.player.connection.send(new ClientboundGameEventPacket(ClientboundGameEventPacket.DEMO_EVENT, 101.0f));
            }
            else if (gameTime == 175L) {
                super.player.connection.send(new ClientboundGameEventPacket(ClientboundGameEventPacket.DEMO_EVENT, 102.0f));
            }
            else if (gameTime == 250L) {
                super.player.connection.send(new ClientboundGameEventPacket(ClientboundGameEventPacket.DEMO_EVENT, 103.0f));
            }
        }
        else if (l == 5L && gameTime % 24000L == 22000L) {
            super.player.sendSystemMessage(Component.translatable("demo.day.warning"));
        }
    }
    
    private void outputDemoReminder() {
        if (this.demoEndedReminder > 100) {
            super.player.sendSystemMessage(Component.translatable("demo.reminder"));
            this.demoEndedReminder = 0;
        }
    }
    
    @Override
    public void handleBlockBreakAction(final BlockPos pos, final ServerboundPlayerActionPacket.Action action, final Direction face, final int maxBuildHeight, final int sequence) {
        if (this.demoHasEnded) {
            this.outputDemoReminder();
        }
        else {
            super.handleBlockBreakAction(pos, action, face, maxBuildHeight, sequence);
        }
    }
    
    @Override
    public InteractionResult useItem(final ServerPlayer player, final Level level, final ItemStack stack, final InteractionHand hand) {
        if (this.demoHasEnded) {
            this.outputDemoReminder();
            return InteractionResult.PASS;
        }
        return super.useItem(player, level, stack, hand);
    }
    
    @Override
    public InteractionResult useItemOn(final ServerPlayer player, final Level level, final ItemStack stack, final InteractionHand hand, final BlockHitResult hitResult) {
        if (this.demoHasEnded) {
            this.outputDemoReminder();
            return InteractionResult.PASS;
        }
        return super.useItemOn(player, level, stack, hand, hitResult);
    }
}
