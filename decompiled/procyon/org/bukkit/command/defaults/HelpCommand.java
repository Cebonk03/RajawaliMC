// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.command.defaults;

import net.kyori.adventure.text.ComponentBuilder;
import java.util.Map;
import java.util.HashMap;
import org.jetbrains.annotations.Nullable;
import java.util.Set;
import java.util.Collection;
import org.bukkit.help.IndexHelpTopic;
import java.util.Comparator;
import java.util.TreeSet;
import org.bukkit.help.HelpTopicComparator;
import java.util.Iterator;
import com.google.common.collect.ImmutableList;
import java.util.ArrayList;
import com.google.common.base.Preconditions;
import java.util.List;
import org.bukkit.help.HelpTopic;
import org.bukkit.help.HelpMap;
import net.kyori.adventure.text.serializer.plain.PlainTextComponentSerializer;
import net.kyori.adventure.text.TextComponent;
import org.bukkit.util.ChatPaginator;
import net.kyori.adventure.text.format.TextColor;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import org.bukkit.Bukkit;
import org.bukkit.command.ConsoleCommandSender;
import com.google.common.base.Joiner;
import org.jetbrains.annotations.NotNull;
import org.bukkit.command.CommandSender;
import java.util.Arrays;

public class HelpCommand extends BukkitCommand
{
    public HelpCommand() {
        super("help");
        this.description = "Shows the help menu";
        this.usageMessage = """
                            /help <pageNumber>
                            /help <topic>
                            /help <topic> <pageNumber>""";
        this.setAliases(Arrays.asList("?"));
        this.setPermission("bukkit.command.help");
    }
    
    @Override
    public boolean execute(@NotNull final CommandSender sender, @NotNull final String currentAlias, @NotNull final String[] args) {
        if (!this.testPermission(sender)) {
            return true;
        }
        String command;
        int pageNumber;
        if (args.length == 0) {
            command = "";
            pageNumber = 1;
        }
        else if (args[args.length - 1].chars().allMatch(Character::isDigit)) {
            command = Joiner.on(" ").join(Arrays.copyOfRange(args, 0, args.length - 1));
            try {
                pageNumber = Integer.decode(args[args.length - 1]);
            }
            catch (final NumberFormatException exception) {
                pageNumber = 1;
            }
            if (pageNumber <= 0) {
                pageNumber = 1;
            }
        }
        else {
            command = Joiner.on(" ").join(args);
            pageNumber = 1;
        }
        int pageHeight;
        int pageWidth;
        if (sender instanceof ConsoleCommandSender) {
            pageHeight = Integer.MAX_VALUE;
            pageWidth = Integer.MAX_VALUE;
        }
        else {
            pageHeight = 9;
            pageWidth = 55;
        }
        final HelpMap helpMap = Bukkit.getServer().getHelpMap();
        HelpTopic topic = helpMap.getHelpTopic(command);
        if (topic == null) {
            topic = helpMap.getHelpTopic("/" + command);
        }
        if (topic == null) {
            topic = this.findPossibleMatches(command);
        }
        if (topic == null || !topic.canSee(sender)) {
            sender.sendMessage(Component.text("No help for " + command, (TextColor)NamedTextColor.RED));
            return true;
        }
        final ChatPaginator.ChatPage page = ChatPaginator.paginate(topic.getFullText(sender), pageNumber, pageWidth, pageHeight);
        final TextComponent.Builder header = ((ComponentBuilder<C, TextComponent.Builder>)((ComponentBuilder<C, TextComponent.Builder>)((ComponentBuilder<C, TextComponent.Builder>)((ComponentBuilder<C, TextComponent.Builder>)Component.text()).append(Component.text("--------- ", NamedTextColor.YELLOW))).append(Component.text("Help: ", NamedTextColor.WHITE))).append(Component.text(topic.getName()))).append(Component.space());
        if (page.getTotalPages() > 1) {
            ((ComponentBuilder<C, TextComponent.Builder>)((ComponentBuilder<C, TextComponent.Builder>)((ComponentBuilder<C, TextComponent.Builder>)((ComponentBuilder<C, TextComponent.Builder>)header).append(Component.text("("))).append(Component.text(page.getPageNumber()))).append(Component.text("/"))).append(Component.text(page.getTotalPages())).append(Component.text(") "));
        }
        final TextComponent headerComponent = ((ComponentBuilder<TextComponent, B>)header).build();
        final int headerSize = PlainTextComponentSerializer.plainText().serialize((Component)headerComponent).length();
        final int headerEndingCount = Math.max(0, 55 - headerSize);
        sender.sendMessage(headerComponent.append(Component.text("-".repeat(headerEndingCount), NamedTextColor.YELLOW)));
        sender.sendMessage(page.getLines());
        return true;
    }
    
