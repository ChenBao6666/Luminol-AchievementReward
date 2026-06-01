package com.example.achievementreward;

import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.plugin.java.JavaPlugin;

import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.*;

public class ConfigManager {

    private final JavaPlugin plugin;
    private File configFile;
    private FileConfiguration config;

    // advancement_key -> list of command strings
    private final Map<String, List<String>> rewards = new LinkedHashMap<>();

    public ConfigManager(JavaPlugin plugin) {
        this.plugin = plugin;
        loadConfig();
    }

    public void loadConfig() {
        rewards.clear();
        configFile = new File(plugin.getDataFolder(), "config.yml");

        if (!configFile.exists()) {
            plugin.saveResource("config.yml", false);
        }

        config = YamlConfiguration.loadConfiguration(configFile);

        // Merge with default config to add any missing keys
        InputStream defStream = plugin.getResource("config.yml");
        if (defStream != null) {
            YamlConfiguration defConfig = YamlConfiguration.loadConfiguration(
                    new InputStreamReader(defStream, StandardCharsets.UTF_8));
            config.setDefaults(defConfig);
        }

        // Load rewards from config
        ConfigurationSection rewardsSection = config.getConfigurationSection("rewards");
        if (rewardsSection != null) {
            for (String key : rewardsSection.getKeys(false)) {
                List<String> commands = rewardsSection.getStringList(key + ".commands");
                if (commands != null && !commands.isEmpty()) {
                    rewards.put(key, new ArrayList<>(commands));
                }
            }
        }
    }

    public void saveConfig() {
        // Rebuild config sections
        config.set("rewards", null); // Clear old rewards
        for (Map.Entry<String, List<String>> entry : rewards.entrySet()) {
            config.set("rewards." + entry.getKey() + ".commands", entry.getValue());
        }

        try {
            config.save(configFile);
        } catch (IOException e) {
            plugin.getLogger().severe("Failed to save config: " + e.getMessage());
        }
    }

    public void addReward(String advancementKey, String command) {
        rewards.computeIfAbsent(advancementKey, k -> new ArrayList<>()).add(command);
        saveConfig();
    }

    public boolean removeReward(String advancementKey, int index) {
        List<String> commands = rewards.get(advancementKey);
        if (commands == null) {
            return false;
        }
        if (index < 0 || index >= commands.size()) {
            return false;
        }
        commands.remove(index);
        if (commands.isEmpty()) {
            rewards.remove(advancementKey);
        }
        saveConfig();
        return true;
    }

    public boolean removeAllRewards(String advancementKey) {
        boolean removed = rewards.remove(advancementKey) != null;
        if (removed) {
            saveConfig();
        }
        return removed;
    }

    public List<String> getCommands(String advancementKey) {
        return rewards.get(advancementKey);
    }

    /**
     * Find matching commands for an advancement key using glob matching.
     * First tries exact match, then checks wildcard patterns in order.
     */
    public List<String> matchCommands(String advancementKey) {
        // Exact match first (takes priority)
        List<String> exact = rewards.get(advancementKey);
        if (exact != null && !exact.isEmpty()) {
            return exact;
        }

        // Try wildcard patterns (first match wins)
        for (Map.Entry<String, List<String>> entry : rewards.entrySet()) {
            if (matchGlob(entry.getKey(), advancementKey)) {
                return entry.getValue();
            }
        }

        return null;
    }

    /**
     * Simple glob matching: * matches any sequence of characters.
     */
    private boolean matchGlob(String pattern, String target) {
        if (!pattern.contains("*")) {
            return pattern.equals(target);
        }
        String regex = pattern
                .replace(".", "\\.")
                .replace("*", ".*");
        return target.matches(regex);
    }

    public Map<String, List<String>> getAllRewards() {
        return Collections.unmodifiableMap(rewards);
    }

    public int getRewardCount() {
        return rewards.size();
    }
}
