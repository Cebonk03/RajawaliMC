// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.server.gui;

import com.mojang.logging.LogUtils;
import java.awt.event.ActionEvent;
import java.awt.event.MouseListener;
import java.net.URI;
import java.awt.Desktop;
import java.awt.event.MouseEvent;
import java.awt.event.MouseAdapter;
import java.awt.Cursor;
import javax.swing.JLabel;
import javax.swing.JScrollBar;
import javax.swing.text.Document;
import javax.swing.text.BadLocationException;
import javax.swing.text.AttributeSet;
import javax.swing.SwingUtilities;
import net.minecraft.DefaultUncaughtExceptionHandler;
import com.mojang.logging.LogQueues;
import java.awt.event.FocusListener;
import java.awt.event.FocusEvent;
import java.awt.event.FocusAdapter;
import javax.swing.JTextField;
import javax.swing.JTextArea;
import javax.swing.JList;
import javax.swing.JScrollPane;
import javax.swing.border.Border;
import javax.swing.border.TitledBorder;
import javax.swing.border.EtchedBorder;
import net.minecraft.server.MinecraftServer;
import com.destroystokyo.paper.gui.GuiStatsComponent;
import javax.swing.JPanel;
import java.awt.LayoutManager;
import java.awt.BorderLayout;
import java.awt.Dimension;
import com.google.common.collect.Lists;
import java.awt.event.WindowListener;
import java.awt.event.WindowEvent;
import java.awt.event.WindowAdapter;
import java.io.IOException;
import java.awt.Image;
import javax.imageio.ImageIO;
import java.util.Objects;
import java.io.InputStream;
import java.awt.Component;
import javax.swing.JFrame;
import javax.swing.UIManager;
import java.util.regex.Pattern;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.Collection;
import net.minecraft.server.dedicated.DedicatedServer;
import org.slf4j.Logger;
import java.awt.Font;
import javax.swing.JComponent;

public class MinecraftServerGui extends JComponent
{
    private static final Font MONOSPACED;
    private static final Logger LOGGER;
    private static final String TITLE = "Minecraft server";
    private static final String SHUTDOWN_TITLE = "Minecraft server - shutting down!";
    private final DedicatedServer server;
    private Thread logAppenderThread;
    private final Collection<Runnable> finalizers;
    final AtomicBoolean isClosing;
    private static final Pattern ANSI;
    
