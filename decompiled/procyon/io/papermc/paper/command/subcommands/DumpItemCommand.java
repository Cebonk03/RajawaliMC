// 
// Decompiled by Procyon v0.6.0
// 

package io.papermc.paper.command.subcommands;

import net.kyori.adventure.text.ComponentBuilder;
import io.papermc.paper.command.CommandUtil;
import net.minecraft.nbt.SnbtPrinterTagVisitor;
import io.papermc.paper.adventure.PaperAdventure;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.core.component.TypedDataComponent;
import java.util.Optional;
import java.util.Iterator;
import java.util.List;
import net.minecraft.resources.RegistryOps;
import net.minecraft.core.RegistryAccess;
import net.minecraft.core.component.DataComponentMap;
import net.minecraft.core.component.DataComponentPatch;
import java.util.Set;
import net.minecraft.world.item.ItemStack;
import net.kyori.adventure.text.event.ClickEvent;
import net.kyori.adventure.text.format.TextDecoration;
import net.kyori.adventure.text.TextComponent;
import net.kyori.adventure.text.JoinConfiguration;
import java.util.function.Consumer;
import java.util.Objects;
import net.kyori.adventure.text.ComponentLike;
import java.util.ArrayList;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.Tag;
import com.mojang.serialization.DynamicOps;
import net.minecraft.nbt.NbtOps;
import org.bukkit.craftbukkit.CraftServer;
import java.util.Collection;
import java.util.function.Function;
import java.util.Map;
import java.util.Collections;
import net.minecraft.core.component.DataComponentType;
import java.util.IdentityHashMap;
import net.kyori.adventure.text.format.TextColor;
import net.kyori.adventure.text.format.NamedTextColor;
import net.minecraft.resources.ResourceKey;
import net.kyori.adventure.text.Component;
import org.bukkit.craftbukkit.inventory.CraftItemStack;
import org.bukkit.entity.Player;
import org.bukkit.command.CommandSender;
import org.checkerframework.checker.nullness.qual.NonNull;
import org.checkerframework.framework.qual.DefaultQualifier;
import io.papermc.paper.command.PaperSubcommand;

@DefaultQualifier(NonNull.class)
public final class DumpItemCommand implements PaperSubcommand
{
    @Override
    public boolean execute(final CommandSender sender, final String subCommand, final String[] args) {
        this.doDumpItem(sender, args.length > 0 && "all".equals(args[0]));
        return true;
    }
    
    private void doDumpItem(final CommandSender sender, final boolean includeAllComponents) {
        if (sender instanceof final Player player) {
            final ItemStack itemStack = CraftItemStack.asNMSCopy(player.getInventory().getItemInMainHand());
            final TextComponent.Builder visualOutput = Component.text();
            final StringBuilder itemCommandBuilder = new StringBuilder();
            final String itemName = itemStack.getItemHolder().unwrapKey().orElseThrow().identifier().toString();
            itemCommandBuilder.append(itemName);
            visualOutput.append(Component.text(itemName, NamedTextColor.YELLOW));
            final Set<DataComponentType<?>> referencedComponentTypes = Collections.newSetFromMap(new IdentityHashMap<DataComponentType<?>, Boolean>());
            final DataComponentPatch patch = itemStack.getComponentsPatch();
            referencedComponentTypes.addAll((Collection<? extends DataComponentType<?>>)patch.entrySet().stream().map((Function<? super Object, ?>)Map.Entry::getKey).toList());
            final DataComponentMap prototype = itemStack.getItem().components();
            if (includeAllComponents) {
                referencedComponentTypes.addAll(prototype.keySet());
            }
            final RegistryAccess.Frozen access = ((CraftServer)sender.getServer()).getServer().registryAccess();
            final RegistryOps<Tag> ops = access.createSerializationContext((DynamicOps<Tag>)NbtOps.INSTANCE);
            final Registry<DataComponentType<?>> registry = access.lookupOrThrow((ResourceKey<? extends Registry<? extends DataComponentType<?>>>)Registries.DATA_COMPONENT_TYPE);
            final List<ComponentLike> componentComponents = new ArrayList<ComponentLike>();
            final List<String> commandComponents = new ArrayList<String>();
            for (DataComponentType<?> type : referencedComponentTypes) {
                final String path = registry.getResourceKey(type).orElseThrow().identifier().getPath();
                final Optional<?> patchedValue = patch.get(type);
                final TypedDataComponent<?> prototypeValue = prototype.getTyped(type);
                if (patchedValue != null) {
                    if (patchedValue.isEmpty()) {
                        componentComponents.add(((ComponentBuilder<C, ComponentLike>)Component.text()).append(Component.text('!', NamedTextColor.RED), Component.text(path, NamedTextColor.AQUA)));
                        commandComponents.add("!" + path);
                    }
                    else {
                        final Tag serialized = type.codecOrThrow().encodeStart(ops, patchedValue.get()).getOrThrow();
                        final List<ComponentLike> obj = componentComponents;
                        Objects.requireNonNull((ArrayList)obj);
                        final Consumer<Object> visualOutput2 = (Consumer<Object>)obj::add;
                        final List<String> obj2 = commandComponents;
                        Objects.requireNonNull((ArrayList)obj2);
                        writeComponentValue((Consumer<Component>)visualOutput2, (Consumer<String>)obj2::add, path, serialized);
                    }
                }
                else {
                    if (!includeAllComponents || prototypeValue == null) {
                        continue;
                    }
                    final Tag serialized = prototypeValue.encodeValue(ops).getOrThrow();
                    final List<ComponentLike> obj3 = componentComponents;
                    Objects.requireNonNull((ArrayList)obj3);
                    final Consumer<Object> visualOutput3 = (Consumer<Object>)obj3::add;
                    final List<String> obj4 = commandComponents;
                    Objects.requireNonNull((ArrayList)obj4);
                    writeComponentValue((Consumer<Component>)visualOutput3, (Consumer<String>)obj4::add, path, serialized);
                }
            }
            if (!componentComponents.isEmpty()) {
                visualOutput.append(Component.text("[", TextColor.color(8982734)), Component.join(JoinConfiguration.separator(Component.text(",", NamedTextColor.GRAY)), componentComponents), Component.text("]", TextColor.color(8982734)));
                itemCommandBuilder.append("[").append(String.join(",", commandComponents)).append("]");
            }
            player.sendMessage(((ComponentBuilder<TextComponent, B>)visualOutput).build().compact());
            final Component copyMsg = Component.text("Click to copy item definition to clipboard for use with /give", NamedTextColor.GRAY, TextDecoration.ITALIC);
            sender.sendMessage(copyMsg.clickEvent(ClickEvent.copyToClipboard(itemCommandBuilder.toString())));
            return;
        }
        sender.sendMessage("Only players can use this command");
    }
    
    private static void writeComponentValue(final Consumer<Component> visualOutput, final Consumer<String> commandOutput, final String path, final Tag serialized) {
        visualOutput.accept(Component.textOfChildren(Component.text(path, TextColor.color(16744407)), Component.text("=", NamedTextColor.WHITE), PaperAdventure.asAdventure(NbtUtils.toPrettyComponent(serialized))));
        commandOutput.accept(path + "=" + new SnbtPrinterTagVisitor("", 0, new ArrayList<String>()).visit(serialized));
    }
    
    @Override
    public List<String> tabComplete(final CommandSender sender, final String subCommand, final String[] args) {
        if (args.length == 1) {
            return CommandUtil.getListMatchingLast(sender, args, "all");
        }
        return Collections.emptyList();
    }
}
