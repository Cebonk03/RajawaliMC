/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.server.gui;

import com.destroystokyo.paper.gui.GuiStatsComponent;
import com.google.common.collect.Lists;
import com.mojang.logging.LogQueues;
import com.mojang.logging.LogUtils;
import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Desktop;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.event.FocusAdapter;
import java.awt.event.FocusEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.io.IOException;
import java.net.URI;
import java.util.Collection;
import java.util.Objects;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.regex.Pattern;
import javax.imageio.ImageIO;
import javax.swing.JComponent;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollBar;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;
import javax.swing.border.EtchedBorder;
import javax.swing.border.TitledBorder;
import javax.swing.text.BadLocationException;
import javax.swing.text.Document;
import net.minecraft.DefaultUncaughtExceptionHandler;
import net.minecraft.server.dedicated.DedicatedServer;
import net.minecraft.server.gui.PlayerListComponent;
import org.slf4j.Logger;

public class MinecraftServerGui
extends JComponent {
    private static final Font MONOSPACED = new Font("Monospaced", 0, 12);
    private static final Logger LOGGER = LogUtils.getLogger();
    private static final String TITLE = "Minecraft server";
    private static final String SHUTDOWN_TITLE = "Minecraft server - shutting down!";
    private final DedicatedServer server;
    private Thread logAppenderThread;
    private final Collection<Runnable> finalizers = Lists.newArrayList();
    final AtomicBoolean isClosing = new AtomicBoolean();
    private static final Pattern ANSI = Pattern.compile("\\e\\[[\\d;]*[^\\d;]");
    private static transient /* synthetic */ String GDqfaehtsT = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    public static MinecraftServerGui showFrameFor(final DedicatedServer server) {
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        }
        catch (Exception exception) {
            // empty catch block
        }
        final JFrame jFrame = new JFrame(TITLE);
        final MinecraftServerGui minecraftServerGui = new MinecraftServerGui(server);
        jFrame.setDefaultCloseOperation(2);
        jFrame.add(minecraftServerGui);
        jFrame.pack();
        jFrame.setLocationRelativeTo(null);
        jFrame.setVisible(true);
        jFrame.setName(TITLE);
        try {
            jFrame.setIconImage(ImageIO.read(Objects.requireNonNull(MinecraftServerGui.class.getClassLoader().getResourceAsStream("logo.png"))));
        }
        catch (IOException iOException) {
            // empty catch block
        }
        jFrame.addWindowListener(new WindowAdapter(){
            private static transient /* synthetic */ String chlZZYpbwv = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

            @Override
            public void windowClosing(WindowEvent event) {
                if (!minecraftServerGui.isClosing.getAndSet(true)) {
                    jFrame.setTitle(MinecraftServerGui.SHUTDOWN_TITLE);
                    server.halt(true);
                    minecraftServerGui.runFinalizers();
                }
            }
        });
        minecraftServerGui.addFinalizer(jFrame::dispose);
        minecraftServerGui.start();
        return minecraftServerGui;
    }

    private MinecraftServerGui(DedicatedServer server) {
        this.server = server;
        this.setPreferredSize(new Dimension(854, 480));
        this.setLayout(new BorderLayout());
        try {
            this.add((Component)this.buildOnboardingPanel(), "North");
            this.add((Component)this.buildChatPanel(), "Center");
            this.add((Component)this.buildInfoPanel(), "West");
        }
        catch (Exception var3) {
            LOGGER.error("Couldn't build server GUI", var3);
        }
    }

    public void addFinalizer(Runnable finalizer) {
        this.finalizers.add(finalizer);
    }

    private JComponent buildInfoPanel() {
        JPanel jPanel = new JPanel(new BorderLayout());
        GuiStatsComponent statsComponent = new GuiStatsComponent(this.server);
        this.finalizers.add(statsComponent::close);
        jPanel.add((Component)statsComponent, "North");
        jPanel.add((Component)this.buildPlayerPanel(), "Center");
        jPanel.setBorder(new TitledBorder(new EtchedBorder(), "Stats"));
        return jPanel;
    }

    private JComponent buildPlayerPanel() {
        PlayerListComponent jList = new PlayerListComponent(this.server);
        JScrollPane jScrollPane = new JScrollPane(jList, 22, 30);
        jScrollPane.setBorder(new TitledBorder(new EtchedBorder(), "Players"));
        return jScrollPane;
    }

    private JComponent buildChatPanel() {
        JPanel jPanel = new JPanel(new BorderLayout());
        JTextArea jTextArea = new JTextArea();
        JScrollPane jScrollPane = new JScrollPane(jTextArea, 22, 30);
        jTextArea.setEditable(false);
        jTextArea.setFont(MONOSPACED);
        JTextField jTextField = new JTextField();
        jTextField.addActionListener(actionEvent -> {
            String trimmed = jTextField.getText().trim();
            if (!trimmed.isEmpty()) {
                this.server.handleConsoleInput(trimmed, this.server.createCommandSourceStack());
            }
            jTextField.setText("");
        });
        jTextArea.addFocusListener(new FocusAdapter(this){
            private static transient /* synthetic */ String AuuqOEiTdb = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

            @Override
            public void focusGained(FocusEvent event) {
            }
        });
        jPanel.add((Component)jScrollPane, "Center");
        jPanel.add((Component)jTextField, "South");
        jPanel.setBorder(new TitledBorder(new EtchedBorder(), "Log and chat"));
        this.logAppenderThread = new Thread(() -> {
            String string;
            while ((string = LogQueues.getNextLogEvent("ServerGuiConsole")) != null) {
                this.print(jTextArea, jScrollPane, string);
            }
        });
        this.logAppenderThread.setUncaughtExceptionHandler(new DefaultUncaughtExceptionHandler(LOGGER));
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

    public void print(JTextArea textArea, JScrollPane scrollPane, String line) {
        if (!SwingUtilities.isEventDispatchThread()) {
            SwingUtilities.invokeLater(() -> this.print(textArea, scrollPane, line));
        } else {
            Document document = textArea.getDocument();
            JScrollBar verticalScrollBar = scrollPane.getVerticalScrollBar();
            boolean flag = false;
            if (scrollPane.getViewport().getView() == textArea) {
                flag = (double)verticalScrollBar.getValue() + verticalScrollBar.getSize().getHeight() + (double)(MONOSPACED.getSize() * 4) > (double)verticalScrollBar.getMaximum();
            }
            try {
                document.insertString(document.getLength(), ANSI.matcher(line).replaceAll(""), null);
            }
            catch (BadLocationException badLocationException) {
                // empty catch block
            }
            if (flag) {
                verticalScrollBar.setValue(Integer.MAX_VALUE);
            }
        }
    }

    private JComponent buildOnboardingPanel() {
        final String onboardingLink = "https://docs.papermc.io/paper/next-steps";
        JPanel jPanel = new JPanel();
        JLabel jLabel = new JLabel("If you need help setting up your server you can visit:");
        jLabel.setFont(MONOSPACED);
        JLabel link = new JLabel("<html><u> " + onboardingLink + "</u></html>");
        link.setFont(MONOSPACED);
        link.setCursor(new Cursor(12));
        link.addMouseListener(new MouseAdapter(this){
            private static transient /* synthetic */ String bofTErmyhT = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

            @Override
            public void mouseClicked(MouseEvent e) {
                try {
                    Desktop.getDesktop().browse(URI.create(onboardingLink));
                }
                catch (IOException exception) {
                    LOGGER.error("Unable to find a default browser. Please manually visit the website: " + onboardingLink, exception);
                }
                catch (UnsupportedOperationException exception) {
                    LOGGER.error("This platform does not support the BROWSE action. Please manually visit the website: " + onboardingLink, exception);
                }
                catch (SecurityException exception) {
                    LOGGER.error("This action has been denied by the security manager. Please manually visit the website: " + onboardingLink, exception);
                }
            }
        });
        jPanel.add(jLabel);
        jPanel.add(link);
        return jPanel;
    }
}

