/* Decompiler 240ms, total 668ms, lines 272 */
package ru.javaroot.maintenance;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.UUID;
import net.kyori.adventure.bossbar.BossBar;
import net.kyori.adventure.bossbar.BossBar.Color;
import net.kyori.adventure.bossbar.BossBar.Overlay;
import net.kyori.adventure.text.Component;
import org.bukkit.Bukkit;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.scheduler.BukkitRunnable;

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
   public long scheduledTaskEndTime = 0L;
   public boolean customMotdEnabled;
   public String customMotdMessage;
   public boolean allowTechworkJoin;

   public boolean isCustomMotdEnabled() {
      return this.customMotdEnabled;
   }

   public String getCustomMotdMessage() {
      return this.customMotdMessage;
   }

   public void onEnable() {
      instance = this;
      this.configManager = new ConfigManager(this);
      this.configManager.saveDefaultConfig();
      this.configManager.reloadConfig();
      this.messageManager = new MessageManager(this);
      this.messageManager.saveDefaultMessages();
      this.messageManager.reloadMessages();
      this.loadWhitelistedPlayers();
      this.loadWhitelistedUsernames();
      this.loadAllowTechworkJoinSetting();
      this.loadCustomMotdSettings();
      this.getServer().getPluginManager().registerEvents(this, this);
      this.getServer().getPluginManager().registerEvents(new ServerListPingListener(this), this);
      this.getCommand("tw").setExecutor(new TechWork(this));
      this.getCommand("tw").setTabCompleter(new TechWork(this));
      if (this.configManager.getConfig().getBoolean("techwork.enabled", false)) {
         this.enableTechworkMode();
      }

   }

   public void onDisable() {
      if (this.techworkMode) {
         this.disableTechworkMode();
      }

      instance = null;
   }

   public static MaintenanceMode getInstance() {
      return instance;
   }

   public boolean isTechworkMode() {
      return this.techworkMode;
   }

   public void toggleTechworkMode(CommandSender sender) {
      if (this.techworkMode) {
         this.disableTechworkMode();
         this.messageManager.sendMessage(sender, "techwork.disabled");
      } else {
         this.enableTechworkMode();
         this.messageManager.sendMessage(sender, "techwork.enabled");
      }

   }

   public void resetScheduledTaskTime() {
      this.scheduledTaskEndTime = 0L;
   }

   private void enableTechworkMode() {
      this.techworkMode = true;
      this.configManager.getConfig().set("techwork.enabled", true);
      this.configManager.saveConfig();
      this.resetScheduledTaskTime();
      this.kickNonWhitelistedPlayers();
      this.createBossBar();
      this.getLogger().info("Techwork mode enabled");
   }

   private void disableTechworkMode() {
      this.techworkMode = false;
      this.configManager.getConfig().set("techwork.enabled", false);
      this.configManager.saveConfig();
      this.resetScheduledTaskTime();
      this.removeBossBar();
      this.getLogger().info("Techwork mode disabled");
   }

   private void createBossBar() {
      String bossBarMessage = this.messageManager.getMessage("bossbar.message");
      Component component = HEXPreobraZovator.parse(bossBarMessage);
      Color color = Color.valueOf(this.configManager.getConfig().getString("bossbar.color", "RED").toUpperCase());
      String overlayStr = this.configManager.getConfig().getString("bossbar.overlay", "PROGRESS").toUpperCase();
      if ("SOLID".equals(overlayStr)) {
         overlayStr = "PROGRESS";
      } else if (overlayStr.startsWith("SEGMENTED_")) {
         overlayStr = "NOTCHED_" + overlayStr.substring(10);
      }

      Overlay overlay = Overlay.valueOf(overlayStr);
      this.bossBar = BossBar.bossBar(component, 1.0F, color, overlay);
      Iterator var6 = Bukkit.getOnlinePlayers().iterator();

      while(var6.hasNext()) {
         Player player = (Player)var6.next();
         if (player.hasPermission("techwork.bypass")) {
            player.showBossBar(this.bossBar);
         }
      }

   }

   private void removeBossBar() {
      if (this.bossBar != null) {
         Iterator var1 = Bukkit.getOnlinePlayers().iterator();

         while(var1.hasNext()) {
            Player player = (Player)var1.next();
            player.hideBossBar(this.bossBar);
         }

         this.bossBar = null;
      }

   }

   private void kickNonWhitelistedPlayers() {
      String kickMessage = this.messageManager.getMessage("kick.message");
      Component component = HEXPreobraZovator.parse(kickMessage);
      Iterator var3 = Bukkit.getOnlinePlayers().iterator();

      while(var3.hasNext()) {
         Player player = (Player)var3.next();
         if (!this.isWhitelisted(player.getUniqueId()) && !player.hasPermission("techwork.bypass") && !this.isWhitelistedUsername(player.getName()) && !this.hasTechworkJoinPermission(player)) {
            player.kick(component);
         }
      }

   }

   @EventHandler
   public void onPlayerJoin(PlayerJoinEvent event) {
      final Player player = event.getPlayer();
      if (this.techworkMode && !this.isWhitelisted(player.getUniqueId()) && !player.hasPermission("techwork.bypass") && !this.isWhitelistedUsername(player.getName()) && !this.hasTechworkJoinPermission(player)) {
         String kickMessage = this.messageManager.getMessage("kick.message");
         final Component component = HEXPreobraZovator.parse(kickMessage);
         (new BukkitRunnable() {
            public void run() {
               player.kick(component);
            }
         }).runTaskLater(this, 1L);
      } else if (this.techworkMode && player.hasPermission("techwork.bypass") && this.bossBar != null) {
         player.showBossBar(this.bossBar);
      }

   }

   public void loadWhitelistedPlayers() {
      this.whitelistedPlayers = new ArrayList();
      List<String> uuidStrings = this.configManager.getConfig().getStringList("whitelisted-players");
      Iterator var2 = uuidStrings.iterator();

      while(var2.hasNext()) {
         String uuidString = (String)var2.next();

         try {
            this.whitelistedPlayers.add(UUID.fromString(uuidString));
         } catch (IllegalArgumentException var5) {
            this.getLogger().warning("Invalid UUID in whitelisted-players: " + uuidString);
         }
      }

   }

   public void loadWhitelistedUsernames() {
      this.whitelistedUsernames = this.configManager.getConfig().getStringList("whitelisted-usernames");
   }

   public void loadAllowTechworkJoinSetting() {
      this.allowTechworkJoin = this.configManager.getConfig().getBoolean("allow-techwork-join", false);
   }

   public void loadCustomMotdSettings() {
      this.customMotdEnabled = this.configManager.getConfig().getBoolean("motd.enabled", false);
      this.customMotdMessage = this.configManager.getConfig().getString("motd.message", "&#ff5555Сервер находится в режиме технических работ");
   }

   public boolean isWhitelisted(UUID uuid) {
      return this.whitelistedPlayers.contains(uuid);
   }

   public boolean isWhitelistedUsername(String username) {
      return this.whitelistedUsernames.contains(username);
   }

   public boolean hasTechworkJoinPermission(Player player) {
      return this.allowTechworkJoin && player.hasPermission("techwork.join");
   }

   public void addWhitelistedPlayer(UUID uuid) {
      if (!this.whitelistedPlayers.contains(uuid)) {
         this.whitelistedPlayers.add(uuid);
         List<String> uuidStrings = new ArrayList();
         Iterator var3 = this.whitelistedPlayers.iterator();

         while(var3.hasNext()) {
            UUID whitelistedUuid = (UUID)var3.next();
            uuidStrings.add(whitelistedUuid.toString());
         }

         this.configManager.getConfig().set("whitelisted-players", uuidStrings);
         this.configManager.saveConfig();
      }

   }

   public void removeWhitelistedPlayer(UUID uuid) {
      this.whitelistedPlayers.remove(uuid);
      List<String> uuidStrings = new ArrayList();
      Iterator var3 = this.whitelistedPlayers.iterator();

      while(var3.hasNext()) {
         UUID whitelistedUuid = (UUID)var3.next();
         uuidStrings.add(whitelistedUuid.toString());
      }

      this.configManager.getConfig().set("whitelisted-players", uuidStrings);
      this.configManager.saveConfig();
   }

   public void addWhitelistedUsername(String username) {
      if (!this.whitelistedUsernames.contains(username)) {
         this.whitelistedUsernames.add(username);
         this.configManager.getConfig().set("whitelisted-usernames", this.whitelistedUsernames);
         this.configManager.saveConfig();
      }

   }

   public void removeWhitelistedUsername(String username) {
      this.whitelistedUsernames.remove(username);
      this.configManager.getConfig().set("whitelisted-usernames", this.whitelistedUsernames);
      this.configManager.saveConfig();
   }
}