    @NotNull
    @Override
    public List<String> tabComplete(@NotNull final CommandSender sender, @NotNull final String alias, @NotNull final String[] args) {
        Preconditions.checkArgument(sender != null, (Object)"Sender cannot be null");
        Preconditions.checkArgument(args != null, (Object)"Arguments cannot be null");
        Preconditions.checkArgument(alias != null, (Object)"Alias cannot be null");
        if (args.length == 1) {
            final List<String> matchedTopics = new ArrayList<String>();
            final String searchString = args[0];
            for (final HelpTopic topic : Bukkit.getServer().getHelpMap().getHelpTopics()) {
                if (!topic.canSee(sender)) {
                    continue;
                }
                final String trimmedTopic = topic.getName().startsWith("/") ? topic.getName().substring(1) : topic.getName();
                if (!trimmedTopic.startsWith(searchString)) {
                    continue;
                }
                matchedTopics.add(trimmedTopic);
            }
            return matchedTopics;
        }
        return (List<String>)ImmutableList.of();
    }
    
    @Nullable
    protected HelpTopic findPossibleMatches(@NotNull String searchString) {
        final int maxDistance = searchString.length() / 5 + 3;
        final Set<HelpTopic> possibleMatches = new TreeSet<HelpTopic>(HelpTopicComparator.helpTopicComparatorInstance());
        if (searchString.startsWith("/")) {
            searchString = searchString.substring(1);
        }
        if (searchString.isEmpty()) {
            return null;
        }
        for (final HelpTopic topic : Bukkit.getServer().getHelpMap().getHelpTopics()) {
            final String trimmedTopic = topic.getName().startsWith("/") ? topic.getName().substring(1) : topic.getName();
            if (trimmedTopic.length() < searchString.length()) {
                continue;
            }
            if (Character.toLowerCase(trimmedTopic.charAt(0)) != Character.toLowerCase(searchString.charAt(0))) {
                continue;
            }
            if (damerauLevenshteinDistance(searchString, trimmedTopic.substring(0, searchString.length())) >= maxDistance) {
                continue;
            }
            possibleMatches.add(topic);
        }
        if (possibleMatches.size() > 0) {
            return new IndexHelpTopic("Search", (String)null, (String)null, (Collection<HelpTopic>)possibleMatches, "Search for: " + searchString);
        }
        return null;
    }
    
    protected static int damerauLevenshteinDistance(@Nullable final String s1, @Nullable final String s2) {
        if (s1 == null && s2 == null) {
            return 0;
        }
        if (s1 != null && s2 == null) {
            return s1.length();
        }
        if (s1 == null && s2 != null) {
            return s2.length();
        }
        final int s1Len = s1.length();
        final int s2Len = s2.length();
        final int[][] H = new int[s1Len + 2][s2Len + 2];
        final int INF = s1Len + s2Len;
        H[0][0] = INF;
        for (int i = 0; i <= s1Len; ++i) {
            H[i + 1][1] = i;
            H[i + 1][0] = INF;
        }
        for (int j = 0; j <= s2Len; ++j) {
            H[1][j + 1] = j;
            H[0][j + 1] = INF;
        }
        final Map<Character, Integer> sd = new HashMap<Character, Integer>();
        for (final char Letter : (s1 + s2).toCharArray()) {
            if (!sd.containsKey(Letter)) {
                sd.put(Letter, 0);
            }
        }
        for (int k = 1; k <= s1Len; ++k) {
            int DB = 0;
            for (int l = 1; l <= s2Len; ++l) {
                final int i2 = sd.get(s2.charAt(l - 1));
                final int j2 = DB;
                if (s1.charAt(k - 1) == s2.charAt(l - 1)) {
                    H[k + 1][l + 1] = H[k][l];
                    DB = l;
                }
                else {
                    H[k + 1][l + 1] = Math.min(H[k][l], Math.min(H[k + 1][l], H[k][l + 1])) + 1;
                }
                H[k + 1][l + 1] = Math.min(H[k + 1][l + 1], H[i2][j2] + (k - i2 - 1) + 1 + (l - j2 - 1));
            }
            sd.put(s1.charAt(k - 1), k);
        }
        return H[s1Len + 1][s2Len + 1];
    }
}