    public static MinecraftServerGui showFrameFor(final DedicatedServer server) {
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        }
        catch (final Exception ex) {}
        final JFrame jFrame = new JFrame("Minecraft server");
        final MinecraftServerGui minecraftServerGui = new MinecraftServerGui(server);
        jFrame.setDefaultCloseOperation(2);
        jFrame.add(minecraftServerGui);
        jFrame.pack();
        jFrame.setLocationRelativeTo(null);
        jFrame.setVisible(true);
        jFrame.setName("Minecraft server");
        try {
            jFrame.setIconImage(ImageIO.read(Objects.requireNonNull(MinecraftServerGui.class.getClassLoader().getResourceAsStream("logo.png"))));
        }
        catch (final IOException ex2) {}
        jFrame.addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(final WindowEvent event) {
                if (!minecraftServerGui.isClosing.getAndSet(true)) {
                    jFrame.setTitle("Minecraft server - shutting down!");
                    server.halt(true);
                    minecraftServerGui.runFinalizers();
                }
            }
        });
        final MinecraftServerGui minecraftServerGui2 = minecraftServerGui;
        final JFrame obj = jFrame;
        Objects.requireNonNull(obj);
        minecraftServerGui2.addFinalizer(obj::dispose);
        minecraftServerGui.start();
        return minecraftServerGui;
    }
    
    private MinecraftServerGui(final DedicatedServer server) {
        this.finalizers = (Collection<Runnable>)Lists.newArrayList();
        this.isClosing = new AtomicBoolean();
        this.server = server;
        this.setPreferredSize(new Dimension(854, 480));
        this.setLayout(new BorderLayout());
        try {
            this.add(this.buildOnboardingPanel(), "North");
            this.add(this.buildChatPanel(), "Center");
            this.add(this.buildInfoPanel(), "West");
        }
        catch (final Exception var3) {
            MinecraftServerGui.LOGGER.error("Couldn't build server GUI", var3);
        }
    }
    
    public void addFinalizer(final Runnable finalizer) {
        this.finalizers.add(finalizer);
    }
    
    private JComponent buildInfoPanel() {
        final JPanel jPanel = new JPanel(new BorderLayout());
        final GuiStatsComponent statsComponent = new GuiStatsComponent(this.server);
        final Collection<Runnable> finalizers = this.finalizers;
        final GuiStatsComponent obj = statsComponent;
        Objects.requireNonNull(obj);
        finalizers.add(obj::close);
        jPanel.add(statsComponent, "North");
        jPanel.add(this.buildPlayerPanel(), "Center");
        jPanel.setBorder(new TitledBorder(new EtchedBorder(), "Stats"));
        return jPanel;
    }
    
    private JComponent buildPlayerPanel() {
        final JList<?> jList = new PlayerListComponent(this.server);
        final JScrollPane jScrollPane = new JScrollPane(jList, 22, 30);
        jScrollPane.setBorder(new TitledBorder(new EtchedBorder(), "Players"));
        return jScrollPane;
    }
    
    private JComponent buildChatPanel() {
        final JPanel jPanel = new JPanel(new BorderLayout());
        final JTextArea jTextArea = new JTextArea();
        final JScrollPane jScrollPane = new JScrollPane(jTextArea, 22, 30);
        jTextArea.setEditable(false);
        jTextArea.setFont(MinecraftServerGui.MONOSPACED);
        final JTextField jTextField = new JTextField();
        jTextField.addActionListener(actionEvent -> {
            final String trimmed = jTextField.getText().trim();
            if (!trimmed.isEmpty()) {
                this.server.handleConsoleInput(trimmed, this.server.createCommandSourceStack());
            }
            jTextField.setText("");
            return;
        });
        jTextArea.addFocusListener(new FocusAdapter(this) {
            @Override
            public void focusGained(final FocusEvent event) {
            }
        });
        jPanel.add(jScrollPane, "Center");
        jPanel.add(jTextField, "South");
        jPanel.setBorder(new TitledBorder(new EtchedBorder(), "Log and chat"));
        (this.logAppenderThread = new Thread(() -> {
            while (true) {
                final String string = LogQueues.getNextLogEvent("ServerGuiConsole");
                final Object o;
                if (o != null) {
                    this.print(jTextArea, jScrollPane, string);
                }
                else {
                    break;
                }
            }
            return;
        })).setUncaughtExceptionHandler(new DefaultUncaughtExceptionHandler(MinecraftServerGui.LOGGER));
        this.logAppenderThread.setDaemon(true);
        return jPanel;
    }
    
    public void start() {
        this.logAppenderThread.start();
    }
    
    public void close() {
        if (!this.isClosing.getAndSet(true)) {
            this.runFinalizers();
        }
    }
    
    void runFinalizers() {
        this.finalizers.forEach(Runnable::run);
    }
    
    public void print(final JTextArea textArea, final JScrollPane scrollPane, final String line) {
        if (!SwingUtilities.isEventDispatchThread()) {
            SwingUtilities.invokeLater(() -> this.print(textArea, scrollPane, line));
        }
        else {
            final Document document = textArea.getDocument();
            final JScrollBar verticalScrollBar = scrollPane.getVerticalScrollBar();
            boolean flag = false;
            if (scrollPane.getViewport().getView() == textArea) {
                flag = (verticalScrollBar.getValue() + verticalScrollBar.getSize().getHeight() + MinecraftServerGui.MONOSPACED.getSize() * 4 > verticalScrollBar.getMaximum());
            }
            try {
                document.insertString(document.getLength(), MinecraftServerGui.ANSI.matcher(line).replaceAll(""), null);
            }
            catch (final BadLocationException ex) {}
            if (flag) {
                verticalScrollBar.setValue(Integer.MAX_VALUE);
            }
        }
    }
    
    private JComponent buildOnboardingPanel() {
        final String onboardingLink = "https://docs.papermc.io/paper/next-steps";
        final JPanel jPanel = new JPanel();
        final JLabel jLabel = new JLabel("If you need help setting up your server you can visit:");
        jLabel.setFont(MinecraftServerGui.MONOSPACED);
        final JLabel link = new JLabel("<html><u> " + onboardingLink + "</u></html>");
        link.setFont(MinecraftServerGui.MONOSPACED);
        link.setCursor(new Cursor(12));
        link.addMouseListener(new MouseAdapter(this) {
            @Override
            public void mouseClicked(final MouseEvent e) {
                try {
                    Desktop.getDesktop().browse(URI.create(onboardingLink));
                }
                catch (final IOException exception) {
                    MinecraftServerGui.LOGGER.error("Unable to find a default browser. Please manually visit the website: " + onboardingLink, (Throwable)exception);
                }
                catch (final UnsupportedOperationException exception2) {
                    MinecraftServerGui.LOGGER.error("This platform does not support the BROWSE action. Please manually visit the website: " + onboardingLink, (Throwable)exception2);
                }
                catch (final SecurityException exception3) {
                    MinecraftServerGui.LOGGER.error("This action has been denied by the security manager. Please manually visit the website: " + onboardingLink, (Throwable)exception3);
                }
            }
        });
        jPanel.add(jLabel);
        jPanel.add(link);
        return jPanel;
    }
    
    static {
        MONOSPACED = new Font("Monospaced", 0, 12);
        LOGGER = LogUtils.getLogger();
        ANSI = Pattern.compile("\\e\\[[\\d;]*[^\\d;]");
    }
}
