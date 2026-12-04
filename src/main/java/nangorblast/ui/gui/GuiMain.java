package nangorblast.ui.gui;

import nangorblast.core.GameLoop;
import nangorblast.core.GameWorld;

import javax.swing.*;
import java.awt.*;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.nio.file.Files;
import java.nio.file.Path;

public class GuiMain {
    private static final String DEFAULT_MAP = "config/blue_resort.txt";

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

    private void showMenu() {
        JPanel menu = new JPanel();
        menu.setLayout(new BoxLayout(menu, BoxLayout.Y_AXIS));
        menu.setBackground(new Color(15, 23, 42));
        menu.setBorder(BorderFactory.createEmptyBorder(30, 60, 30, 60));

        Image logoScaled = assets.get("logo.png").getScaledInstance(340, -1, Image.SCALE_SMOOTH);
        JLabel logoLabel = new JLabel(new ImageIcon(logoScaled));
        logoLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        JButton btnStart = createButton("Start Game", e -> startGame());
        JButton btnHelp = createButton("How to Play", e -> showHowToPlay());
        JButton btnExit = createButton("Exit", e -> System.exit(0));

        menu.add(logoLabel);
        menu.add(Box.createVerticalStrut(24));
        menu.add(btnStart);
        menu.add(Box.createVerticalStrut(12));
        menu.add(btnHelp);
        menu.add(Box.createVerticalStrut(12));
        menu.add(btnExit);

        frame.setContentPane(menu);
        frame.pack();
        frame.setLocationRelativeTo(null);
    }

    private JButton createButton(String text, java.awt.event.ActionListener action) {
        JButton btn = new JButton(text);
        btn.setAlignmentX(Component.CENTER_ALIGNMENT);
        btn.setMaximumSize(new Dimension(220, 42));
        btn.setFont(new Font("SansSerif", Font.BOLD, 16));
        btn.setFocusPainted(false);
        btn.addActionListener(action);
        return btn;
    }

    private void showHowToPlay() {
        JOptionPane.showMessageDialog(frame, """
                Tujuan: Kalahkan seluruh musuh & Boss, lalu capai pintu keluar (X).

                WASD / Panah : Bergerak
                Spasi        : Pasang Bomb
                E            : Detonasi Remote Bomb
                1 / 2 / 3    : Pilih Normal / Pumped / Remote Bomb
                P / C        : Jeda / Lanjut
                R / Q        : Restart / Kembali ke Menu (saat jeda / game over)
                """, "How to Play", JOptionPane.INFORMATION_MESSAGE);
    }

    private void startGame() {
        GameWorld world = new GameWorld(mapPath);
        try {
            world.initialize();
        } catch (IllegalStateException ex) {
            JOptionPane.showMessageDialog(frame, ex.getMessage(), "Map Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        SwingInputHandler input = new SwingInputHandler();
        var map = world.getCurrentMap();
        GamePanel panel = new GamePanel(assets, map.getWidth(), map.getHeight());
        panel.addKeyListener(input);

        frame.setContentPane(panel);
        frame.pack();
        frame.setLocationRelativeTo(null);
        panel.requestFocusInWindow();

        GameLoop loop = new GameLoop(world, input, panel);
        this.activeLoop = loop;

        Thread loopThread = new Thread(() -> {
            loop.run();
            SwingUtilities.invokeLater(() -> {
                if (loop.getFailure() != null) {
                    JOptionPane.showMessageDialog(frame, String.valueOf(loop.getFailure()),
                            "Error", JOptionPane.ERROR_MESSAGE);
                }
                showMenu();
            });
        }, "GameLoop-GUI");
        loopThread.setDaemon(true);
        loopThread.start();
    }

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
        Path map = Path.of(args.length > 0 ? args[0] : DEFAULT_MAP);
        Path assetDir = resolveAssetDir(args);
        SwingUtilities.invokeLater(() -> new GuiMain(map, assetDir));
    }
}