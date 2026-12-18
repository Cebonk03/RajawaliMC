/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.server.commands;

import com.google.common.collect.Lists;
import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.BoolArgumentType;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.builder.ArgumentBuilder;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.builder.RequiredArgumentBuilder;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.exceptions.SimpleCommandExceptionType;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import net.minecraft.ChatFormatting;
import net.minecraft.commands.CommandBuildContext;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.ColorArgument;
import net.minecraft.commands.arguments.ComponentArgument;
import net.minecraft.commands.arguments.ScoreHolderArgument;
import net.minecraft.commands.arguments.TeamArgument;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.ComponentUtils;
import net.minecraft.server.ServerScoreboard;
import net.minecraft.world.scores.PlayerTeam;
import net.minecraft.world.scores.ScoreHolder;
import net.minecraft.world.scores.Scoreboard;
import net.minecraft.world.scores.Team;

public class TeamCommand {
    private static final SimpleCommandExceptionType ERROR_TEAM_ALREADY_EXISTS = new SimpleCommandExceptionType(Component.translatable("commands.team.add.duplicate"));
    private static final SimpleCommandExceptionType ERROR_TEAM_ALREADY_EMPTY = new SimpleCommandExceptionType(Component.translatable("commands.team.empty.unchanged"));
    private static final SimpleCommandExceptionType ERROR_TEAM_ALREADY_NAME = new SimpleCommandExceptionType(Component.translatable("commands.team.option.name.unchanged"));
    private static final SimpleCommandExceptionType ERROR_TEAM_ALREADY_COLOR = new SimpleCommandExceptionType(Component.translatable("commands.team.option.color.unchanged"));
    private static final SimpleCommandExceptionType ERROR_TEAM_ALREADY_FRIENDLYFIRE_ENABLED = new SimpleCommandExceptionType(Component.translatable("commands.team.option.friendlyfire.alreadyEnabled"));
    private static final SimpleCommandExceptionType ERROR_TEAM_ALREADY_FRIENDLYFIRE_DISABLED = new SimpleCommandExceptionType(Component.translatable("commands.team.option.friendlyfire.alreadyDisabled"));
    private static final SimpleCommandExceptionType ERROR_TEAM_ALREADY_FRIENDLYINVISIBLES_ENABLED = new SimpleCommandExceptionType(Component.translatable("commands.team.option.seeFriendlyInvisibles.alreadyEnabled"));
    private static final SimpleCommandExceptionType ERROR_TEAM_ALREADY_FRIENDLYINVISIBLES_DISABLED = new SimpleCommandExceptionType(Component.translatable("commands.team.option.seeFriendlyInvisibles.alreadyDisabled"));
    private static final SimpleCommandExceptionType ERROR_TEAM_NAMETAG_VISIBLITY_UNCHANGED = new SimpleCommandExceptionType(Component.translatable("commands.team.option.nametagVisibility.unchanged"));
    private static final SimpleCommandExceptionType ERROR_TEAM_DEATH_MESSAGE_VISIBLITY_UNCHANGED = new SimpleCommandExceptionType(Component.translatable("commands.team.option.deathMessageVisibility.unchanged"));
    private static final SimpleCommandExceptionType ERROR_TEAM_COLLISION_UNCHANGED = new SimpleCommandExceptionType(Component.translatable("commands.team.option.collisionRule.unchanged"));
    private static transient /* synthetic */ String KRcgotSnUH = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    public static void register(CommandDispatcher<CommandSourceStack> dispatcher, CommandBuildContext context) {
        dispatcher.register((LiteralArgumentBuilder)((LiteralArgumentBuilder)((LiteralArgumentBuilder)((LiteralArgumentBuilder)((LiteralArgumentBuilder)((LiteralArgumentBuilder)((LiteralArgumentBuilder)((LiteralArgumentBuilder)Commands.literal("team").requires(Commands.hasPermission(Commands.LEVEL_GAMEMASTERS))).then(((LiteralArgumentBuilder)Commands.literal("list").executes(commandContext -> TeamCommand.listTeams((CommandSourceStack)commandContext.getSource()))).then(Commands.argument("team", TeamArgument.team()).executes(context1 -> TeamCommand.listMembers((CommandSourceStack)context1.getSource(), TeamArgument.getTeam(context1, "team")))))).then(Commands.literal("add").then((ArgumentBuilder<CommandSourceStack, ?>)((RequiredArgumentBuilder)Commands.argument("team", StringArgumentType.word()).executes(context1 -> TeamCommand.createTeam((CommandSourceStack)context1.getSource(), StringArgumentType.getString(context1, "team")))).then(Commands.argument("displayName", ComponentArgument.textComponent(context)).executes(context1 -> TeamCommand.createTeam((CommandSourceStack)context1.getSource(), StringArgumentType.getString(context1, "team"), ComponentArgument.getResolvedComponent(context1, "displayName"))))))).then(Commands.literal("remove").then((ArgumentBuilder<CommandSourceStack, ?>)Commands.argument("team", TeamArgument.team()).executes(context1 -> TeamCommand.deleteTeam((CommandSourceStack)context1.getSource(), TeamArgument.getTeam(context1, "team")))))).then(Commands.literal("empty").then((ArgumentBuilder<CommandSourceStack, ?>)Commands.argument("team", TeamArgument.team()).executes(context1 -> TeamCommand.emptyTeam((CommandSourceStack)context1.getSource(), TeamArgument.getTeam(context1, "team")))))).then(Commands.literal("join").then((ArgumentBuilder<CommandSourceStack, ?>)((RequiredArgumentBuilder)Commands.argument("team", TeamArgument.team()).executes(context1 -> TeamCommand.joinTeam((CommandSourceStack)context1.getSource(), TeamArgument.getTeam(context1, "team"), Collections.singleton(((CommandSourceStack)context1.getSource()).getEntityOrException())))).then(Commands.argument("members", ScoreHolderArgument.scoreHolders()).suggests(ScoreHolderArgument.SUGGEST_SCORE_HOLDERS).executes(context1 -> TeamCommand.joinTeam((CommandSourceStack)context1.getSource(), TeamArgument.getTeam(context1, "team"), ScoreHolderArgument.getNamesWithDefaultWildcard(context1, "members"))))))).then(Commands.literal("leave").then((ArgumentBuilder<CommandSourceStack, ?>)Commands.argument("members", ScoreHolderArgument.scoreHolders()).suggests(ScoreHolderArgument.SUGGEST_SCORE_HOLDERS).executes(context1 -> TeamCommand.leaveTeam((CommandSourceStack)context1.getSource(), ScoreHolderArgument.getNamesWithDefaultWildcard(context1, "members")))))).then(Commands.literal("modify").then((ArgumentBuilder<CommandSourceStack, ?>)((RequiredArgumentBuilder)((RequiredArgumentBuilder)((RequiredArgumentBuilder)((RequiredArgumentBuilder)((RequiredArgumentBuilder)((RequiredArgumentBuilder)((RequiredArgumentBuilder)((RequiredArgumentBuilder)Commands.argument("team", TeamArgument.team()).then((ArgumentBuilder<CommandSourceStack, ?>)Commands.literal("displayName").then((ArgumentBuilder<CommandSourceStack, ?>)Commands.argument("displayName", ComponentArgument.textComponent(context)).executes(context1 -> TeamCommand.setDisplayName((CommandSourceStack)context1.getSource(), TeamArgument.getTeam(context1, "team"), ComponentArgument.getResolvedComponent(context1, "displayName")))))).then(Commands.literal("color").then((ArgumentBuilder<CommandSourceStack, ?>)Commands.argument("value", ColorArgument.color()).executes(context1 -> TeamCommand.setColor((CommandSourceStack)context1.getSource(), TeamArgument.getTeam(context1, "team"), ColorArgument.getColor(context1, "value")))))).then(Commands.literal("friendlyFire").then((ArgumentBuilder<CommandSourceStack, ?>)Commands.argument("allowed", BoolArgumentType.bool()).executes(context1 -> TeamCommand.setFriendlyFire((CommandSourceStack)context1.getSource(), TeamArgument.getTeam(context1, "team"), BoolArgumentType.getBool(context1, "allowed")))))).then(Commands.literal("seeFriendlyInvisibles").then((ArgumentBuilder<CommandSourceStack, ?>)Commands.argument("allowed", BoolArgumentType.bool()).executes(context1 -> TeamCommand.setFriendlySight((CommandSourceStack)context1.getSource(), TeamArgument.getTeam(context1, "team"), BoolArgumentType.getBool(context1, "allowed")))))).then(((LiteralArgumentBuilder)((LiteralArgumentBuilder)((LiteralArgumentBuilder)Commands.literal("nametagVisibility").then((ArgumentBuilder<CommandSourceStack, ?>)Commands.literal("never").executes(context1 -> TeamCommand.setNametagVisibility((CommandSourceStack)context1.getSource(), TeamArgument.getTeam(context1, "team"), Team.Visibility.NEVER)))).then(Commands.literal("hideForOtherTeams").executes(context1 -> TeamCommand.setNametagVisibility((CommandSourceStack)context1.getSource(), TeamArgument.getTeam(context1, "team"), Team.Visibility.HIDE_FOR_OTHER_TEAMS)))).then(Commands.literal("hideForOwnTeam").executes(context1 -> TeamCommand.setNametagVisibility((CommandSourceStack)context1.getSource(), TeamArgument.getTeam(context1, "team"), Team.Visibility.HIDE_FOR_OWN_TEAM)))).then(Commands.literal("always").executes(context1 -> TeamCommand.setNametagVisibility((CommandSourceStack)context1.getSource(), TeamArgument.getTeam(context1, "team"), Team.Visibility.ALWAYS))))).then(((LiteralArgumentBuilder)((LiteralArgumentBuilder)((LiteralArgumentBuilder)Commands.literal("deathMessageVisibility").then((ArgumentBuilder<CommandSourceStack, ?>)Commands.literal("never").executes(context1 -> TeamCommand.setDeathMessageVisibility((CommandSourceStack)context1.getSource(), TeamArgument.getTeam(context1, "team"), Team.Visibility.NEVER)))).then(Commands.literal("hideForOtherTeams").executes(context1 -> TeamCommand.setDeathMessageVisibility((CommandSourceStack)context1.getSource(), TeamArgument.getTeam(context1, "team"), Team.Visibility.HIDE_FOR_OTHER_TEAMS)))).then(Commands.literal("hideForOwnTeam").executes(context1 -> TeamCommand.setDeathMessageVisibility((CommandSourceStack)context1.getSource(), TeamArgument.getTeam(context1, "team"), Team.Visibility.HIDE_FOR_OWN_TEAM)))).then(Commands.literal("always").executes(context1 -> TeamCommand.setDeathMessageVisibility((CommandSourceStack)context1.getSource(), TeamArgument.getTeam(context1, "team"), Team.Visibility.ALWAYS))))).then(((LiteralArgumentBuilder)((LiteralArgumentBuilder)((LiteralArgumentBuilder)Commands.literal("collisionRule").then((ArgumentBuilder<CommandSourceStack, ?>)Commands.literal("never").executes(context1 -> TeamCommand.setCollision((CommandSourceStack)context1.getSource(), TeamArgument.getTeam(context1, "team"), Team.CollisionRule.NEVER)))).then(Commands.literal("pushOwnTeam").executes(context1 -> TeamCommand.setCollision((CommandSourceStack)context1.getSource(), TeamArgument.getTeam(context1, "team"), Team.CollisionRule.PUSH_OWN_TEAM)))).then(Commands.literal("pushOtherTeams").executes(context1 -> TeamCommand.setCollision((CommandSourceStack)context1.getSource(), TeamArgument.getTeam(context1, "team"), Team.CollisionRule.PUSH_OTHER_TEAMS)))).then(Commands.literal("always").executes(context1 -> TeamCommand.setCollision((CommandSourceStack)context1.getSource(), TeamArgument.getTeam(context1, "team"), Team.CollisionRule.ALWAYS))))).then(Commands.literal("prefix").then((ArgumentBuilder<CommandSourceStack, ?>)Commands.argument("prefix", ComponentArgument.textComponent(context)).executes(context1 -> TeamCommand.setPrefix((CommandSourceStack)context1.getSource(), TeamArgument.getTeam(context1, "team"), ComponentArgument.getResolvedComponent(context1, "prefix")))))).then(Commands.literal("suffix").then((ArgumentBuilder<CommandSourceStack, ?>)Commands.argument("suffix", ComponentArgument.textComponent(context)).executes(context1 -> TeamCommand.setSuffix((CommandSourceStack)context1.getSource(), TeamArgument.getTeam(context1, "team"), ComponentArgument.getResolvedComponent(context1, "suffix"))))))));
    }

