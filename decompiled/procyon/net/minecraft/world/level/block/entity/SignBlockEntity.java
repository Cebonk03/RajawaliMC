// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.block.entity;

import java.lang.invoke.CallSite;
import java.lang.reflect.UndeclaredThrowableException;
import java.lang.invoke.MethodHandle;
import java.lang.runtime.SwitchBootstraps;
import java.lang.invoke.MethodType;
import java.lang.invoke.MethodHandles;
import com.mojang.logging.LogUtils;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.core.HolderLookup;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.server.permissions.PermissionSet;
import net.minecraft.server.permissions.LevelBasedPermissionSet;
import net.minecraft.world.phys.Vec2;
import net.minecraft.core.Vec3i;
import io.papermc.paper.commands.DelegatingCommandSource;
import org.bukkit.craftbukkit.entity.CraftPlayer;
import java.util.Set;
import io.papermc.paper.event.player.PlayerSignCommandPreprocessEvent;
import org.bukkit.block.Sign;
import org.bukkit.craftbukkit.util.LazyPlayerSet;
import org.spigotmc.SpigotConfig;
import net.minecraft.network.chat.ClickEvent;
import net.minecraft.network.chat.Style;
import java.util.Objects;
import org.bukkit.craftbukkit.block.CraftSign;
import org.bukkit.event.block.SignChangeEvent;
import org.bukkit.block.sign.Side;
import java.util.Collection;
import net.minecraft.world.level.LevelAccessor;
import org.bukkit.craftbukkit.block.CraftBlock;
import io.papermc.paper.adventure.PaperAdventure;
import java.util.ArrayList;
import net.minecraft.util.StringUtil;
import java.util.function.UnaryOperator;
import net.minecraft.network.protocol.Packet;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.network.FilteredText;
import java.util.List;
import net.minecraft.world.level.Level;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import net.minecraft.world.entity.Entity;
import net.minecraft.network.chat.ComponentUtils;
import net.minecraft.server.level.ServerLevel;
import java.util.function.Supplier;
import java.util.function.Function;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.level.block.Block;
import net.minecraft.util.Mth;
import net.minecraft.world.level.block.SignBlock;
import net.minecraft.world.entity.player.Player;
import org.bukkit.craftbukkit.command.CraftBlockCommandSender;
import org.bukkit.command.CommandSender;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.network.chat.Component;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.core.BlockPos;
import net.minecraft.commands.CommandSource;
import java.util.UUID;
import org.slf4j.Logger;

public class SignBlockEntity extends BlockEntity
{
    private static final Logger LOGGER;
    private static final int MAX_TEXT_LINE_WIDTH = 90;
    private static final int TEXT_LINE_HEIGHT = 10;
    private static final boolean DEFAULT_IS_WAXED = false;
    public UUID playerWhoMayEdit;
    private SignText frontText;
    private SignText backText;
    private boolean isWaxed;
    private final CommandSource commandSource;
    
    public SignBlockEntity(final BlockPos pos, final BlockState blockState) {
        this(BlockEntityType.SIGN, pos, blockState);
    }
    
    public SignBlockEntity(final BlockEntityType type, final BlockPos pos, final BlockState blockState) {
        super(type, pos, blockState);
        this.isWaxed = false;
        this.commandSource = new CommandSource() {
            @Override
            public void sendSystemMessage(final Component message) {
            }
            
            @Override
            public CommandSender getBukkitSender(final CommandSourceStack commandSourceStack) {
                return (CommandSender)((commandSourceStack.getEntity() != null) ? commandSourceStack.getEntity().getBukkitEntity() : new CraftBlockCommandSender(commandSourceStack, SignBlockEntity.this));
            }
            
            @Override
            public boolean acceptsSuccess() {
                return false;
            }
            
            @Override
            public boolean acceptsFailure() {
                return false;
            }
            
            @Override
            public boolean shouldInformAdmins() {
                return false;
            }
        };
        this.frontText = this.createDefaultSignText();
        this.backText = this.createDefaultSignText();
    }
    
    protected SignText createDefaultSignText() {
        return new SignText();
    }
    
    public boolean isFacingFrontText(final Player player) {
        return this.isFacingFrontText(player.getX(), player.getZ());
    }
    
