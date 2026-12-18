package org.bukkit.craftbukkit.help;

import com.google.common.base.Preconditions;
import com.google.common.base.Predicate;
import com.google.common.base.Predicates;
import com.google.common.collect.Collections2;
import java.util.Collection;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;
import java.util.TreeSet;
import java.util.Map.Entry;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.MultipleCommandAlias;
import org.bukkit.command.PluginCommand;
import org.bukkit.command.PluginIdentifiableCommand;
import org.bukkit.command.defaults.BukkitCommand;
import org.bukkit.craftbukkit.CraftServer;
import org.bukkit.craftbukkit.command.VanillaCommandWrapper;
import org.bukkit.help.GenericCommandHelpTopic;
import org.bukkit.help.HelpMap;
import org.bukkit.help.HelpTopic;
import org.bukkit.help.HelpTopicComparator;
import org.bukkit.help.HelpTopicFactory;
import org.bukkit.help.IndexHelpTopic;

public class SimpleHelpMap implements HelpMap {
   private HelpTopic defaultTopic;
   private final Map<String, HelpTopic> helpTopics = new TreeMap<>(HelpTopicComparator.topicNameComparatorInstance());
   private final Map<Class, HelpTopicFactory<Command>> topicFactoryMap = new HashMap<>();
   private final CraftServer server;
   private HelpYamlReader yaml;

   public SimpleHelpMap(CraftServer server) {
      this.server = server;
      this.yaml = new HelpYamlReader(server);
      Predicate<? super HelpTopic> indexFilter = Predicates.not(Predicates.instanceOf(CommandAliasHelpTopic.class));
      if (!this.yaml.commandTopicsInMasterIndex()) {
         indexFilter = Predicates.and(indexFilter, Predicates.not(new SimpleHelpMap.IsCommandTopicPredicate()));
      }

      this.defaultTopic = new IndexHelpTopic(
         "Index", null, null, Collections2.filter(this.helpTopics.values(), indexFilter), "Use /help [n] to get page n of help."
      );
      this.registerHelpTopicFactory(MultipleCommandAlias.class, new MultipleCommandAliasHelpTopicFactory());
   }

   @Override
   public synchronized HelpTopic getHelpTopic(String topicName) {
      if (topicName.isEmpty()) {
         return this.defaultTopic;
      } else {
         return this.helpTopics.containsKey(topicName) ? this.helpTopics.get(topicName) : null;
      }
   }

   @Override
   public Collection<HelpTopic> getHelpTopics() {
      return this.helpTopics.values();
   }

   @Override
   public synchronized void addTopic(HelpTopic topic) {
      if (!this.helpTopics.containsKey(topic.getName())) {
         this.helpTopics.put(topic.getName(), topic);
      }
   }

   @Override
   public synchronized void clear() {
      this.helpTopics.clear();
   }

   @Override
   public List<String> getIgnoredPlugins() {
      return this.yaml.getIgnoredPlugins();
   }

   public synchronized void initializeGeneralTopics() {
      this.yaml = new HelpYamlReader(this.server);

      for (HelpTopic topic : this.yaml.getGeneralTopics()) {
         this.addTopic(topic);
      }

      for (HelpTopic topic : this.yaml.getIndexTopics()) {
         if (topic.getName().equals("Default")) {
            this.defaultTopic = topic;
         } else {
            this.addTopic(topic);
         }
      }
   }