    private static Component getFirstMemberName(Collection<ScoreHolder> scores) {
        return scores.iterator().next().getFeedbackDisplayName();
    }

    private static int leaveTeam(CommandSourceStack source, Collection<ScoreHolder> players) {
        ServerScoreboard scoreboard = source.getServer().getScoreboard();
        for (ScoreHolder scoreHolder : players) {
            scoreboard.removePlayerFromTeam(scoreHolder.getScoreboardName());
        }
        if (players.size() == 1) {
            source.sendSuccess(() -> Component.translatable("commands.team.leave.success.single", TeamCommand.getFirstMemberName(players)), true);
        } else {
            source.sendSuccess(() -> Component.translatable("commands.team.leave.success.multiple", players.size()), true);
        }
        return players.size();
    }

    private static int joinTeam(CommandSourceStack source, PlayerTeam team, Collection<ScoreHolder> players) {
        ServerScoreboard scoreboard = source.getServer().getScoreboard();
        for (ScoreHolder scoreHolder : players) {
            ((Scoreboard)scoreboard).addPlayerToTeam(scoreHolder.getScoreboardName(), team);
        }
        if (players.size() == 1) {
            source.sendSuccess(() -> Component.translatable("commands.team.join.success.single", TeamCommand.getFirstMemberName(players), team.getFormattedDisplayName()), true);
        } else {
            source.sendSuccess(() -> Component.translatable("commands.team.join.success.multiple", players.size(), team.getFormattedDisplayName()), true);
        }
        return players.size();
    }

