package ru.javaroot.maintenance;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import org.bukkit.Bukkit;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.scheduler.BukkitRunnable;

import net.kyori.adventure.bossbar.BossBar;

public final class MaintenanceMode extends JavaPlugin implements Listener {

    private static MaintenanceMode instance;
    private boolean techworkMode = false;
    private BossBar bossBar;
    private List<UUID> whitelistedPlayers;
    private List<String> whitelistedUsernames;
    public BossBar preMaintenanceBossBar;
    public ConfigManager configManager;
    public MessageManager messageManager;
    public int techworkStartTimeTaskId = -1;
    public long scheduledTaskEndTime = 0; // Time when the scheduled task will execute (in milliseconds)
    public boolean customMotdEnabled;
    public String customMotdMessage;
    public boolean allowTechworkJoin;
    
    
    public boolean isCustomMotdEnabled() {
        return customMotdEnabled;
    }
    
    public String getCustomMotdMessage() {
        return customMotdMessage;
    }

    @Override
    public void onEnable() {
        instance = this;
        
        // Initialize configuration managers
        configManager = new ConfigManager(this);
        configManager.saveDefaultConfig();
        configManager.reloadConfig();
        
        messageManager = new MessageManager(this);
        messageManager.saveDefaultMessages();
        messageManager.reloadMessages();
        
        // Load whitelisted players
        loadWhitelistedPlayers();
        loadWhitelistedUsernames();
        loadAllowTechworkJoinSetting();
        loadCustomMotdSettings();
        
        // Register events
        getServer().getPluginManager().registerEvents(this, this);
        getServer().getPluginManager().registerEvents(new ServerListPingListener(this), this);
        
        // Register command
        getCommand("tw").setExecutor(new TechWork(this));
        getCommand("tw").setTabCompleter(new TechWork(this));
        
        // Initialize boss bar if techwork mode was active before server restart
        if (configManager.getConfig().getBoolean("techwork.enabled", false)) {
            enableTechworkMode();
        }
    }

    @Override
    public void onDisable() {
        // Disable techwork mode when plugin disables
        if (techworkMode) {
            disableTechworkMode();
        }
        instance = null;
    }

    public static MaintenanceMode getInstance() {
        return instance;
    }

    public boolean isTechworkMode() {
        return techworkMode;
    }

    public void toggleTechworkMode(CommandSender sender) {
        if (techworkMode) {
            disableTechworkMode();
            messageManager.sendMessage(sender, "techwork.disabled");
        } else {
            enableTechworkMode();
            messageManager.sendMessage(sender, "techwork.enabled");
        }
    }
    
    // Method to reset scheduled task time
    public void resetScheduledTaskTime() {
        scheduledTaskEndTime = 0;
    }

    private void enableTechworkMode() {
        techworkMode = true;
        configManager.getConfig().set("techwork.enabled", true);
        configManager.saveConfig();
        
        // Reset scheduled task time when enabling techwork mode manually
        resetScheduledTaskTime();
        
        // Kick all non-whitelisted players
        kickNonWhitelistedPlayers();
        
        // Create boss bar
        createBossBar();
        
        getLogger().info("Techwork mode enabled");
    }

    private void disableTechworkMode() {
        techworkMode = false;
        configManager.getConfig().set("techwork.enabled", false);
        configManager.saveConfig();
        
        // Reset scheduled task time when disabling techwork mode
        resetScheduledTaskTime();
        
        // Remove boss bar
        removeBossBar();
        
        getLogger().info("Techwork mode disabled");
    }

    private void createBossBar() {
        String bossBarMessage = messageManager.getMessage("bossbar.message");
        net.kyori.adventure.text.Component component = HEXPreobraZovator.parse(bossBarMessage);
        
        net.kyori.adventure.bossbar.BossBar.Color color = net.kyori.adventure.bossbar.BossBar.Color.valueOf(
            configManager.getConfig().getString("bossbar.color", "RED").toUpperCase()
        );
        String overlayStr = configManager.getConfig().getString("bossbar.overlay", "PROGRESS").toUpperCase();
        // Convert legacy values to valid ones
        if ("SOLID".equals(overlayStr)) {
            overlayStr = "PROGRESS";
        } else if (overlayStr.startsWith("SEGMENTED_")) {
            // Convert SEGMENTED_X to NOTCHED_X
            overlayStr = "NOTCHED_" + overlayStr.substring(10); // Remove "SEGMENTED_"
        }
        net.kyori.adventure.bossbar.BossBar.Overlay overlay = net.kyori.adventure.bossbar.BossBar.Overlay.valueOf(overlayStr);
        
        bossBar = net.kyori.adventure.bossbar.BossBar.bossBar(
            component,
            1.0f,
            color,
            overlay
        );
        
        // Add boss bar to all online players
        for (Player player : Bukkit.getOnlinePlayers()) {
            if (player.hasPermission("techwork.bypass")) {
                player.showBossBar(bossBar);
            }
        }
    }

