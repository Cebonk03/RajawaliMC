package io.papermc.paper.command.subcommands;

import com.mojang.serialization.Codec;
import io.papermc.paper.adventure.PaperAdventure;
import io.papermc.paper.command.CommandUtil;
import io.papermc.paper.command.PaperSubcommand;
import java.util.ArrayList;
import java.util.Collections;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.Map.Entry;
import java.util.function.Consumer;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.ComponentLike;
import net.kyori.adventure.text.JoinConfiguration;
import net.kyori.adventure.text.TextComponent;
import net.kyori.adventure.text.event.ClickEvent;
import net.kyori.adventure.text.format.NamedTextColor;
import net.kyori.adventure.text.format.TextColor;
import net.kyori.adventure.text.format.TextDecoration;
import net.minecraft.core.Registry;
import net.minecraft.core.RegistryAccess;
import net.minecraft.core.component.DataComponentMap;
import net.minecraft.core.component.DataComponentPatch;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.component.TypedDataComponent;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.NbtOps;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.nbt.SnbtPrinterTagVisitor;
import net.minecraft.nbt.Tag;
import net.minecraft.resources.RegistryOps;
import net.minecraft.world.item.ItemStack;
import org.bukkit.command.CommandSender;
import org.bukkit.craftbukkit.CraftServer;
import org.bukkit.craftbukkit.inventory.CraftItemStack;
import org.bukkit.entity.Player;
import org.checkerframework.checker.nullness.qual.NonNull;
import org.checkerframework.framework.qual.DefaultQualifier;

@DefaultQualifier(NonNull.class)
public final class DumpItemCommand implements PaperSubcommand {
   @Override
   public boolean execute(CommandSender sender, String subCommand, String[] args) {
      this.doDumpItem(sender, args.length > 0 && "all".equals(args[0]));
      return true;
   }

   private void doDumpItem(CommandSender sender, boolean includeAllComponents) {
      if (sender instanceof Player player) {
         ItemStack itemStack = CraftItemStack.asNMSCopy(player.getInventory().getItemInMainHand());
         TextComponent.Builder visualOutput = Component.text();
         StringBuilder itemCommandBuilder = new StringBuilder();
         String itemName = itemStack.getItemHolder().unwrapKey().orElseThrow().identifier().toString();
         itemCommandBuilder.append(itemName);
         visualOutput.append(Component.text(itemName, NamedTextColor.YELLOW));
         Set referencedComponentTypes = Collections.newSetFromMap(new IdentityHashMap());
         DataComponentPatch patch = itemStack.getComponentsPatch();
         referencedComponentTypes.addAll(patch.entrySet().stream().map(Entry::getKey).toList());
         DataComponentMap prototype = itemStack.getItem().components();
         if (includeAllComponents) {
            referencedComponentTypes.addAll(prototype.keySet());
         }

         RegistryAccess.Frozen access = ((CraftServer)sender.getServer()).getServer().registryAccess();
         RegistryOps<Tag> ops = access.createSerializationContext(NbtOps.INSTANCE);
         Registry<DataComponentType<?>> registry = access.lookupOrThrow(Registries.DATA_COMPONENT_TYPE);
         List<ComponentLike> componentComponents = new ArrayList<>();
         List<String> commandComponents = new ArrayList<>();

         for (DataComponentType<?> type : referencedComponentTypes) {
            String path = registry.getResourceKey(type).orElseThrow().identifier().getPath();
            Optional<?> patchedValue = patch.get(type);
            TypedDataComponent<?> prototypeValue = prototype.getTyped(type);
            if (patchedValue != null) {
               if (patchedValue.isEmpty()) {
                  componentComponents.add(Component.text().append(Component.text('!', NamedTextColor.RED), Component.text(path, NamedTextColor.AQUA)));
                  commandComponents.add("!" + path);
               } else {
                  Tag serialized = ((Codec<Object>)type.codecOrThrow()).encodeStart(ops, patchedValue.get()).getOrThrow();
                  writeComponentValue(componentComponents::add, commandComponents::add, path, serialized);
               }
            } else if (includeAllComponents && prototypeValue != null) {
               Tag serialized = prototypeValue.encodeValue(ops).getOrThrow();
               writeComponentValue(componentComponents::add, commandComponents::add, path, serialized);
            }
         }

         if (!componentComponents.isEmpty()) {
            visualOutput.append(
               Component.text("[", TextColor.color(8982734)),
               Component.join(JoinConfiguration.separator(Component.text(",", NamedTextColor.GRAY)), componentComponents),
               Component.text("]", TextColor.color(8982734))
            );
            itemCommandBuilder.append("[").append(String.join(",", commandComponents)).append("]");
         }

         player.sendMessage(visualOutput.build().compact());
         Component copyMsg = Component.text("Click to copy item definition to clipboard for use with /give", NamedTextColor.GRAY, TextDecoration.ITALIC);
         sender.sendMessage(copyMsg.clickEvent(ClickEvent.copyToClipboard(itemCommandBuilder.toString())));
      } else {
         sender.sendMessage("Only players can use this command");
      }
   }

   private static void writeComponentValue(Consumer<Component> visualOutput, Consumer<String> commandOutput, String path, Tag serialized) {
      visualOutput.accept(
         Component.textOfChildren(
            Component.text(path, TextColor.color(16744407)),
            Component.text("=", NamedTextColor.WHITE),
            PaperAdventure.asAdventure(NbtUtils.toPrettyComponent(serialized))
         )
      );
      commandOutput.accept(path + "=" + new SnbtPrinterTagVisitor("", 0, new ArrayList<>()).visit(serialized));
   }

   @Override
   public List<String> tabComplete(CommandSender sender, String subCommand, String[] args) {
      return args.length == 1 ? CommandUtil.getListMatchingLast(sender, args, "all") : Collections.emptyList();
   }
}
