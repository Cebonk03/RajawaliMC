package net.minecraft.world.level.block.entity;

import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.logging.LogUtils;
import io.papermc.paper.adventure.PaperAdventure;
import io.papermc.paper.commands.DelegatingCommandSource;
import io.papermc.paper.event.player.PlayerSignCommandPreprocessEvent;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.UUID;
import java.util.function.UnaryOperator;
import net.kyori.adventure.text.Component;
import net.minecraft.commands.CommandSource;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.ClickEvent;
import net.minecraft.network.chat.ComponentUtils;
import net.minecraft.network.chat.Style;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.network.FilteredText;
import net.minecraft.server.permissions.LevelBasedPermissionSet;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Mth;
import net.minecraft.util.StringUtil;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.SignBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.Vec2;
import net.minecraft.world.phys.Vec3;
import org.bukkit.block.Sign;
import org.bukkit.block.sign.Side;
import org.bukkit.command.CommandSender;
import org.bukkit.craftbukkit.block.CraftBlock;
import org.bukkit.craftbukkit.block.CraftSign;
import org.bukkit.craftbukkit.command.CraftBlockCommandSender;
import org.bukkit.craftbukkit.entity.CraftPlayer;
import org.bukkit.craftbukkit.util.LazyPlayerSet;
import org.bukkit.event.block.SignChangeEvent;
import org.jspecify.annotations.Nullable;
import org.slf4j.Logger;
import org.spigotmc.SpigotConfig;

