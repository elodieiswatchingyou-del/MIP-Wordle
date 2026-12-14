package com.enigma.mipwordle;

import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.AsyncPlayerChatEvent;

public final class GuessListener implements Listener {
    private final GameManager gameManager;

    public GuessListener(GameManager gameManager) {
        this.gameManager = gameManager;
    }

    @EventHandler
    public void onChat(AsyncPlayerChatEvent event) {
        if (!gameManager.isListening(event.getPlayer())) {
            return;
        }

        event.setCancelled(true);
        String message = event.getMessage();
        gameManager.submitGuessAsync(event.getPlayer(), message);
    }
}
