package nangorblast;

import nangorblast.ui.gui.GuiMain;

import java.util.Arrays;

/**
 * Titik masuk program. Nangor Blast dijalankan lewat GUI (Swing).
 * Argumen opsional: [--gui] [path map] [path folder assets].
 * Flag --gui tetap diterima agar perintah lama tetap berfungsi.
 */
public class Main {
    public static void main(String[] args) {
        String[] guiArgs = args;
        if (args.length > 0 && args[0].equalsIgnoreCase("--gui")) {
            guiArgs = Arrays.copyOfRange(args, 1, args.length);
        }
        GuiMain.main(guiArgs);
    }
}