public class SignBlockEntity extends BlockEntity {
   private static final Logger LOGGER = LogUtils.getLogger();
   private static final int MAX_TEXT_LINE_WIDTH = 90;
   private static final int TEXT_LINE_HEIGHT = 10;
   private static final boolean DEFAULT_IS_WAXED = false;
   public @Nullable UUID playerWhoMayEdit;
   private SignText frontText;
   private SignText backText;
   private boolean isWaxed = false;
   private final CommandSource commandSource = new CommandSource() {
      @Override
      public void sendSystemMessage(net.minecraft.network.chat.Component message) {
      }

      @Override
      public CommandSender getBukkitSender(CommandSourceStack commandSourceStack) {
         return commandSourceStack.getEntity() != null
            ? commandSourceStack.getEntity().getBukkitEntity()
            : new CraftBlockCommandSender(commandSourceStack, SignBlockEntity.this);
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

   public SignBlockEntity(BlockPos pos, BlockState blockState) {
      this(BlockEntityType.SIGN, pos, blockState);
   }

   public SignBlockEntity(BlockEntityType type, BlockPos pos, BlockState blockState) {
      super(type, pos, blockState);
      this.frontText = this.createDefaultSignText();
      this.backText = this.createDefaultSignText();
   }

   protected SignText createDefaultSignText() {
      return new SignText();
   }

   public boolean isFacingFrontText(Player player) {
      return this.isFacingFrontText(player.getX(), player.getZ());
   }

   public boolean isFacingFrontText(double x, double z) {
      if (this.getBlockState().getBlock() instanceof SignBlock signBlock) {
         Vec3 signHitboxCenterPosition = signBlock.getSignHitboxCenterPosition(this.getBlockState());
         double d = x - (this.getBlockPos().getX() + signHitboxCenterPosition.x);
         double d1 = z - (this.getBlockPos().getZ() + signHitboxCenterPosition.z);
         float yRotationDegrees = signBlock.getYRotationDegrees(this.getBlockState());
         float f = (float)(Mth.atan2(d1, d) * 180.0 / (float) Math.PI) - 90.0F;
         return Mth.degreesDifferenceAbs(yRotationDegrees, f) <= 90.0F;
      } else {
         return false;
      }
   }

   public SignText getText(boolean isFrontText) {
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
   protected void saveAdditional(ValueOutput output) {
      super.saveAdditional(output);
      output.store("front_text", SignText.DIRECT_CODEC, this.frontText);
      output.store("back_text", SignText.DIRECT_CODEC, this.backText);
      output.putBoolean("is_waxed", this.isWaxed);
   }

   @Override
   protected void loadAdditional(ValueInput input) {
      super.loadAdditional(input);
      this.frontText = input.read("front_text", SignText.DIRECT_CODEC).map(this::loadLines).orElseGet(SignText::new);
      this.backText = input.read("back_text", SignText.DIRECT_CODEC).map(this::loadLines).orElseGet(SignText::new);
      this.isWaxed = input.getBooleanOr("is_waxed", false);
   }

   private SignText loadLines(SignText text) {
      for (int i = 0; i < 4; i++) {
         net.minecraft.network.chat.Component component = this.loadLine(text.getMessage(i, false));
         net.minecraft.network.chat.Component component1 = this.loadLine(text.getMessage(i, true));
         text = text.setMessage(i, component, component1);
      }

      return text;
   }

   private net.minecraft.network.chat.Component loadLine(net.minecraft.network.chat.Component lineText) {
      if (super.level instanceof ServerLevel serverLevel) {
         try {
            return ComponentUtils.updateForEntity(this.createCommandSourceStack(null, serverLevel, super.worldPosition), lineText, null, 0);
         } catch (CommandSyntaxException var4) {
         }
      }

      return lineText;
   }

   public void updateSignText(Player player, boolean isFrontText, List<FilteredText> filteredText) {
      if (!this.isWaxed() && player.getUUID().equals(this.getPlayerWhoMayEdit()) && super.level != null) {
         this.updateText(signText -> this.setMessages(player, filteredText, signText, isFrontText), isFrontText);
         this.setAllowedPlayerEditor(null);
         super.level.sendBlockUpdated(this.getBlockPos(), this.getBlockState(), this.getBlockState(), 3);
      } else {
         LOGGER.warn("Player {} just tried to change non-editable sign", player.getPlainTextName());
         if (player.distanceToSqr(this.getBlockPos().getX(), this.getBlockPos().getY(), this.getBlockPos().getZ()) < Mth.square(32)) {
            ((ServerPlayer)player).connection.send(this.getUpdatePacket());
         }
      }
   }

   public boolean updateText(UnaryOperator<SignText> updater, boolean isFrontText) {
      SignText text = this.getText(isFrontText);
      return this.setText(updater.apply(text), isFrontText);
   }

   private SignText setMessages(Player player, List<FilteredText> filteredText, SignText text, boolean front) {
      SignText originalText = text;

      for (int i = 0; i < filteredText.size(); i++) {
         FilteredText filteredText1 = filteredText.get(i);
         Style style = text.getMessage(i, player.isTextFilteringEnabled()).getStyle();
         if (player.isTextFilteringEnabled()) {
            text = text.setMessage(i, net.minecraft.network.chat.Component.literal(StringUtil.filterText(filteredText1.filteredOrEmpty())).setStyle(style));
         } else {
            text = text.setMessage(
               i,
               net.minecraft.network.chat.Component.literal(filteredText1.raw()).setStyle(style),
               net.minecraft.network.chat.Component.literal(StringUtil.filterText(filteredText1.filteredOrEmpty())).setStyle(style)
            );
         }
      }

      org.bukkit.entity.Player apiPlayer = ((ServerPlayer)player).getBukkitEntity();
      List<Component> lines = new ArrayList<>();

      for (int i = 0; i < filteredText.size(); i++) {
         lines.add(PaperAdventure.asAdventure(text.getMessage(i, player.isTextFilteringEnabled())));
      }

      SignChangeEvent event = new SignChangeEvent(
         CraftBlock.at(super.level, super.worldPosition), apiPlayer, new ArrayList<>(lines), front ? Side.FRONT : Side.BACK
      );
      if (!event.callEvent()) {
         return originalText;
      }

      net.minecraft.network.chat.Component[] components = CraftSign.sanitizeLines(event.lines());

      for (int i = 0; i < components.length; i++) {
         if (!Objects.equals(lines.get(i), event.line(i))) {
            text = text.setMessage(i, components[i]);
         }
      }

      return text;
   }

   public boolean setText(SignText text, boolean isFrontText) {
      return isFrontText ? this.setFrontText(text) : this.setBackText(text);
   }

   private boolean setBackText(SignText text) {
      if (text != this.backText) {
         this.backText = text;
         this.markUpdated();
         return true;
      } else {
         return false;
      }
   }

   private boolean setFrontText(SignText text) {
      if (text != this.frontText) {
         this.frontText = text;
         this.markUpdated();
         return true;
      } else {
         return false;
      }
   }

   public boolean canExecuteClickCommands(boolean isFrontText, Player player) {
      return this.isWaxed() && this.getText(isFrontText).hasAnyClickCommands(player);
   }

   public boolean executeClickCommandsIfPresent(ServerLevel level, Player player, BlockPos pos, boolean isFrontText) {
      boolean flag = false;

      for (net.minecraft.network.chat.Component component : this.getText(isFrontText).getMessages(player.isTextFilteringEnabled())) {
         Style style = component.getStyle();
         switch (style.getClickEvent()) {
            case ClickEvent.RunCommand runCommand:
               String command = runCommand.command().startsWith("/") ? runCommand.command() : "/" + runCommand.command();
               if (SpigotConfig.logCommands) {
                  LOGGER.info("{} issued server command: {}", player.getScoreboardName(), command);
               }

               PlayerSignCommandPreprocessEvent event = new PlayerSignCommandPreprocessEvent(
                  (org.bukkit.entity.Player)player.getBukkitEntity(),
                  command,
                  new LazyPlayerSet(level.getServer()),
                  (Sign)CraftBlock.at(super.level, super.worldPosition).getState(),
                  isFrontText ? Side.FRONT : Side.BACK
               );
               if (!event.callEvent()) {
                  return false;
               }

               level.getServer()
                  .getCommands()
                  .performPrefixedCommand(this.createCommandSourceStack(((CraftPlayer)event.getPlayer()).getHandle(), level, pos), event.getMessage());
               flag = true;
               break;
            case ClickEvent.ShowDialog showDialog:
               player.openDialog(showDialog.dialog());
               flag = true;
               break;
            case ClickEvent.Custom custom:
               level.getServer().handleCustomClickAction(custom.id(), custom.payload());
               flag = true;
               break;
            case null:
            default:
         }
      }

      return flag;
   }

   private CommandSourceStack createCommandSourceStack(final @Nullable Player player, ServerLevel level, BlockPos pos) {
      String string = player == null ? "Sign" : player.getPlainTextName();
      net.minecraft.network.chat.Component component = player == null ? net.minecraft.network.chat.Component.literal("Sign") : player.getDisplayName();
      CommandSource commandSource = level.paperConfig().misc.showSignClickCommandFailureMsgsToPlayer ? new DelegatingCommandSource(this.commandSource) {
         @Override
         public void sendSystemMessage(net.minecraft.network.chat.Component message) {
            if (player instanceof ServerPlayer serverPlayer) {
               serverPlayer.sendSystemMessage(message);
            }
         }

         @Override
         public boolean acceptsFailure() {
            return true;
         }
      } : this.commandSource;
      return new CommandSourceStack(
         commandSource, Vec3.atCenterOf(pos), Vec2.ZERO, level, LevelBasedPermissionSet.GAMEMASTER, string, component, level.getServer(), player
      );
   }

   public ClientboundBlockEntityDataPacket getUpdatePacket() {
      return ClientboundBlockEntityDataPacket.create(this);
   }

   @Override
   public CompoundTag getUpdateTag(HolderLookup.Provider registries) {
      return this.saveCustomOnly(registries);
   }

   public void setAllowedPlayerEditor(@Nullable UUID playWhoMayEdit) {
      this.playerWhoMayEdit = playWhoMayEdit;
   }

   public @Nullable UUID getPlayerWhoMayEdit() {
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

   public boolean setWaxed(boolean isWaxed) {
      if (this.isWaxed != isWaxed) {
         this.isWaxed = isWaxed;
         this.markUpdated();
         return true;
      } else {
         return false;
      }
   }

   public boolean playerIsTooFarAwayToEdit(UUID uuid) {
      Player playerByUuid = super.level.getPlayerByUUID(uuid);
      return playerByUuid == null || !playerByUuid.isWithinBlockInteractionRange(this.getBlockPos(), 4.0);
   }

   public static void tick(Level level, BlockPos pos, BlockState state, SignBlockEntity sign) {
      UUID playerWhoMayEdit = sign.getPlayerWhoMayEdit();
      if (playerWhoMayEdit != null) {
         sign.clearInvalidPlayerWhoMayEdit(sign, level, playerWhoMayEdit);
      }
   }

   private void clearInvalidPlayerWhoMayEdit(SignBlockEntity sign, Level level, UUID uuid) {
      if (sign.playerIsTooFarAwayToEdit(uuid)) {
         sign.setAllowedPlayerEditor(null);
      }
   }

   public SoundEvent getSignInteractionFailedSoundEvent() {
      return SoundEvents.WAXED_SIGN_INTERACT_FAIL;
   }
}
