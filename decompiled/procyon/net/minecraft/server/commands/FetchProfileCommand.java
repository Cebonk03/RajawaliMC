// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.server.commands;

import com.mojang.brigadier.exceptions.CommandSyntaxException;
import net.minecraft.network.chat.Style;
import net.minecraft.nbt.Tag;
import com.mojang.serialization.DataResult;
import java.util.UUID;
import java.util.Optional;
import net.minecraft.server.players.ProfileResolver;
import net.minecraft.server.MinecraftServer;
import net.minecraft.util.Util;
import net.minecraft.network.chat.MutableComponent;
import java.util.Collection;
import net.minecraft.network.chat.ComponentUtils;
import net.minecraft.network.chat.CommonComponents;
import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.ClickEvent;
import net.minecraft.network.chat.ComponentSerialization;
import net.minecraft.network.chat.contents.objects.ObjectInfo;
import net.minecraft.network.chat.contents.objects.PlayerSprite;
import com.mojang.serialization.DynamicOps;
import net.minecraft.nbt.NbtOps;
import net.minecraft.world.item.component.ResolvableProfile;
import net.minecraft.network.chat.Component;
import com.mojang.authlib.GameProfile;
import net.minecraft.commands.arguments.UuidArgument;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.arguments.ArgumentType;
import com.mojang.brigadier.arguments.StringArgumentType;
import java.util.function.Predicate;
import net.minecraft.commands.Commands;
import com.mojang.brigadier.builder.ArgumentBuilder;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import net.minecraft.commands.CommandSourceStack;
import com.mojang.brigadier.CommandDispatcher;

public class FetchProfileCommand
{
    public static void register(final CommandDispatcher<CommandSourceStack> dispatcher) {
        dispatcher.register((LiteralArgumentBuilder<CommandSourceStack>)Commands.literal("fetchprofile").requires((Predicate<CommandSourceStack>)Commands.hasPermission(Commands.LEVEL_GAMEMASTERS)).then(Commands.literal("name").then(Commands.argument("name", (ArgumentType<Object>)StringArgumentType.greedyString()).executes(context -> resolveName(context.getSource(), StringArgumentType.getString(context, "name"))))).then(Commands.literal("id").then(Commands.argument("id", (ArgumentType<Object>)UuidArgument.uuid()).executes(context -> resolveId(context.getSource(), UuidArgument.getUuid(context, "id"))))));
    }
    
    private static void reportResolvedProfile(final CommandSourceStack source, final GameProfile profile, final String successKey, final Component resolved) {
        final ResolvableProfile resolvableProfile = ResolvableProfile.createResolved(profile);
        ResolvableProfile.CODEC.encodeStart((DynamicOps<Object>)NbtOps.INSTANCE, resolvableProfile).ifSuccess(tag -> {
            final String string = tag.toString();
            final MutableComponent mutableComponent = Component.object(new PlayerSprite(resolvableProfile, true));
            ComponentSerialization.CODEC.encodeStart((DynamicOps<Object>)NbtOps.INSTANCE, mutableComponent).ifSuccess(tag1 -> {
                final String string2 = tag1.toString();
                source.sendSuccess(() -> {
                    final Component component = ComponentUtils.formatList(List.of(Component.translatable("commands.fetchprofile.copy_component").withStyle(style -> style.withClickEvent(new ClickEvent.CopyToClipboard(string))), Component.translatable("commands.fetchprofile.give_item").withStyle(style -> style.withClickEvent(new ClickEvent.RunCommand("give @s minecraft:player_head[profile=" + string))), Component.translatable("commands.fetchprofile.summon_mannequin").withStyle(style -> style.withClickEvent(new ClickEvent.RunCommand("summon minecraft:mannequin ~ ~ ~ {profile:" + string))), Component.translatable("commands.fetchprofile.copy_text", mutableComponent.withStyle(ChatFormatting.WHITE)).withStyle(style -> style.withClickEvent(new ClickEvent.CopyToClipboard(string1)))), CommonComponents.SPACE, mutableComponent1 -> ComponentUtils.wrapInSquareBrackets(mutableComponent1.withStyle(ChatFormatting.GREEN)));
                    return Component.translatable(successKey, resolved, component);
                }, false);
            }).ifError(error -> source.sendFailure(Component.translatable("commands.fetchprofile.failed_to_serialize", error.message())));
        }).ifError(error -> source.sendFailure(Component.translatable("commands.fetchprofile.failed_to_serialize", error.message())));
    }
    
    private static int resolveName(final CommandSourceStack source, final String name) {
        final MinecraftServer server = source.getServer();
        final ProfileResolver profileResolver = server.services().profileResolver();
        Util.nonCriticalIoPool().execute(() -> {
            final Component component = Component.literal(name);
            final Optional<GameProfile> optional = profileResolver.fetchByName(name);
            server.execute(() -> optional.ifPresentOrElse(gameProfile -> reportResolvedProfile(source, gameProfile, "commands.fetchprofile.name.success", component), () -> source.sendFailure(Component.translatable("commands.fetchprofile.name.failure", component))));
            return;
        });
        return 1;
    }
    
    private static int resolveId(final CommandSourceStack source, final UUID id) {
        final MinecraftServer server = source.getServer();
        final ProfileResolver profileResolver = server.services().profileResolver();
        Util.nonCriticalIoPool().execute(() -> {
            final Component component = Component.translationArg(id);
            final Optional<GameProfile> optional = profileResolver.fetchById(id);
            server.execute(() -> optional.ifPresentOrElse(gameProfile -> reportResolvedProfile(source, gameProfile, "commands.fetchprofile.id.success", component), () -> source.sendFailure(Component.translatable("commands.fetchprofile.id.failure", component))));
            return;
        });
        return 1;
    }
}
