package com.example.achievementreward;

import org.bukkit.Bukkit;
import org.bukkit.command.*;
import org.bukkit.entity.Player;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.*;

public class RewardCommand implements CommandExecutor, TabCompleter {

    private final JavaPlugin plugin;
    private final ConfigManager configManager;
    private final AdvancementGUI advancementGUI;

    public RewardCommand(JavaPlugin plugin, ConfigManager configManager, AdvancementGUI advancementGUI) {
        this.plugin = plugin;
        this.configManager = configManager;
        this.advancementGUI = advancementGUI;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command,
                             String label, String[] args) {
        if (args.length == 0) {
            sendUsage(sender, label);
            return true;
        }

        switch (args[0].toLowerCase()) {
            case "gui":
                return handleGui(sender);
            case "reload":
                return handleReload(sender);
            case "add":
                return handleAdd(sender, args);
            case "remove":
                return handleRemove(sender, args);
            case "list":
                return handleList(sender, args);
            case "test":
                return handleTest(sender, args);
            default:
                sendUsage(sender, label);
                return true;
        }
    }

    private boolean handleGui(CommandSender sender) {
        if (!(sender instanceof Player player)) {
            sender.sendMessage("§cOnly players can open the GUI.");
            return true;
        }
        advancementGUI.openMainMenu(player);
        return true;
    }

    private void sendUsage(CommandSender sender, String label) {
        sender.sendMessage("§6==== AchievementReward Help ====");
        sender.sendMessage("§e/" + label + " gui §7- Open achievement progress GUI (all players)");
        sender.sendMessage("§e/" + label + " reload §7- Reload config from file (admin)");
        sender.sendMessage("§e/" + label + " add <advancement> <command> §7- Add a reward command (admin)");
        sender.sendMessage("§e/" + label + " remove <advancement> [index] §7- Remove reward(s) (admin)");
        sender.sendMessage("§e/" + label + " list [page] §7- List all configured rewards (admin)");
        sender.sendMessage("§e/" + label + " test <player> <advancement> §7- Test trigger a reward (admin)");
        sender.sendMessage("§7Placeholders: %player%, %advancement%, %advancement_name%");
    }

    private boolean handleReload(CommandSender sender) {
        if (!sender.hasPermission("achievementreward.reload")) {
            sender.sendMessage("§cNo permission.");
            return true;
        }
        configManager.loadConfig();
        sender.sendMessage("§aConfig reloaded! " + configManager.getRewardCount() + " reward group(s) loaded.");
        return true;
    }

    private boolean handleAdd(CommandSender sender, String[] args) {
        if (!sender.hasPermission("achievementreward.admin")) {
            sender.sendMessage("§cNo permission.");
            return true;
        }
        if (args.length < 3) {
            sender.sendMessage("§cUsage: /achreward add <advancement_key> <command>");
            sender.sendMessage("§7Example: /achreward add minecraft:story/mine_stone give %player% diamond 1");
            return true;
        }
        String advancementKey = args[1];
        // Join remaining args as the command
        String commandStr = String.join(" ", Arrays.copyOfRange(args, 2, args.length));
        configManager.addReward(advancementKey, commandStr);
        sender.sendMessage("§aAdded reward for §e" + advancementKey + "§a: §f" + commandStr);
        return true;
    }

    private boolean handleRemove(CommandSender sender, String[] args) {
        if (!sender.hasPermission("achievementreward.admin")) {
            sender.sendMessage("§cNo permission.");
            return true;
        }
        if (args.length < 2) {
            sender.sendMessage("§cUsage: /achreward remove <advancement_key> [index]");
            sender.sendMessage("§7Omit index to remove all commands for an advancement");
            return true;
        }
        String advancementKey = args[1];

        if (args.length >= 3) {
            try {
                int index = Integer.parseInt(args[2]) - 1; // 1-based for users
                if (configManager.removeReward(advancementKey, index)) {
                    sender.sendMessage("§aRemoved command #" + args[2] + " for §e" + advancementKey);
                } else {
                    sender.sendMessage("§cInvalid index for advancement " + advancementKey);
                }
            } catch (NumberFormatException e) {
                sender.sendMessage("§cIndex must be a number.");
            }
        } else {
            if (configManager.removeAllRewards(advancementKey)) {
                sender.sendMessage("§aRemoved all rewards for §e" + advancementKey);
            } else {
                sender.sendMessage("§cNo rewards found for advancement " + advancementKey);
            }
        }
        return true;
    }