    private static int setNametagVisibility(CommandSourceStack source, PlayerTeam team, Team.Visibility visibility) throws CommandSyntaxException {
        if (team.getNameTagVisibility() == visibility) {
            throw ERROR_TEAM_NAMETAG_VISIBLITY_UNCHANGED.create();
        }
        team.setNameTagVisibility(visibility);
        source.sendSuccess(() -> Component.translatable("commands.team.option.nametagVisibility.success", team.getFormattedDisplayName(), visibility.getDisplayName()), true);
        return 0;
    }

    private static int setDeathMessageVisibility(CommandSourceStack source, PlayerTeam team, Team.Visibility visibility) throws CommandSyntaxException {
        if (team.getDeathMessageVisibility() == visibility) {
            throw ERROR_TEAM_DEATH_MESSAGE_VISIBLITY_UNCHANGED.create();
        }
        team.setDeathMessageVisibility(visibility);
        source.sendSuccess(() -> Component.translatable("commands.team.option.deathMessageVisibility.success", team.getFormattedDisplayName(), visibility.getDisplayName()), true);
        return 0;
    }

    private static int setCollision(CommandSourceStack source, PlayerTeam team, Team.CollisionRule rule) throws CommandSyntaxException {
        if (team.getCollisionRule() == rule) {
            throw ERROR_TEAM_COLLISION_UNCHANGED.create();
        }
        team.setCollisionRule(rule);
        source.sendSuccess(() -> Component.translatable("commands.team.option.collisionRule.success", team.getFormattedDisplayName(), rule.getDisplayName()), true);
        return 0;
    }