    public boolean isFacingFrontText(final double x, final double z) {
        final Block block = this.getBlockState().getBlock();
        if (block instanceof final SignBlock signBlock) {
            final Vec3 signHitboxCenterPosition = signBlock.getSignHitboxCenterPosition(this.getBlockState());
            final double d = x - (this.getBlockPos().getX() + signHitboxCenterPosition.x);
            final double d2 = z - (this.getBlockPos().getZ() + signHitboxCenterPosition.z);
            final float yRotationDegrees = signBlock.getYRotationDegrees(this.getBlockState());
            final float f = (float)(Mth.atan2(d2, d) * 180.0 / 3.1415927410125732) - 90.0f;
            return Mth.degreesDifferenceAbs(yRotationDegrees, f) <= 90.0f;
        }
        return false;
    }
    
    public SignText getText(final boolean isFrontText) {
        return isFrontText ? this.frontText : this.backText;
    }
    
    public SignText getFrontText() {
        return this.frontText;
    }
    
    public SignText getBackText() {
        return this.backText;
    }
    
    public int getTextLineHeight() {
        return 10;
    }
    
    public int getMaxTextLineWidth() {
        return 90;
    }
    
    @Override
    protected void saveAdditional(final ValueOutput output) {
        super.saveAdditional(output);
        output.store("front_text", SignText.DIRECT_CODEC, this.frontText);
        output.store("back_text", SignText.DIRECT_CODEC, this.backText);
        output.putBoolean("is_waxed", this.isWaxed);
    }
    
    @Override
    protected void loadAdditional(final ValueInput input) {
        super.loadAdditional(input);
        this.frontText = input.read("front_text", SignText.DIRECT_CODEC).map((Function<? super SignText, ? extends SignText>)this::loadLines).orElseGet(SignText::new);
        this.backText = input.read("back_text", SignText.DIRECT_CODEC).map((Function<? super SignText, ? extends SignText>)this::loadLines).orElseGet(SignText::new);
        this.isWaxed = input.getBooleanOr("is_waxed", false);
    }
    
    private SignText loadLines(SignText text) {
        for (int i = 0; i < 4; ++i) {
            final Component component = this.loadLine(text.getMessage(i, false));
            final Component component2 = this.loadLine(text.getMessage(i, true));
            text = text.setMessage(i, component, component2);
        }
        return text;
    }
    
    private Component loadLine(final Component lineText) {
        final Level level = super.level;
        if (level instanceof final ServerLevel serverLevel) {
            try {
                return ComponentUtils.updateForEntity(this.createCommandSourceStack(null, serverLevel, super.worldPosition), lineText, null, 0);
            }
            catch (final CommandSyntaxException ex) {}
        }
        return lineText;
    }
    
    public void updateSignText(final Player player, final boolean isFrontText, final List<FilteredText> filteredText) {
        if (!this.isWaxed() && player.getUUID().equals(this.getPlayerWhoMayEdit()) && super.level != null) {
            this.updateText(signText -> this.setMessages(player, filteredText, signText, isFrontText), isFrontText);
            this.setAllowedPlayerEditor(null);
            super.level.sendBlockUpdated(this.getBlockPos(), this.getBlockState(), this.getBlockState(), 3);
        }
        else {
            SignBlockEntity.LOGGER.warn("Player {} just tried to change non-editable sign", player.getPlainTextName());
            if (player.distanceToSqr(this.getBlockPos().getX(), this.getBlockPos().getY(), this.getBlockPos().getZ()) < Mth.square(32)) {
                ((ServerPlayer)player).connection.send(this.getUpdatePacket());
            }
        }
    }
    
    public boolean updateText(final UnaryOperator<SignText> updater, final boolean isFrontText) {
        final SignText text = this.getText(isFrontText);
        return this.setText(updater.apply(text), isFrontText);
    }
    
