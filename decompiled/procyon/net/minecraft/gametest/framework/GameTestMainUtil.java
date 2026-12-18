// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.gametest.framework;

import com.mojang.logging.LogUtils;
import java.util.Iterator;
import java.util.stream.Stream;
import java.nio.file.CopyOption;
import java.io.IOException;
import java.nio.file.Path;
import java.nio.file.attribute.FileAttribute;
import org.apache.commons.io.FileUtils;
import java.nio.file.Files;
import java.nio.file.LinkOption;
import java.util.Optional;
import net.minecraft.SuppressForbidden;
import net.minecraft.server.packs.repository.PackRepository;
import joptsimple.OptionSet;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.packs.repository.ServerPacksSource;
import net.minecraft.world.level.dimension.LevelStem;
import net.minecraft.world.level.storage.LevelStorageSource;
import java.nio.file.Paths;
import net.minecraft.util.Util;
import net.minecraft.server.Bootstrap;
import java.io.OutputStream;
import java.util.function.Consumer;
import java.io.File;
import joptsimple.OptionSpec;
import joptsimple.OptionParser;
import org.slf4j.Logger;

public class GameTestMainUtil
{
    private static final Logger LOGGER;
    private static final String DEFAULT_UNIVERSE_DIR = "gametestserver";
    private static final String LEVEL_NAME = "gametestworld";
    private static final OptionParser parser;
    private static final OptionSpec<String> universe;
    private static final OptionSpec<File> report;
    private static final OptionSpec<String> tests;
    private static final OptionSpec<Boolean> verify;
    private static final OptionSpec<String> packs;
    private static final OptionSpec<Void> help;
    
    @SuppressForbidden(reason = "Using System.err due to no bootstrap")
    public static void runGameTestServer(final String[] args, final Consumer<String> universeOutput) throws Exception {
        GameTestMainUtil.parser.allowsUnrecognizedOptions();
        final OptionSet optionSet = GameTestMainUtil.parser.parse(args);
        if (optionSet.has(GameTestMainUtil.help)) {
            GameTestMainUtil.parser.printHelpOn(System.err);
        }
        else {
            if (optionSet.valueOf(GameTestMainUtil.verify) && !optionSet.has(GameTestMainUtil.tests)) {
                GameTestMainUtil.LOGGER.error("Please specify a test selection to run the verify option. For example: --verify --tests example:test_something_*");
                System.exit(-1);
            }
            GameTestMainUtil.LOGGER.info("Running GameTestMain with cwd '{}', universe path '{}'", System.getProperty("user.dir"), optionSet.valueOf(GameTestMainUtil.universe));
            if (optionSet.has(GameTestMainUtil.report)) {
                GlobalTestReporter.replaceWith(new JUnitLikeTestReporter(GameTestMainUtil.report.value(optionSet)));
            }
            Bootstrap.bootStrap();
            Util.startTimerHackThread();
            final String string = optionSet.valueOf(GameTestMainUtil.universe);
            createOrResetDir(string);
            universeOutput.accept(string);
            if (optionSet.has(GameTestMainUtil.packs)) {
                final String string2 = optionSet.valueOf(GameTestMainUtil.packs);
                copyPacks(string, string2);
            }
            final LevelStorageSource.LevelStorageAccess levelStorageAccess = LevelStorageSource.createDefault(Paths.get(string, new String[0])).createAccess("gametestworld", LevelStem.OVERWORLD);
            final PackRepository packRepository = ServerPacksSource.createPackRepository(levelStorageAccess);
            MinecraftServer.spin(thread -> GameTestServer.create(thread, levelStorageAccess, packRepository, optionalFromOption(optionSet, GameTestMainUtil.tests), optionSet.has(GameTestMainUtil.verify)));
        }
    }
    
    private static Optional<String> optionalFromOption(final OptionSet options, final OptionSpec<String> option) {
        return options.has(option) ? Optional.of((String)options.valueOf((OptionSpec<T>)option)) : Optional.empty();
    }
    
    private static void createOrResetDir(final String dir) throws IOException {
        final Path path = Paths.get(dir, new String[0]);
        if (Files.exists(path, new LinkOption[0])) {
            FileUtils.deleteDirectory(path.toFile());
        }
        Files.createDirectories(path, (FileAttribute<?>[])new FileAttribute[0]);
    }
    
    private static void copyPacks(final String universe, final String packs) throws IOException {
        final Path path = Paths.get(universe, new String[0]).resolve("gametestworld").resolve("datapacks");
        if (!Files.exists(path, new LinkOption[0])) {
            Files.createDirectories(path, (FileAttribute<?>[])new FileAttribute[0]);
        }
        final Path path2 = Paths.get(packs, new String[0]);
        if (Files.exists(path2, new LinkOption[0])) {
            try (final Stream<Path> stream = Files.list(path2)) {
                for (final Path path3 : stream.toList()) {
                    final Path path4 = path.resolve(path3.getFileName());
                    if (Files.isDirectory(path3, new LinkOption[0])) {
                        if (!Files.isRegularFile(path3.resolve("pack.mcmeta"), new LinkOption[0])) {
                            continue;
                        }
                        FileUtils.copyDirectory(path3.toFile(), path4.toFile());
                        GameTestMainUtil.LOGGER.info("Included folder pack {}", path3.getFileName());
                    }
                    else {
                        if (!path3.toString().endsWith(".zip")) {
                            continue;
                        }
                        Files.copy(path3, path4, new CopyOption[0]);
                        GameTestMainUtil.LOGGER.info("Included zip pack {}", path3.getFileName());
                    }
                }
            }
        }
    }
    
    static {
        LOGGER = LogUtils.getLogger();
        parser = new OptionParser();
        universe = GameTestMainUtil.parser.accepts("universe", "The path to where the test server world will be created. Any existing folder will be replaced.").withRequiredArg().defaultsTo("gametestserver", new String[0]);
        report = GameTestMainUtil.parser.accepts("report", "Exports results in a junit-like XML report at the given path.").withRequiredArg().ofType(File.class);
        tests = GameTestMainUtil.parser.accepts("tests", "Which test(s) to run (namespaced ID selector using wildcards). Empty means run all.").withRequiredArg();
        verify = GameTestMainUtil.parser.accepts("verify", "Runs the tests specified with `test` or `testNamespace` 100 times for each 90 degree rotation step").withRequiredArg().ofType(Boolean.class).defaultsTo(false, new Boolean[0]);
        packs = GameTestMainUtil.parser.accepts("packs", "A folder of datapacks to include in the world").withRequiredArg();
        help = GameTestMainUtil.parser.accepts("help").forHelp();
    }
}
