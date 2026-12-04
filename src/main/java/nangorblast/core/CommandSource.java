package nangorblast.core;

// Kalau Command.java bukan di package core, tambahkan import-nya di sini
// misal: import nangorblast.ui.Command;

public interface CommandSource {
    Command poll();
}