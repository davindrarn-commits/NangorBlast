
package nangorblast.ui.gui;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridLayout;
import java.awt.Image;
import java.awt.RenderingHints;
import java.awt.event.ActionListener;
import java.awt.event.KeyEvent;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.awt.image.BufferedImage;
import java.nio.file.Files;
import java.nio.file.Path;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.ImageIcon;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.KeyStroke;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;

import nangorblast.core.GameLoop;
import nangorblast.core.GameWorld;

public class GuiMain {
    private static final String DEFAULT_MAP = "config/blue_resort.txt";

    private static final Color BG_DARK = new Color(15, 23, 42);
    private static final Color CARD_BG = new Color(30, 41, 59);
    private static final Color BORDER_ACCENT = new Color(56, 189, 248);

    private final JFrame frame;
    private final AssetManager assets;
    private final Path mapPath;
    private GameLoop activeLoop;

    public GuiMain(Path mapPath, Path assetPath) {
        this.mapPath = mapPath;
        this.assets = new AssetManager(assetPath);

        this.frame = new JFrame("Nangor Blast");
        this.frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        this.frame.setResizable(false);

        this.frame.addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                if (activeLoop != null) {
                    activeLoop.stop();
                }
            }
        });

        showMenu();
        this.frame.setVisible(true);
    }

    // =========================
    // MAIN MENU / COVER
    // =========================

    private void showMenu() {
        BackgroundPanel menu =
                new BackgroundPanel(assets.get("title_screen.png"));

        JPanel actions = new JPanel();
        actions.setLayout(new BoxLayout(actions, BoxLayout.Y_AXIS));
        actions.setOpaque(false);

        JButton btnStart = createButton(
                "START GAME", e -> startGame());

        JButton btnHelp = createButton(
                "HOW TO PLAY", e -> showHowToPlay());

        JButton btnExit = createButton(
                "EXIT", e -> System.exit(0));

        actions.add(btnStart);
        actions.add(Box.createVerticalStrut(8));
        actions.add(btnHelp);
        actions.add(Box.createVerticalStrut(8));
        actions.add(btnExit);

        actions.setPreferredSize(new Dimension(180, 124));

        // Posisi tombol di tengah badan karakter Player.
        menu.setOverlay(actions, 0.62f);

        frame.setContentPane(menu);
        frame.pack();
        frame.setLocationRelativeTo(null);
    }

    // =========================
    // BUTTON STYLE
    // =========================

    private JButton createButton(
            String text,
            ActionListener action) {

        JButton btn = new JButton(text);

        Dimension size = new Dimension(180, 36);

        btn.setPreferredSize(size);
        btn.setMinimumSize(size);
        btn.setMaximumSize(size);

        btn.setAlignmentX(Component.CENTER_ALIGNMENT);

        btn.setFont(assets.titleFont(8f));
        btn.setBackground(new Color(255, 195, 0));
        btn.setForeground(new Color(45, 25, 10));

        btn.setFocusPainted(false);
        btn.setOpaque(true);

        btn.setBorder(BorderFactory.createLineBorder(
                new Color(120, 65, 10), 2
        ));

        btn.setCursor(Cursor.getPredefinedCursor(
                Cursor.HAND_CURSOR
        ));

        btn.addActionListener(action);

        return btn;
    }

    // =========================
    // HOW TO PLAY IMAGE
    // =========================

    private void showHowToPlay() {
        BackgroundPanel help =
                new BackgroundPanel(assets.get("how_to_play.png"));

        JPanel actions = new JPanel();
        actions.setLayout(new BoxLayout(actions, BoxLayout.Y_AXIS));
        actions.setOpaque(false);

        JButton btnDetails = createButton(
                "DETAIL KONTROL", e -> showControls());

        JButton btnBack = createButton(
                "KEMBALI", e -> showMenu());

        actions.add(btnDetails);
        actions.add(Box.createVerticalStrut(8));
        actions.add(btnBack);

        actions.setPreferredSize(new Dimension(180, 80));

        help.setOverlay(actions, 0.91f);

        frame.setContentPane(help);
        frame.pack();
        frame.setLocationRelativeTo(null);
    }

    // =========================
    // CONTROLS & CARA BERMAIN
    // FITUR LAMA DARI GITHUB
    // =========================

    private void showControls() {
        JPanel root = new JPanel(new BorderLayout(0, 16));
        root.setBackground(BG_DARK);
        root.setBorder(BorderFactory.createEmptyBorder(
                24, 28, 24, 28
        ));

        JLabel header = new JLabel(
                "CONTROLS & CARA BERMAIN",
                SwingConstants.CENTER
        );

        header.setFont(assets.titleFont(16f));
        header.setForeground(BORDER_ACCENT);

        root.add(header, BorderLayout.NORTH);

        JPanel content = new JPanel(
                new GridLayout(1, 2, 16, 0)
        );

        content.setOpaque(false);
        content.add(buildKeyCard());
        content.add(buildMechanicCard());

        root.add(content, BorderLayout.CENTER);

        JPanel bottom = new JPanel(
                new FlowLayout(FlowLayout.CENTER, 0, 0)
        );

        bottom.setOpaque(false);

        JButton btnBack = createPixelButton(
                "KEMBALI", e -> showHowToPlay());

        bottom.add(btnBack);
        root.add(bottom, BorderLayout.SOUTH);

        root.registerKeyboardAction(
                e -> showHowToPlay(),
                KeyStroke.getKeyStroke(KeyEvent.VK_ESCAPE, 0),
                JComponent.WHEN_IN_FOCUSED_WINDOW
        );

        frame.setContentPane(root);
        frame.pack();
        frame.setLocationRelativeTo(null);
    }

    private JPanel buildKeyCard() {
        JPanel card = createCardPanel("TOMBOL KONTROL");

        String[][] bindings = {
            {"WASD / PANAH", "Bergerak (lambat 50% di air)"},
            {"SPASI", "Pasang bom aktif"},
            {"E", "Detonasi semua Remote Bomb"},
            {"1 / 2 / 3", "Ganti Normal / Pumped / Remote"},
            {"P / C", "Jeda / Lanjut permainan"},
            {"R / Q", "Restart / Menu (Jeda & Over)"}
        };

        for (String[] row : bindings) {
            JPanel line = new JPanel(
                    new BorderLayout(10, 0)
            );

            line.setOpaque(false);
            line.setAlignmentX(Component.LEFT_ALIGNMENT);
            line.setMaximumSize(
                    new Dimension(Integer.MAX_VALUE, 32)
            );

            JLabel keyBadge = new JLabel(
                    row[0], SwingConstants.CENTER
            );

            keyBadge.setFont(assets.titleFont(8f));
            keyBadge.setForeground(new Color(250, 204, 21));
            keyBadge.setOpaque(true);
            keyBadge.setBackground(BG_DARK);

            keyBadge.setBorder(
                    BorderFactory.createCompoundBorder(
                            BorderFactory.createLineBorder(
                                    new Color(71, 85, 105)
                            ),
                            BorderFactory.createEmptyBorder(
                                    5, 8, 5, 8
                            )
                    )
            );

            keyBadge.setPreferredSize(
                    new Dimension(118, 26)
            );

            JLabel desc = new JLabel(row[1]);
            desc.setFont(assets.bodyFont(18f));
            desc.setForeground(new Color(226, 232, 240));

            line.add(keyBadge, BorderLayout.WEST);
            line.add(desc, BorderLayout.CENTER);

            card.add(line);
            card.add(Box.createVerticalStrut(8));
        }

        return card;
    }

    private JPanel buildMechanicCard() {
        JPanel card = createCardPanel("BOM & OBJEKTIF");

        card.add(createSpriteRow(
                "bomb_normal.png",
                "[1] Normal Bomb: Ledakan standar."
        ));

        card.add(Box.createVerticalStrut(8));

        card.add(createSpriteRow(
                "bomb_pumped.png",
                "[2] Pumped Bomb: Jangkauan +1 tile."
        ));

        card.add(Box.createVerticalStrut(8));

        card.add(createSpriteRow(
                "bomb_remote.png",
                "[3] Remote Bomb: Ledakkan pakai [E]."
        ));

        card.add(Box.createVerticalStrut(8));

        card.add(createSpriteRow(
                "bos/leviathan.png",
                "Serang Boss saat berkedip kuning!"
        ));

        card.add(Box.createVerticalStrut(8));

        card.add(createSpriteRow(
                "exit.png",
                "Kalahkan semua musuh, lalu ke Exit."
        ));

        return card;
    }

    private JPanel createCardPanel(String sectionTitle) {
        JPanel card = new JPanel();

        card.setLayout(new BoxLayout(
                card, BoxLayout.Y_AXIS
        ));

        card.setBackground(CARD_BG);

        card.setBorder(
                BorderFactory.createCompoundBorder(
                        BorderFactory.createLineBorder(
                                new Color(51, 65, 85), 2
                        ),
                        BorderFactory.createEmptyBorder(
                                14, 16, 14, 16
                        )
                )
        );

        JLabel title = new JLabel(sectionTitle);

        title.setFont(assets.titleFont(10f));
        title.setForeground(Color.WHITE);
        title.setAlignmentX(Component.LEFT_ALIGNMENT);

        card.add(title);
        card.add(Box.createVerticalStrut(12));

        return card;
    }

    private JPanel createSpriteRow(
            String assetKey,
            String text) {

        JPanel row = new JPanel(
                new BorderLayout(10, 0)
        );

        row.setOpaque(false);
        row.setAlignmentX(Component.LEFT_ALIGNMENT);
        row.setMaximumSize(
                new Dimension(Integer.MAX_VALUE, 32)
        );

        BufferedImage img = assets.get(assetKey);

        JLabel iconLabel = new JLabel();

        if (img != null) {
            iconLabel.setIcon(new ImageIcon(
                    img.getScaledInstance(
                            26, 26, Image.SCALE_DEFAULT
                    )
            ));
        }

        JLabel desc = new JLabel(text);
        desc.setFont(assets.bodyFont(18f));
        desc.setForeground(new Color(226, 232, 240));

        row.add(iconLabel, BorderLayout.WEST);
        row.add(desc, BorderLayout.CENTER);

        return row;
    }

    // =========================
    // PIXEL BUTTON - CONTROLS
    // =========================

    private JButton createPixelButton(
            String text,
            ActionListener action) {

        JButton btn = new JButton(text);

        btn.setAlignmentX(Component.CENTER_ALIGNMENT);
        btn.setPreferredSize(new Dimension(240, 44));
        btn.setMaximumSize(new Dimension(240, 44));

        btn.setFont(assets.titleFont(12f));
        btn.setForeground(Color.WHITE);
        btn.setBackground(CARD_BG);

        btn.setBorder(BorderFactory.createLineBorder(
                BORDER_ACCENT, 2
        ));

        btn.setFocusPainted(false);

        btn.setCursor(Cursor.getPredefinedCursor(
                Cursor.HAND_CURSOR
        ));

        btn.addActionListener(action);

        return btn;
    }

    // =========================
    // START GAME
    // =========================

    private void startGame() {
        GameWorld world = new GameWorld(mapPath);

        try {
            world.initialize();

        } catch (IllegalStateException ex) {
            JOptionPane.showMessageDialog(
                    frame,
                    ex.getMessage(),
                    "Map Error",
                    JOptionPane.ERROR_MESSAGE
            );
            return;
        }

        SwingInputHandler input = new SwingInputHandler();

        var map = world.getCurrentMap();

        GamePanel panel = new GamePanel(
                assets,
                map.getWidth(),
                map.getHeight()
        );

        panel.addKeyListener(input);

        frame.setContentPane(panel);
        frame.pack();
        frame.setLocationRelativeTo(null);

        SwingUtilities.invokeLater(
                panel::requestFocusInWindow
        );

        GameLoop loop = new GameLoop(
                world, input, panel
        );

        this.activeLoop = loop;

        Thread loopThread = new Thread(() -> {
            loop.run();

            SwingUtilities.invokeLater(() -> {
                if (loop.getFailure() != null) {
                    JOptionPane.showMessageDialog(
                            frame,
                            String.valueOf(loop.getFailure()),
                            "Error",
                            JOptionPane.ERROR_MESSAGE
                    );
                }

                activeLoop = null;
                showMenu();
            });

        }, "GameLoop-GUI");

        loopThread.setDaemon(true);
        loopThread.start();
    }

    // =========================
    // ASSET DIRECTORY
    // =========================

    private static Path resolveAssetDir(String[] args) {
        if (args.length > 1) {
            return Path.of(args[1]);
        }

        if (Files.isDirectory(Path.of("assets"))) {
            return Path.of("assets");
        }

        return Path.of("Asset");
    }

    public static void main(String[] args) {
        Path map = Path.of(
                args.length > 0
                        ? args[0]
                        : DEFAULT_MAP
        );

        Path assetDir = resolveAssetDir(args);

        SwingUtilities.invokeLater(
                () -> new GuiMain(map, assetDir)
        );
    }

    // =========================
    // BACKGROUND PANEL
    // =========================

    private static final Dimension SCREEN_SIZE =
            new Dimension(672, 544);

    private static final class BackgroundPanel extends JPanel {

        private final BufferedImage background;

        private Component overlay;
        private float overlayCenterY = 0.5f;

        private BackgroundPanel(BufferedImage background) {
            this.background = background;

            setLayout(null);
            setPreferredSize(SCREEN_SIZE);
        }

        public void setOverlay(
                Component component,
                float centerY) {

            if (overlay != null) {
                remove(overlay);
            }

            overlay = component;
            overlayCenterY = centerY;

            add(overlay);

            revalidate();
            repaint();
        }

        @Override
        public void doLayout() {
            if (overlay == null) {
                return;
            }

            Dimension size = overlay.getPreferredSize();

            int x = (getWidth() - size.width) / 2;

            int y = Math.round(
                    getHeight() * overlayCenterY
                            - size.height / 2f
            );

            overlay.setBounds(
                    x, y, size.width, size.height
            );
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);

            if (background == null) {
                return;
            }

            Graphics2D g2 = (Graphics2D) g.create();

            g2.setRenderingHint(
                    RenderingHints.KEY_INTERPOLATION,
                    RenderingHints.VALUE_INTERPOLATION_BILINEAR
            );

            g2.drawImage(
                    background,
                    0, 0,
                    getWidth(), getHeight(),
                    this
            );

            g2.dispose();
        }
    }
}
