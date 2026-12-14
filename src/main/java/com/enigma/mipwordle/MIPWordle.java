package com.enigma.mipwordle;

import org.bukkit.plugin.java.JavaPlugin;

public final class MIPWordle extends JavaPlugin {
    private GameManager gameManager;

    @Override
    public void onEnable() {
        WordChecker wordChecker = new WordChecker(this);
        gameManager = new GameManager(this, wordChecker);

        getServer().getPluginManager().registerEvents(new GuessListener(gameManager), this);

        TerminalCommand terminalCommand = new TerminalCommand(gameManager);
        if (getCommand("mipwordle") != null) {
            getCommand("mipwordle").setExecutor(terminalCommand);
            getCommand("mipwordle").setTabCompleter(terminalCommand);
        }

        getLogger().info("MIP-Wordle enabled.");
    }

    @Override
    public void onDisable() {
        if (gameManager != null) {
            gameManager.shutdown();
        }
    }
}
