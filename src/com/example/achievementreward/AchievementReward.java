package com.example.achievementreward;

import org.bukkit.plugin.java.JavaPlugin;

public final class AchievementReward extends JavaPlugin {

    private ConfigManager configManager;
    private AdvancementListener advancementListener;
    private AdvancementGUI advancementGUI;

    @Override
    public void onEnable() {
        saveDefaultConfig();
        configManager = new ConfigManager(this);
        advancementListener = new AdvancementListener(this, configManager);
        advancementGUI = new AdvancementGUI(this, configManager);

        getServer().getPluginManager().registerEvents(advancementListener, this);
        getServer().getPluginManager().registerEvents(advancementGUI, this);

        RewardCommand rewardCommand = new RewardCommand(this, configManager, advancementGUI);
        var cmd = getCommand("achievementreward");
        if (cmd != null) {
            cmd.setExecutor(rewardCommand);
            cmd.setTabCompleter(rewardCommand);
        }

        getLogger().info("AchievementReward plugin enabled!");
    }

    @Override
    public void onDisable() {
        getLogger().info("AchievementReward plugin disabled!");
    }

    @Override
    public void saveDefaultConfig() {
        saveResource("config.yml", false);
    }

    public ConfigManager getConfigManager() {
        return configManager;
    }
}