   public synchronized void initializeCommands() {
      Set<String> ignoredPlugins = new HashSet<>(this.yaml.getIgnoredPlugins());
      if (!ignoredPlugins.contains("All")) {
         label92:
         for (Command command : this.server.getCommandMap().getCommands()) {
            if (!this.commandInIgnoredPlugin(command, ignoredPlugins)) {
               for (Class c : this.topicFactoryMap.keySet()) {
                  if (c.isAssignableFrom(command.getClass())) {
                     HelpTopic t = this.topicFactoryMap.get(c).createTopic(command);
                     if (t != null) {
                        this.addTopic(t);
                     }
                     continue label92;
                  }

                  if (command instanceof PluginCommand && c.isAssignableFrom(((PluginCommand)command).getExecutor().getClass())) {
                     HelpTopic t = this.topicFactoryMap.get(c).createTopic(command);
                     if (t != null) {
                        this.addTopic(t);
                     }
                     continue label92;
                  }
               }

               this.addTopic(new GenericCommandHelpTopic(command));
            }
         }

         for (Command command : this.server.getCommandMap().getCommands()) {
            if (!this.commandInIgnoredPlugin(command, ignoredPlugins)) {
               for (String alias : command.getAliases()) {
                  if (this.server.getCommandMap().getCommand(alias) == command) {
                     this.addTopic(new CommandAliasHelpTopic("/" + alias, "/" + command.getLabel(), this));
                  }
               }
            }
         }

         Collection<HelpTopic> filteredTopics = Collections2.filter(this.helpTopics.values(), Predicates.instanceOf(CommandAliasHelpTopic.class));
         if (!filteredTopics.isEmpty()) {
            this.addTopic(new IndexHelpTopic("Aliases", "Lists command aliases", null, filteredTopics));
         }

         Map<String, Set<HelpTopic>> pluginIndexes = new HashMap<>();
         this.fillPluginIndexes(pluginIndexes, this.server.getCommandMap().getCommands());

         for (Entry<String, Set<HelpTopic>> entry : pluginIndexes.entrySet()) {
            this.addTopic(
               new IndexHelpTopic(
                  entry.getKey(), "All commands for " + entry.getKey(), null, entry.getValue(), "Below is a list of all " + entry.getKey() + " commands:"
               )
            );
         }

         for (HelpTopicAmendment amendment : this.yaml.getTopicAmendments()) {
            if (this.helpTopics.containsKey(amendment.getTopicName())) {
               this.helpTopics.get(amendment.getTopicName()).amendTopic(amendment.getShortText(), amendment.getFullText());
               if (amendment.getPermission() != null) {
                  this.helpTopics.get(amendment.getTopicName()).amendCanSee(amendment.getPermission());
               }
            }
         }
      }
   }

   private void fillPluginIndexes(Map<String, Set<HelpTopic>> pluginIndexes, Collection<? extends Command> commands) {
      for (Command command : commands) {
         String pluginName = this.getCommandPluginName(command);
         if (pluginName != null) {
            HelpTopic topic = this.getHelpTopic("/" + command.getLabel());
            if (topic != null) {
               if (!pluginIndexes.containsKey(pluginName)) {
                  pluginIndexes.put(pluginName, new TreeSet<>(HelpTopicComparator.helpTopicComparatorInstance()));
               }

               pluginIndexes.get(pluginName).add(topic);
            }
         }
      }
   }

   private String getCommandPluginName(Command command) {
      if (command instanceof PluginIdentifiableCommand) {
         return ((PluginIdentifiableCommand)command).getPlugin().getName();
      } else if (command instanceof VanillaCommandWrapper wrapper) {
         return wrapper.helpCommandNamespace;
      } else {
         return command instanceof BukkitCommand ? "Bukkit" : null;
      }
   }

   private boolean commandInIgnoredPlugin(Command command, Set<String> ignoredPlugins) {
      return command instanceof BukkitCommand && ignoredPlugins.contains("Bukkit")
         ? true
         : command instanceof PluginIdentifiableCommand && ignoredPlugins.contains(((PluginIdentifiableCommand)command).getPlugin().getName());
   }

   @Override
   public void registerHelpTopicFactory(Class commandClass, HelpTopicFactory factory) {
      Preconditions.checkArgument(
         Command.class.isAssignableFrom(commandClass) || CommandExecutor.class.isAssignableFrom(commandClass),
         "commandClass (%s) must implement either Command or CommandExecutor",
         commandClass.getName()
      );
      this.topicFactoryMap.put(commandClass, factory);
   }

   private class IsCommandTopicPredicate implements Predicate<HelpTopic> {
      public boolean apply(HelpTopic topic) {
         return topic.getName().charAt(0) == '/';
      }
   }
}
