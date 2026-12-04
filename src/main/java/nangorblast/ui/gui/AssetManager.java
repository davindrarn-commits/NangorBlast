package nangorblast.ui.gui;

import java.awt.Font;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.Map;

import javax.imageio.ImageIO;

import nangorblast.core.Direction;

public class AssetManager {
    private final Path root;
    private final Map<String, BufferedImage> cache = new HashMap<>();
    private final Font baseTitleFont;
    private final Font baseBodyFont;

    public AssetManager(Path assetRoot) {
        this.root = assetRoot;
        preloadAll();
        this.baseTitleFont = loadBaseFont("fonts/PressStart2P-Regular.ttf");
        this.baseBodyFont = loadBaseFont("fonts/VT323-Regular.ttf");
    }

    private Font loadBaseFont(String relPath) {
        try {
            File fontFile = root.resolve(relPath).toFile();
            return Font.createFont(Font.TRUETYPE_FONT, fontFile);
        } catch (Exception e) {
            return new Font("Monospaced", Font.BOLD, 12);
        }
    }

    public Font titleFont(float size) {
        return baseTitleFont.deriveFont(Font.PLAIN, size);
    }

    public Font bodyFont(float size) {
        return baseBodyFont.deriveFont(Font.PLAIN, size);
    }

    private void preloadAll() {
        String[] files = {
            "block_destructible.png", "block_indestructible.png",
            "bomb_normal.png", "bomb_pumped.png", "bomb_remote.png",
            "exit.png", "explosion.png", "floor.png",
            "gate_closed.png", "gate_open.png", "logo.png",

            // Cover dan panduan permainan
            "title_screen.png", "how_to_play.png",

            "powerUp_bomb.png", "powerUp_fire.png", "powerUp_heart.png",
            "powerUp_remote.png", "powerUp_speed.png",
            "switch.png", "warning.png", "water_tile.png", "wave.png",
            "bos/leviathan.png",
            "enemy/enemy_down.png", "enemy/enemy_left.png",
            "enemy/enemy_right.png", "enemy/enemy_up.png",
            "player/player_down.png", "player/player_down_left.png",
            "player/player_down_right.png",
            "player/player_left.png", "player/player_left_left.png",
            "player/player_left_right.png",
            "player/player_right.png", "player/player_right_left.png",
            "player/player_right_right.png",
            "player/player_up.png", "player/player_up_left.png",
            "player/player_up_right.png"
        };

        for (String relPath : files) {
            try {
                BufferedImage img = ImageIO.read(
                    root.resolve(relPath).toFile()
                );

                if (img == null) {
                    throw new IOException(
                        "Format gambar tidak dikenali: " + relPath
                    );
                }

                cache.put(relPath, img);

            } catch (IOException e) {
                throw new IllegalStateException(
                    "Gagal memuat asset: " + root.resolve(relPath), e
                );
            }
        }
    }

    public BufferedImage get(String key) {
        return cache.get(key);
    }

    public BufferedImage getPlayerSprite(Direction dir, int stepFrame) {
        String d = dir.name().toLowerCase();

        return switch (stepFrame) {
            case 1 -> get("player/player_" + d + "_left.png");
            case 2 -> get("player/player_" + d + "_right.png");
            default -> get("player/player_" + d + ".png");
        };
    }

    public BufferedImage getEnemySprite(Direction dir) {
        return get("enemy/enemy_" + dir.name().toLowerCase() + ".png");
    }
}