    private SignText setMessages(final Player player, final List<FilteredText> filteredText, SignText text, final boolean front) {
        final SignText originalText = text;
        for (int i = 0; i < filteredText.size(); ++i) {
            final FilteredText filteredText2 = filteredText.get(i);
            final Style style = text.getMessage(i, player.isTextFilteringEnabled()).getStyle();
            if (player.isTextFilteringEnabled()) {
                text = text.setMessage(i, Component.literal(StringUtil.filterText(filteredText2.filteredOrEmpty())).setStyle(style));
            }
            else {
                text = text.setMessage(i, Component.literal(filteredText2.raw()).setStyle(style), Component.literal(StringUtil.filterText(filteredText2.filteredOrEmpty())).setStyle(style));
            }
        }
        final org.bukkit.entity.Player apiPlayer = ((ServerPlayer)player).getBukkitEntity();
        final List<net.kyori.adventure.text.Component> lines = new ArrayList<net.kyori.adventure.text.Component>();
        for (int j = 0; j < filteredText.size(); ++j) {
            lines.add(PaperAdventure.asAdventure(text.getMessage(j, player.isTextFilteringEnabled())));
        }
        final SignChangeEvent event = new SignChangeEvent(CraftBlock.at(super.level, super.worldPosition), apiPlayer, new ArrayList<net.kyori.adventure.text.Component>(lines), front ? Side.FRONT : Side.BACK);
        if (!event.callEvent()) {
            return originalText;
        }
        final Component[] components = CraftSign.sanitizeLines(event.lines());
        for (int k = 0; k < components.length; ++k) {
            if (!Objects.equals(lines.get(k), event.line(k))) {
                text = text.setMessage(k, components[k]);
            }
        }
        return text;
    }
    
    public boolean setText(final SignText text, final boolean isFrontText) {
        return isFrontText ? this.setFrontText(text) : this.setBackText(text);
    }
    
    private boolean setBackText(final SignText text) {
        if (text != this.backText) {
            this.backText = text;
            this.markUpdated();
            return true;
        }
        return false;
    }
    
    private boolean setFrontText(final SignText text) {
        if (text != this.frontText) {
            this.frontText = text;
            this.markUpdated();
            return true;
        }
        return false;
    }
    
    public boolean canExecuteClickCommands(final boolean isFrontText, final Player player) {
        return this.isWaxed() && this.getText(isFrontText).hasAnyClickCommands(player);
    }
    
    public boolean executeClickCommandsIfPresent(final ServerLevel level, final Player player, final BlockPos pos, final boolean isFrontText) {
        boolean flag = false;
        final Component[] messages = this.getText(isFrontText).getMessages(player.isTextFilteringEnabled());
        for (int length = messages.length, i = 0; i < length; ++i) {
            final Component component = messages[i];
            final Style style = component.getStyle();
            final ClickEvent clickEvent = style.getClickEvent();
            switch (/* invokedynamic(!) */ProcyonInvokeDynamicHelper_10.invoke(clickEvent, false)) {
                case 0: {
                    final ClickEvent.RunCommand runCommand = (ClickEvent.RunCommand)clickEvent;
                    final String command = runCommand.command().startsWith("/") ? runCommand.command() : ("/" + runCommand.command());
                    if (SpigotConfig.logCommands) {
                        SignBlockEntity.LOGGER.info("{} issued server command: {}", player.getScoreboardName(), command);
                    }
                    final PlayerSignCommandPreprocessEvent event = new PlayerSignCommandPreprocessEvent((org.bukkit.entity.Player)player.getBukkitEntity(), command, new LazyPlayerSet(level.getServer()), (Sign)CraftBlock.at(super.level, super.worldPosition).getState(), isFrontText ? Side.FRONT : Side.BACK);
                    if (!event.callEvent()) {
                        return false;
                    }
                    level.getServer().getCommands().performPrefixedCommand(this.createCommandSourceStack(((CraftPlayer)event.getPlayer()).getHandle(), level, pos), event.getMessage());
                    flag = true;
                    break;
                }
                case 1: {
                    final ClickEvent.ShowDialog showDialog = (ClickEvent.ShowDialog)clickEvent;
                    player.openDialog(showDialog.dialog());
                    flag = true;
                    break;
                }
                case 2: {
                    final ClickEvent.Custom custom = (ClickEvent.Custom)clickEvent;
                    level.getServer().handleCustomClickAction(custom.id(), custom.payload());
                    flag = true;
                    break;
                }
            }
        }
        return flag;
    }
    
    private CommandSourceStack createCommandSourceStack(final Player player, final ServerLevel level, final BlockPos pos) {
        final String string = (player == null) ? "Sign" : player.getPlainTextName();
        final Component component = (player == null) ? Component.literal("Sign") : player.getDisplayName();
        final CommandSource commandSource = level.paperConfig().misc.showSignClickCommandFailureMsgsToPlayer ? new DelegatingCommandSource(this, this.commandSource) {
            @Override
            public void sendSystemMessage(final Component message) {
                if (player instanceof final ServerPlayer serverPlayer) {
                    serverPlayer.sendSystemMessage(message);
                }
            }
            
            @Override
            public boolean acceptsFailure() {
                return true;
            }
        } : this.commandSource;
        return new CommandSourceStack(commandSource, Vec3.atCenterOf(pos), Vec2.ZERO, level, LevelBasedPermissionSet.GAMEMASTER, string, component, level.getServer(), player);
    }
    