    private void removeBossBar() {
        if (bossBar != null) {
            for (Player player : Bukkit.getOnlinePlayers()) {
                player.hideBossBar(bossBar);
            }
            bossBar = null;
        }
    }

    private void kickNonWhitelistedPlayers() {
        String kickMessage = messageManager.getMessage("kick.message");
        net.kyori.adventure.text.Component component = HEXPreobraZovator.parse(kickMessage);
        
        for (Player player : Bukkit.getOnlinePlayers()) {
            if (!isWhitelisted(player.getUniqueId()) && !player.hasPermission("techwork.bypass") && !isWhitelistedUsername(player.getName()) && !hasTechworkJoinPermission(player)) {
                player.kick(component);
            }
        }
    }

    @EventHandler
    public void onPlayerJoin(PlayerJoinEvent event) {
        Player player = event.getPlayer();
        
        if (techworkMode && !isWhitelisted(player.getUniqueId()) && !player.hasPermission("techwork.bypass") && !isWhitelistedUsername(player.getName()) && !hasTechworkJoinPermission(player)) {
            String kickMessage = messageManager.getMessage("kick.message");
            net.kyori.adventure.text.Component component = HEXPreobraZovator.parse(kickMessage);
            new BukkitRunnable() {
                @Override
                public void run() {
                    player.kick(component);
                }
            }.runTaskLater(this, 1L); // Delay by 1 tick to ensure player has joined
        } else if (techworkMode && player.hasPermission("techwork.bypass") && bossBar != null) {
            // Show boss bar to admin players
            player.showBossBar(bossBar);
        }
    }

    public void loadWhitelistedPlayers() {
        whitelistedPlayers = new ArrayList<>();
        List<String> uuidStrings = configManager.getConfig().getStringList("whitelisted-players");
        for (String uuidString : uuidStrings) {
            try {
                whitelistedPlayers.add(UUID.fromString(uuidString));
            } catch (IllegalArgumentException e) {
                getLogger().warning("Invalid UUID in whitelisted-players: " + uuidString);
            }
        }
    }

    public void loadWhitelistedUsernames() {
        whitelistedUsernames = configManager.getConfig().getStringList("whitelisted-usernames");
    }

    public void loadAllowTechworkJoinSetting() {
        allowTechworkJoin = configManager.getConfig().getBoolean("allow-techwork-join", false);
    }

    public void loadCustomMotdSettings() {
        customMotdEnabled = configManager.getConfig().getBoolean("motd.enabled", false);
        customMotdMessage = configManager.getConfig().getString("motd.message", "&#ff5555Сервер находится в режиме технических работ");
    }

    public boolean isWhitelisted(UUID uuid) {
        return whitelistedPlayers.contains(uuid);
    }

    public boolean isWhitelistedUsername(String username) {
        return whitelistedUsernames.contains(username);
    }

    public boolean hasTechworkJoinPermission(Player player) {
        return allowTechworkJoin && player.hasPermission("techwork.join");
    }

    public void addWhitelistedPlayer(UUID uuid) {
        if (!whitelistedPlayers.contains(uuid)) {
            whitelistedPlayers.add(uuid);
            List<String> uuidStrings = new ArrayList<>();
            for (UUID whitelistedUuid : whitelistedPlayers) {
                uuidStrings.add(whitelistedUuid.toString());
            }
            configManager.getConfig().set("whitelisted-players", uuidStrings);
            configManager.saveConfig();
        }
    }

    public void removeWhitelistedPlayer(UUID uuid) {
        whitelistedPlayers.remove(uuid);
        List<String> uuidStrings = new ArrayList<>();
        for (UUID whitelistedUuid : whitelistedPlayers) {
            uuidStrings.add(whitelistedUuid.toString());
        }
        configManager.getConfig().set("whitelisted-players", uuidStrings);
        configManager.saveConfig();
    }

    public void addWhitelistedUsername(String username) {
        if (!whitelistedUsernames.contains(username)) {
            whitelistedUsernames.add(username);
            configManager.getConfig().set("whitelisted-usernames", whitelistedUsernames);
            configManager.saveConfig();
        }
    }

    public void removeWhitelistedUsername(String username) {
        whitelistedUsernames.remove(username);
        configManager.getConfig().set("whitelisted-usernames", whitelistedUsernames);
        configManager.saveConfig();
    }
}