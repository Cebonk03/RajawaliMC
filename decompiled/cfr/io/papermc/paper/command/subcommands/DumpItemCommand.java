/*
 * Decompiled with CFR 0.152.
 */
package io.papermc.paper.command.subcommands;

import io.papermc.paper.adventure.PaperAdventure;
import io.papermc.paper.command.CommandUtil;
import io.papermc.paper.command.PaperSubcommand;
import java.lang.invoke.CallSite;
import java.util.ArrayList;
import java.util.Collections;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.function.Consumer;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.JoinConfiguration;
import net.kyori.adventure.text.TextComponent;
import net.kyori.adventure.text.event.ClickEvent;
import net.kyori.adventure.text.format.NamedTextColor;
import net.kyori.adventure.text.format.TextColor;
import net.kyori.adventure.text.format.TextDecoration;
import net.minecraft.core.HolderLookup;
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
import org.checkerframework.checker.nullness.qual.Nullable;
import org.checkerframework.framework.qual.DefaultQualifier;

@DefaultQualifier(value=NonNull.class)
public final class DumpItemCommand
implements PaperSubcommand {
    private static transient /* synthetic */ String ODoUYEDJtg = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    @Override
    public boolean execute(CommandSender sender, String subCommand, String[] args) {
        this.doDumpItem(sender, args.length > 0 && "all".equals(args[0]));
        return true;
    }

    private void doDumpItem(CommandSender sender, boolean includeAllComponents) {
        if (!(sender instanceof Player)) {
            sender.sendMessage("Only players can use this command");
            return;
        }
        Player player = (Player)sender;
        ItemStack itemStack = CraftItemStack.asNMSCopy(player.getInventory().getItemInMainHand());
        TextComponent.Builder visualOutput = Component.text();
        StringBuilder itemCommandBuilder = new StringBuilder();
        String itemName = itemStack.getItemHolder().unwrapKey().orElseThrow().identifier().toString();
        itemCommandBuilder.append(itemName);
        visualOutput.append((Component)Component.text(itemName, (TextColor)NamedTextColor.YELLOW));
        Set<DataComponentType> referencedComponentTypes = Collections.newSetFromMap(new IdentityHashMap());
        DataComponentPatch patch = itemStack.getComponentsPatch();
        referencedComponentTypes.addAll(patch.entrySet().stream().map(Map.Entry::getKey).toList());
        DataComponentMap prototype = itemStack.getItem().components();
        if (includeAllComponents) {
            referencedComponentTypes.addAll(prototype.keySet());
        }
        RegistryAccess.Frozen access = ((CraftServer)sender.getServer()).getServer().registryAccess();
        RegistryOps<Tag> ops = access.createSerializationContext(NbtOps.INSTANCE);
        HolderLookup.RegistryLookup registry = access.lookupOrThrow(Registries.DATA_COMPONENT_TYPE);
        ArrayList componentComponents = new ArrayList();
        ArrayList<CallSite> commandComponents = new ArrayList<CallSite>();
        for (DataComponentType type : referencedComponentTypes) {
            Tag serialized;
            String path = registry.getResourceKey(type).orElseThrow().identifier().getPath();
            @Nullable Optional<T> patchedValue = patch.get(type);
            @Nullable TypedDataComponent<T> prototypeValue = prototype.getTyped(type);
            if (patchedValue != null) {
                if (patchedValue.isEmpty()) {
                    componentComponents.add(Component.text().append(Component.text('!', (TextColor)NamedTextColor.RED), Component.text(path, (TextColor)NamedTextColor.AQUA)));
                    commandComponents.add((CallSite)((Object)("!" + path)));
                    continue;
                }
                serialized = type.codecOrThrow().encodeStart(ops, (Tag)patchedValue.get()).getOrThrow();
                DumpItemCommand.writeComponentValue(componentComponents::add, commandComponents::add, path, serialized);
                continue;
            }
            if (!includeAllComponents || prototypeValue == null) continue;
            serialized = prototypeValue.encodeValue(ops).getOrThrow();
            DumpItemCommand.writeComponentValue(componentComponents::add, commandComponents::add, path, serialized);
        }
        if (!componentComponents.isEmpty()) {
            visualOutput.append(Component.text("[", TextColor.color(8982734)), Component.join(JoinConfiguration.separator(Component.text(",", (TextColor)NamedTextColor.GRAY)), componentComponents), Component.text("]", TextColor.color(8982734)));
            itemCommandBuilder.append("[").append(String.join((CharSequence)",", commandComponents)).append("]");
        }
        player.sendMessage(((TextComponent)visualOutput.build()).compact());
        TextComponent copyMsg = Component.text("Click to copy item definition to clipboard for use with /give", (TextColor)NamedTextColor.GRAY, TextDecoration.ITALIC);
        sender.sendMessage(copyMsg.clickEvent(ClickEvent.copyToClipboard(itemCommandBuilder.toString())));
    }

    private static void writeComponentValue(Consumer<Component> visualOutput, Consumer<String> commandOutput, String path, Tag serialized) {
        visualOutput.accept(Component.textOfChildren(Component.text(path, TextColor.color(0xFF7FD7)), Component.text("=", (TextColor)NamedTextColor.WHITE), PaperAdventure.asAdventure(NbtUtils.toPrettyComponent(serialized))));
        commandOutput.accept(path + "=" + new SnbtPrinterTagVisitor("", 0, new ArrayList<String>()).visit(serialized));
    }

    @Override
    public List<String> tabComplete(CommandSender sender, String subCommand, String[] args) {
        if (args.length == 1) {
            return CommandUtil.getListMatchingLast(sender, args, "all");
        }
        return Collections.emptyList();
    }
}