    @Override
    public ClientboundBlockEntityDataPacket getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }
    
    @Override
    public CompoundTag getUpdateTag(final HolderLookup.Provider registries) {
        return this.saveCustomOnly(registries);
    }
    
    public void setAllowedPlayerEditor(final UUID playWhoMayEdit) {
        this.playerWhoMayEdit = playWhoMayEdit;
    }
    
    public UUID getPlayerWhoMayEdit() {
        if (super.level != null && this.playerWhoMayEdit != null) {
            this.clearInvalidPlayerWhoMayEdit(this, super.level, this.playerWhoMayEdit);
        }
        return this.playerWhoMayEdit;
    }
    
    private void markUpdated() {
        this.setChanged();
        if (super.level != null) {
            super.level.sendBlockUpdated(this.getBlockPos(), this.getBlockState(), this.getBlockState(), 3);
        }
    }
    
    public boolean isWaxed() {
        return this.isWaxed;
    }
    
    public boolean setWaxed(final boolean isWaxed) {
        if (this.isWaxed != isWaxed) {
            this.isWaxed = isWaxed;
            this.markUpdated();
            return true;
        }
        return false;
    }
    
    public boolean playerIsTooFarAwayToEdit(final UUID uuid) {
        final Player playerByUuid = super.level.getPlayerByUUID(uuid);
        return playerByUuid == null || !playerByUuid.isWithinBlockInteractionRange(this.getBlockPos(), 4.0);
    }
    
    public static void tick(final Level level, final BlockPos pos, final BlockState state, final SignBlockEntity sign) {
        final UUID playerWhoMayEdit = sign.getPlayerWhoMayEdit();
        if (playerWhoMayEdit != null) {
            sign.clearInvalidPlayerWhoMayEdit(sign, level, playerWhoMayEdit);
        }
    }
    
    private void clearInvalidPlayerWhoMayEdit(final SignBlockEntity sign, final Level level, final UUID uuid) {
        if (sign.playerIsTooFarAwayToEdit(uuid)) {
            sign.setAllowedPlayerEditor(null);
        }
    }
    
    public SoundEvent getSignInteractionFailedSoundEvent() {
        return SoundEvents.WAXED_SIGN_INTERACT_FAIL;
    }
    
    static {
        LOGGER = LogUtils.getLogger();
    }
    
    // This helper class was generated by Procyon to approximate the behavior of an
    // 'invokedynamic' instruction that it doesn't know how to interpret.
    private static final class ProcyonInvokeDynamicHelper_10
    {
        private static final MethodHandles.Lookup LOOKUP = MethodHandles.lookup();
        private static MethodHandle handle;
        private static volatile int fence;
        
        private static MethodHandle handle() {
            final MethodHandle handle = ProcyonInvokeDynamicHelper_10.handle;
            if (handle != null)
                return handle;
            return ProcyonInvokeDynamicHelper_10.ensureHandle();
        }
        
        private static MethodHandle ensureHandle() {
            ProcyonInvokeDynamicHelper_10.fence = 0;
            MethodHandle handle = ProcyonInvokeDynamicHelper_10.handle;
            if (handle == null) {
                MethodHandles.Lookup lookup = ProcyonInvokeDynamicHelper_10.LOOKUP;
                try {
                    handle = ((CallSite)SwitchBootstraps.typeSwitch(lookup, "typeSwitch", MethodType.methodType(int.class, Object.class, int.class), ClickEvent.RunCommand.class, ClickEvent.ShowDialog.class, ClickEvent.Custom.class)).dynamicInvoker();
                }
                catch (Throwable t) {
                    throw new UndeclaredThrowableException(t);
                }
                ProcyonInvokeDynamicHelper_10.fence = 1;
                ProcyonInvokeDynamicHelper_10.handle = handle;
                ProcyonInvokeDynamicHelper_10.fence = 0;
            }
            return handle;
        }
        
        private static int invoke(Object p0, int p1) {
            try {
                return ProcyonInvokeDynamicHelper_10.handle().invokeExact(p0, p1);
            }
            catch (Throwable t) {
                throw new UndeclaredThrowableException(t);
            }
        }
    }
}
