package ru.javaroot.maintenance;

import java.io.File;
import java.io.IOException;

import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.configuration.file.YamlConfiguration;

public class ConfigManager {
   private final MaintenanceMode plugin;
   private FileConfiguration config;
   private File configFile;

   public ConfigManager(MaintenanceMode plugin) {
      this.plugin = plugin;
      this.configFile = new File(plugin.getDataFolder(), "config.yml");
      this.createDefaultConfig();
   }

   private void createDefaultConfig() {
      if (!this.configFile.exists()) {
         this.plugin.saveResource("config.yml", false);
      }

   }

   public void reloadConfig() {
      this.config = YamlConfiguration.loadConfiguration(this.configFile);
   }

   public FileConfiguration getConfig() {
      if (this.config == null) {
         this.reloadConfig();
      }

      return this.config;
   }

   public void saveConfig() {
      try {
         this.getConfig().save(this.configFile);
      } catch (IOException var2) {
         this.plugin.getLogger().severe("Could not save config to " + String.valueOf(this.configFile));
         var2.printStackTrace();
      }

   }

   public void saveDefaultConfig() {
      if (!this.configFile.exists()) {
         this.plugin.saveResource("config.yml", false);
      }

   }
}