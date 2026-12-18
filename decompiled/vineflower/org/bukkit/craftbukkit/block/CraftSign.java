package org.bukkit.craftbukkit.block;

import com.google.common.base.Preconditions;
import io.papermc.paper.adventure.PaperAdventure;
import io.papermc.paper.event.player.PlayerOpenSignEvent;
import java.util.List;
import java.util.UUID;
import net.kyori.adventure.text.Component;
import net.minecraft.world.level.block.entity.SignBlockEntity;
import org.bukkit.Bukkit;
import org.bukkit.DyeColor;
import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.block.Sign;
import org.bukkit.block.sign.Side;
import org.bukkit.block.sign.SignSide;
import org.bukkit.craftbukkit.block.sign.CraftSignSide;
import org.bukkit.craftbukkit.entity.CraftPlayer;
import org.bukkit.craftbukkit.event.CraftEventFactory;
import org.bukkit.craftbukkit.util.CraftChatMessage;
import org.bukkit.entity.Player;
import org.bukkit.event.player.PlayerSignOpenEvent;
import org.checkerframework.checker.nullness.qual.MonotonicNonNull;
import org.jetbrains.annotations.NotNull;

public class CraftSign<T extends SignBlockEntity> extends CraftBlockEntityState<T> implements Sign {
   private @MonotonicNonNull CraftSignSide front;
   private @MonotonicNonNull CraftSignSide back;

   public CraftSign(World world, T blockEntity) {
      super(world, blockEntity);
   }

   protected CraftSign(CraftSign<T> state, Location location) {
      super(state, location);
   }

   protected void load(T blockEntity) {
      super.load(blockEntity);
      this.front = new CraftSignSide(blockEntity.getFrontText());
      this.back = new CraftSignSide(blockEntity.getBackText());
   }

   @Override
   public @NotNull List<Component> lines() {
      return this.front.lines();
   }

   @Override
   public @NotNull Component line(int index) {
      return this.front.line(index);
   }

   @Override
   public void line(int index, @NotNull Component line) {
      this.front.line(index, line);
   }

   @Override
   public String[] getLines() {
      return this.front.getLines();
   }

   @Override
   public String getLine(int index) throws IndexOutOfBoundsException {
      return this.front.getLine(index);
   }

   @Override
   public void setLine(int index, String line) throws IndexOutOfBoundsException {
      this.front.setLine(index, line);
   }

   @Override
   public boolean isEditable() {
      return !this.isWaxed();
   }

   @Override
   public void setEditable(boolean editable) {
      this.setWaxed(!editable);
   }

   @Override
   public boolean isWaxed() {
      return this.getSnapshot().isWaxed();
   }

   @Override
   public void setWaxed(boolean waxed) {
      this.getSnapshot().setWaxed(waxed);
   }

   @Override
   public boolean isGlowingText() {
      return this.front.isGlowingText();
   }

   @Override
   public void setGlowingText(boolean glowing) {
      this.front.setGlowingText(glowing);
   }

   @NotNull
   @Override
   public SignSide getSide(Side side) {
      Preconditions.checkArgument(side != null, "side == null");
      switch (side) {
         case FRONT:
            return this.front;
         case BACK:
            return this.back;
         default:
            throw new IllegalArgumentException();
      }
   }

   @Override
   public SignSide getTargetSide(Player player) {
      this.ensureNoWorldGeneration();
      Preconditions.checkArgument(player != null, "player cannot be null");
      return this.getSnapshot().isFacingFrontText(((CraftPlayer)player).getHandle()) ? this.front : this.back;
   }

   @Override
   public Player getAllowedEditor() {
      this.ensureNoWorldGeneration();
      UUID id = this.getBlockEntity().getPlayerWhoMayEdit();
      return id == null ? null : Bukkit.getPlayer(id);
   }

   @Override
   public DyeColor getColor() {
      return this.front.getColor();
   }

   @Override
   public void setColor(DyeColor color) {
      this.front.setColor(color);
   }

   public void applyTo(T blockEntity) {
      this.getSnapshot().setText(this.front.applyLegacyStringToSignSide(), true);
      this.getSnapshot().setText(this.back.applyLegacyStringToSignSide(), false);
      super.applyTo(blockEntity);
   }

   public CraftSign<T> copy() {
      return new CraftSign<>(this, null);
   }

   public CraftSign<T> copy(Location location) {
      return new CraftSign<>(this, location);
   }

   public static void openSign(Sign sign, Player player, Side side) {
      Preconditions.checkArgument(sign != null, "sign == null");
      Preconditions.checkArgument(side != null, "side == null");
      Preconditions.checkArgument(sign.isPlaced(), "Sign must be placed");
      Preconditions.checkArgument(sign.getWorld() == player.getWorld(), "Sign must be in same world as Player");
      PlayerOpenSignEvent event = new PlayerOpenSignEvent(player, sign, side, PlayerOpenSignEvent.Cause.PLUGIN);
      if (event.callEvent()) {
         if (PlayerSignOpenEvent.getHandlerList().getRegisteredListeners().length <= 0
            || CraftEventFactory.callPlayerSignOpenEvent(player, sign, side, PlayerSignOpenEvent.Cause.PLUGIN)) {
            SignBlockEntity blockEntity = (SignBlockEntity)((CraftSign)sign).getBlockEntity();
            blockEntity.setAllowedPlayerEditor(player.getUniqueId());
            ((CraftPlayer)player).getHandle().openTextEdit(blockEntity, Side.FRONT == side);
         }
      }
   }

   public static net.minecraft.network.chat.Component[] sanitizeLines(List<? extends Component> lines) {
      net.minecraft.network.chat.Component[] components = new net.minecraft.network.chat.Component[4];

      for (int i = 0; i < 4; i++) {
         if (i < lines.size() && lines.get(i) != null) {
            components[i] = PaperAdventure.asVanilla(lines.get(i));
         } else {
            components[i] = net.minecraft.network.chat.Component.literal("");
         }
      }

      return components;
   }

   @Override
   public UUID getAllowedEditorUniqueId() {
      this.ensureNoWorldGeneration();
      return this.getBlockEntity().getPlayerWhoMayEdit();
   }

   @Override
   public void setAllowedEditorUniqueId(UUID uuid) {
      this.ensureNoWorldGeneration();
      this.getBlockEntity().setAllowedPlayerEditor(uuid);
   }

   @Override
   public Side getInteractableSideFor(double x, double z) {
      this.requirePlaced();
      return this.getSnapshot().isFacingFrontText(x, z) ? Side.FRONT : Side.BACK;
   }

   public static net.minecraft.network.chat.Component[] sanitizeLines(String[] lines) {
      net.minecraft.network.chat.Component[] components = new net.minecraft.network.chat.Component[4];

      for (int i = 0; i < 4; i++) {
         if (i < lines.length && lines[i] != null) {
            components[i] = CraftChatMessage.fromString(lines[i])[0];
         } else {
            components[i] = net.minecraft.network.chat.Component.empty();
         }
      }

      return components;
   }

   public static String[] revertComponents(net.minecraft.network.chat.Component[] components) {
      String[] lines = new String[components.length];

      for (int i = 0; i < lines.length; i++) {
         lines[i] = revertComponent(components[i]);
      }

      return lines;
   }

   private static String revertComponent(net.minecraft.network.chat.Component component) {
      return CraftChatMessage.fromComponent(component);
   }
}
