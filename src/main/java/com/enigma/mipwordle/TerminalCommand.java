package com.enigma.mipwordle;

import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;

import java.util.List;

public final class TerminalCommand implements CommandExecutor, TabCompleter {
    private final GameManager gameManager;

    public TerminalCommand(GameManager gameManager) {
        this.gameManager = gameManager;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!sender.hasPermission("mipwordle.admin")) {
            sender.sendMessage("You do not have permission to manage MIP-Wordle.");
            return true;
        }

        if (args.length != 1) {
            sender.sendMessage("Usage: /mipwordle <start|reset|status>");
            return true;
        }

        switch (args[0].toLowerCase()) {
            case "start" -> gameManager.start(sender);
            case "reset" -> gameManager.reset(sender);
            case "status" -> gameManager.status(sender);
            default -> sender.sendMessage("Usage: /mipwordle <start|reset|status>");
        }
        return true;
    }

    @Override
    public List<String> onTabComplete(CommandSender sender, Command command, String alias, String[] args) {
        if (args.length == 1) {
            return List.of("start", "reset", "status").stream()
                    .filter(value -> value.startsWith(args[0].toLowerCase()))
                    .toList();
        }
        return List.of();
    }
}