    private static int setFriendlySight(CommandSourceStack source, PlayerTeam team, boolean value) throws CommandSyntaxException {
        if (team.canSeeFriendlyInvisibles() == value) {
            if (value) {
                throw ERROR_TEAM_ALREADY_FRIENDLYINVISIBLES_ENABLED.create();
            }
            throw ERROR_TEAM_ALREADY_FRIENDLYINVISIBLES_DISABLED.create();
        }
        team.setSeeFriendlyInvisibles(value);
        source.sendSuccess(() -> Component.translatable("commands.team.option.seeFriendlyInvisibles." + (value ? "enabled" : "disabled"), team.getFormattedDisplayName()), true);
        return 0;
    }

    private static int setFriendlyFire(CommandSourceStack source, PlayerTeam team, boolean value) throws CommandSyntaxException {
        if (team.isAllowFriendlyFire() == value) {
            if (value) {
                throw ERROR_TEAM_ALREADY_FRIENDLYFIRE_ENABLED.create();
            }
            throw ERROR_TEAM_ALREADY_FRIENDLYFIRE_DISABLED.create();
        }
        team.setAllowFriendlyFire(value);
        source.sendSuccess(() -> Component.translatable("commands.team.option.friendlyfire." + (value ? "enabled" : "disabled"), team.getFormattedDisplayName()), true);
        return 0;
    }

