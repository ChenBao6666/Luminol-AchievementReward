package com.example.achievementreward;

import io.papermc.paper.advancement.AdvancementDisplay;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.serializer.plain.PlainTextComponentSerializer;
import org.bukkit.Bukkit;
import org.bukkit.NamespacedKey;
import org.bukkit.advancement.Advancement;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerAdvancementDoneEvent;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.List;

public class AdvancementListener implements Listener {

    private final JavaPlugin plugin;
    private final ConfigManager configManager;

    public AdvancementListener(JavaPlugin plugin, ConfigManager configManager) {
        this.plugin = plugin;
        this.configManager = configManager;
    }

    @EventHandler(priority = EventPriority.NORMAL, ignoreCancelled = true)
    public void onAdvancementDone(PlayerAdvancementDoneEvent event) {
        Player player = event.getPlayer();
        Advancement advancement = event.getAdvancement();
        NamespacedKey key = advancement.getKey();
        String fullKey = key.toString();

        List<String> commands = configManager.matchCommands(fullKey);
        if (commands == null || commands.isEmpty()) {
            return;
        }

        String advancementName = getAdvancementName(advancement);

        plugin.getLogger().info("Player " + player.getName()
                + " earned advancement " + fullKey + " - executing " + commands.size() + " reward command(s)");

        // Send private message to the player on their region thread
        player.sendMessage("§6[成就奖励] §a恭喜完成成就 §e" + advancementName + " §a，奖励已发放！");

        for (String cmd : commands) {
            String processed = cmd
                    .replace("%player%", player.getName())
                    .replace("%advancement%", fullKey)
                    .replace("%advancement_name%", advancementName);

            // Must use GlobalRegionScheduler on Folia/Luminol
            Bukkit.getGlobalRegionScheduler().execute(plugin, () -> {
                Bukkit.dispatchCommand(Bukkit.getConsoleSender(), processed);
            });
        }
    }

    private String getAdvancementName(Advancement advancement) {
        String key = advancement.getKey().toString();
        // Try Chinese name first
        String chineseName = AdvancementGUI.CHINESE_NAMES.get(key);
        if (chineseName != null) {
            return chineseName;
        }
        // Fall back to display title
        AdvancementDisplay display = advancement.getDisplay();
        if (display != null) {
            Component title = display.title();
            if (title != null) {
                return PlainTextComponentSerializer.plainText().serialize(title);
            }
        }
        return advancement.getKey().getKey().replace('/', '_');
    }
}