    private boolean handleList(CommandSender sender, String[] args) {
        Map<String, List<String>> allRewards = configManager.getAllRewards();
        if (allRewards.isEmpty()) {
            sender.sendMessage("§7No rewards configured.");
            return true;
        }

        int page = 1;
        if (args.length >= 2) {
            try {
                page = Integer.parseInt(args[1]);
            } catch (NumberFormatException e) {
                page = 1;
            }
        }

        int perPage = 10;
        List<String> keys = new ArrayList<>(allRewards.keySet());
        int totalPages = (int) Math.ceil((double) keys.size() / perPage);
        if (page < 1) page = 1;
        if (page > totalPages) page = totalPages;

        int start = (page - 1) * perPage;
        int end = Math.min(start + perPage, keys.size());

        sender.sendMessage("§6==== Achievement Rewards (Page " + page + "/" + totalPages + ") ====");
        for (int i = start; i < end; i++) {
            String key = keys.get(i);
            List<String> commands = allRewards.get(key);
            sender.sendMessage("§e" + key + " §7(" + commands.size() + " command(s))");
            for (int j = 0; j < commands.size(); j++) {
                sender.sendMessage("  §7[" + (j + 1) + "] §f" + commands.get(j));
            }
        }
        return true;
    }

    private boolean handleTest(CommandSender sender, String[] args) {
        if (!sender.hasPermission("achievementreward.admin")) {
            sender.sendMessage("§cNo permission.");
            return true;
        }
        if (args.length < 3) {
            sender.sendMessage("§cUsage: /achreward test <player> <advancement_key>");
            return true;
        }

        Player target = Bukkit.getPlayer(args[1]);
        if (target == null) {
            sender.sendMessage("§cPlayer not found: " + args[1]);
            return true;
        }

        String advancementKey = args[2];
        List<String> commands = configManager.matchCommands(advancementKey);
        if (commands == null || commands.isEmpty()) {
            sender.sendMessage("§cNo rewards configured for advancement: " + advancementKey);
            return true;
        }

        String advancementName = advancementKey.contains("/")
                ? advancementKey.substring(advancementKey.lastIndexOf('/') + 1).replace('_', ' ')
                : advancementKey;

        for (String cmd : commands) {
            String processed = cmd
                    .replace("%player%", target.getName())
                    .replace("%advancement%", advancementKey)
                    .replace("%advancement_name%", advancementName);
            Bukkit.getGlobalRegionScheduler().execute(plugin, () -> {
                Bukkit.dispatchCommand(Bukkit.getConsoleSender(), processed);
            });
        }
        sender.sendMessage("§aTest executed: " + commands.size() + " command(s) for " + target.getName());
        return true;
    }

    @Override
    public List<String> onTabComplete(CommandSender sender, Command command,
                                       String label, String[] args) {
        if (args.length == 1) {
            List<String> subs = Arrays.asList("gui", "add", "remove", "list", "reload", "test");
            return filterStartsWith(subs, args[0]);
        }

        if (args.length == 2) {
            switch (args[0].toLowerCase()) {
                case "add":
                case "remove":
                    return filterStartsWith(new ArrayList<>(configManager.getAllRewards().keySet()), args[1]);
                case "test":
                    // Suggest online player names
                    List<String> names = new ArrayList<>();
                    for (Player p : Bukkit.getOnlinePlayers()) {
                        names.add(p.getName());
                    }
                    return filterStartsWith(names, args[1]);
            }
        }

        if (args.length == 3 && args[0].equalsIgnoreCase("test")) {
            return filterStartsWith(new ArrayList<>(configManager.getAllRewards().keySet()), args[2]);
        }

        return Collections.emptyList();
    }

    private List<String> filterStartsWith(List<String> options, String prefix) {
        List<String> result = new ArrayList<>();
        String lower = prefix.toLowerCase();
        for (String option : options) {
            if (option.toLowerCase().startsWith(lower)) {
                result.add(option);
            }
        }
        return result;
    }
}
