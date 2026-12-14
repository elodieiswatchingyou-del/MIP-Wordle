package com.enigma.mipwordle;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.command.BlockCommandSender;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public final class GameManager {
    public static final double RANGE = 24.0;
    private static final String ANSWER = "UMBRA";
    private static final String PASSWORD = "20202";

    private final MIPWordle plugin;
    private final WordChecker checker;
    private final List<String[]> board = new ArrayList<>();

    private UUID worldId;
    private Location center;
    private boolean active;
    private boolean solved;

    public GameManager(MIPWordle plugin, WordChecker checker) {
        this.plugin = plugin;
        this.checker = checker;
    }

    public void start(CommandSender sender) {
        Location startLocation = null;
        if (sender instanceof BlockCommandSender blockSender) {
            startLocation = blockSender.getBlock().getLocation().add(0.5, 0.5, 0.5);
        } else if (sender instanceof Player player) {
            startLocation = player.getLocation().clone();
        } else {
            sender.sendMessage("Console cannot determine a terminal location. Run this command from a command block or in-game.");
            return;
        }

        center = startLocation.clone();
        worldId = center.getWorld().getUID();
        board.clear();
        active = true;
        solved = false;

        broadcast(Component.text("词汇识别终端", NamedTextColor.AQUA));
        broadcast(Component.text("系统已启动词汇验证程序。", NamedTextColor.WHITE));
        broadcast(Component.text("请输入一个由五个字母组成的有效英文单词。", NamedTextColor.WHITE));
        broadcast(Component.text("系统将根据输入结果提供匹配反馈：", NamedTextColor.WHITE));
        broadcast(Component.text("■ ", NamedTextColor.GREEN).append(Component.text("绿色：字母及其位置均正确。", NamedTextColor.WHITE)));
        broadcast(Component.text("■ ", NamedTextColor.YELLOW).append(Component.text("黄色：字母正确，但位置错误。", NamedTextColor.WHITE)));
        broadcast(Component.text("■ ", NamedTextColor.DARK_GRAY).append(Component.text("灰色：该字母不包含在目标单词中。", NamedTextColor.WHITE)));
        broadcast(Component.text("请根据每次反馈调整输入，直至完成词汇匹配。", NamedTextColor.WHITE));
        broadcast(Component.text("验证成功后，将显示监控室访问密码。", NamedTextColor.WHITE));
    }

    public void reset(CommandSender sender) {
        board.clear();
        active = false;
        solved = false;
        center = null;
        worldId = null;
        sender.sendMessage("MIP-Wordle terminal has been reset.");
    }

    public void status(CommandSender sender) {
        sender.sendMessage("MIP-Wordle: " + (active ? (solved ? "solved" : "active") : "inactive")
                + ", guesses: " + board.size()
                + (center == null ? "" : ", center: " + center.getBlockX() + " " + center.getBlockY() + " " + center.getBlockZ()));
    }

    public boolean isListening(Player player) {
        return active && !solved && isInRange(player.getLocation());
    }

    public void submitGuessAsync(Player player, String rawGuess) {
        Bukkit.getScheduler().runTask(plugin, () -> submitGuess(player, rawGuess));
    }

    public void submitGuess(Player player, String rawGuess) {
        if (!isListening(player)) {
            return;
        }

        String guess = checker.normalize(rawGuess);
        if (!checker.isValid(guess)) {
            player.sendMessage(Component.text("请输入有效的五字母英文单词。", NamedTextColor.RED));
            return;
        }

        String[] feedback = checker.evaluate(guess, ANSWER);
        board.add(feedback);

        Component resultLine = Component.text(player.getName() + "：", NamedTextColor.AQUA)
                .append(Component.text(guess + "  ", NamedTextColor.WHITE));
        for (String mark : feedback) {
            NamedTextColor color = switch (mark) {
                case "G" -> NamedTextColor.GREEN;
                case "Y" -> NamedTextColor.YELLOW;
                default -> NamedTextColor.DARK_GRAY;
            };
            resultLine = resultLine.append(Component.text("■", color));
        }
        broadcast(resultLine);

        if (guess.equals(ANSWER)) {
            solved = true;
            broadcast(Component.text("词汇匹配完成。", NamedTextColor.GREEN));
            broadcast(Component.text("验证通过。", NamedTextColor.GREEN));
            broadcast(Component.text("监控室访问权限认证成功。", NamedTextColor.GREEN));
            broadcast(Component.text("监控室密码：" + PASSWORD, NamedTextColor.GOLD));
        }
    }

    private boolean isInRange(Location location) {
        if (center == null || location.getWorld() == null || !location.getWorld().getUID().equals(worldId)) {
            return false;
        }
        return location.distanceSquared(center) <= RANGE * RANGE;
    }

    private void broadcast(Component message) {
        World world = center == null ? null : center.getWorld();
        if (world == null) {
            return;
        }
        for (Player player : world.getPlayers()) {
            if (isInRange(player.getLocation())) {
                player.sendMessage(message);
            }
        }
    }

    public void shutdown() {
        active = false;
        board.clear();
    }
}