    private static int setDisplayName(CommandSourceStack source, PlayerTeam team, Component value) throws CommandSyntaxException {
        if (team.getDisplayName().equals(value)) {
            throw ERROR_TEAM_ALREADY_NAME.create();
        }
        team.setDisplayName(value);
        source.sendSuccess(() -> Component.translatable("commands.team.option.name.success", team.getFormattedDisplayName()), true);
        return 0;
    }

    private static int setColor(CommandSourceStack source, PlayerTeam team, ChatFormatting value) throws CommandSyntaxException {
        if (team.getColor() == value) {
            throw ERROR_TEAM_ALREADY_COLOR.create();
        }
        team.setColor(value);
        source.sendSuccess(() -> Component.translatable("commands.team.option.color.success", team.getFormattedDisplayName(), value.getName()), true);
        return 0;
    }

    private static int emptyTeam(CommandSourceStack source, PlayerTeam team) throws CommandSyntaxException {
        ServerScoreboard scoreboard = source.getServer().getScoreboard();
        ArrayList<String> list = Lists.newArrayList(team.getPlayers());
        if (list.isEmpty()) {
            throw ERROR_TEAM_ALREADY_EMPTY.create();
        }
        for (String string : list) {
            ((Scoreboard)scoreboard).removePlayerFromTeam(string, team);
        }
        source.sendSuccess(() -> Component.translatable("commands.team.empty.success", list.size(), team.getFormattedDisplayName()), true);
        return list.size();
    }

    private static int deleteTeam(CommandSourceStack source, PlayerTeam team) {
        ServerScoreboard scoreboard = source.getServer().getScoreboard();
        scoreboard.removePlayerTeam(team);
        source.sendSuccess(() -> Component.translatable("commands.team.remove.success", team.getFormattedDisplayName()), true);
        return scoreboard.getPlayerTeams().size();
    }

    private static int createTeam(CommandSourceStack source, String name) throws CommandSyntaxException {
        return TeamCommand.createTeam(source, name, Component.literal(name));
    }

    private static int createTeam(CommandSourceStack source, String name, Component displayName) throws CommandSyntaxException {
        ServerScoreboard scoreboard = source.getServer().getScoreboard();
        if (scoreboard.getPlayerTeam(name) != null) {
            throw ERROR_TEAM_ALREADY_EXISTS.create();
        }
        PlayerTeam playerTeam = scoreboard.addPlayerTeam(name);
        playerTeam.setDisplayName(displayName);
        source.sendSuccess(() -> Component.translatable("commands.team.add.success", playerTeam.getFormattedDisplayName()), true);
        return scoreboard.getPlayerTeams().size();
    }

    private static int listMembers(CommandSourceStack source, PlayerTeam team) {
        Collection<String> players = team.getPlayers();
        if (players.isEmpty()) {
            source.sendSuccess(() -> Component.translatable("commands.team.list.members.empty", team.getFormattedDisplayName()), false);
        } else {
            source.sendSuccess(() -> Component.translatable("commands.team.list.members.success", team.getFormattedDisplayName(), players.size(), ComponentUtils.formatList(players)), false);
        }
        return players.size();
    }

    private static int listTeams(CommandSourceStack source) {
        Collection<PlayerTeam> playerTeams = source.getServer().getScoreboard().getPlayerTeams();
        if (playerTeams.isEmpty()) {
            source.sendSuccess(() -> Component.translatable("commands.team.list.teams.empty"), false);
        } else {
            source.sendSuccess(() -> Component.translatable("commands.team.list.teams.success", playerTeams.size(), ComponentUtils.formatList(playerTeams, PlayerTeam::getFormattedDisplayName)), false);
        }
        return playerTeams.size();
    }

    private static int setPrefix(CommandSourceStack source, PlayerTeam team, Component prefix) {
        team.setPlayerPrefix(prefix);
        source.sendSuccess(() -> Component.translatable("commands.team.option.prefix.success", prefix), false);
        return 1;
    }

    private static int setSuffix(CommandSourceStack source, PlayerTeam team, Component suffix) {
        team.setPlayerSuffix(suffix);
        source.sendSuccess(() -> Component.translatable("commands.team.option.suffix.success", suffix), false);
        return 1;
    }
}

