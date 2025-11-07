/* Decompiler 244ms, total 697ms, lines 413 */
package ru.javaroot.maintenance;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.Iterator;
import java.util.List;
import java.util.TimeZone;

import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import net.kyori.adventure.bossbar.BossBar;
import net.kyori.adventure.bossbar.BossBar.Color;
import net.kyori.adventure.bossbar.BossBar.Overlay;
import net.kyori.adventure.text.Component;

public class TechWork implements CommandExecutor, TabCompleter {
   private final MaintenanceMode plugin;

   public TechWork(MaintenanceMode plugin) {
      this.plugin = plugin;
   }

   public boolean onCommand(@NotNull CommandSender sender, @NotNull Command command, @NotNull String label, String[] args) {
      if (args.length == 0) {
         if (sender.hasPermission("techwork.command.help")) {
            this.plugin.messageManager.sendMessage(sender, "help.header");
            if (sender.hasPermission("techwork.command.toggle")) {
               this.plugin.messageManager.sendMessage(sender, "help.toggle");
            }

            if (sender.hasPermission("techwork.command.reload")) {
               this.plugin.messageManager.sendMessage(sender, "help.reload");
            }

            if (sender.hasPermission("techwork.command.time")) {
               this.plugin.messageManager.sendMessage(sender, "help.time");
            }
         } else {
            this.plugin.messageManager.sendMessage(sender, "no-permission");
         }

         return true;
      } else {
         String subCommand = args[0].toLowerCase();
         byte var7 = -1;
         switch(subCommand.hashCode()) {
         case -1367724422:
            if (subCommand.equals("cancel")) {
               var7 = 5;
            }
            break;
         case -934641255:
            if (subCommand.equals("reload")) {
               var7 = 2;
            }
            break;
         case 3551:
            if (subCommand.equals("on")) {
               var7 = 0;
            }
            break;
         case 109935:
            if (subCommand.equals("off")) {
               var7 = 1;
            }
            break;
         case 113762:
            if (subCommand.equals("set")) {
               var7 = 4;
            }
            break;
         case 3237038:
            if (subCommand.equals("info")) {
               var7 = 6;
            }
            break;
         case 3560141:
            if (subCommand.equals("time")) {
               var7 = 3;
            }
         }

         int hour;
         switch(var7) {
         case 0:
            if (sender.hasPermission("techwork.command.toggle")) {
               if (!this.plugin.isTechworkMode()) {
                  this.plugin.toggleTechworkMode(sender);
               } else {
                  this.plugin.messageManager.sendMessage(sender, "techwork.already-enabled");
               }

               return true;
            }

            this.plugin.messageManager.sendMessage(sender, "no-permission");
            return true;
         case 1:
            if (sender.hasPermission("techwork.command.toggle")) {
               if (this.plugin.isTechworkMode()) {
                  this.plugin.toggleTechworkMode(sender);
               } else {
                  this.plugin.messageManager.sendMessage(sender, "techwork.already-disabled");
               }

               return true;
            }

            this.plugin.messageManager.sendMessage(sender, "no-permission");
            return true;
         case 2:
            if (sender.hasPermission("techwork.command.reload")) {
               this.plugin.configManager.reloadConfig();
               this.plugin.messageManager.reloadMessages();
               this.plugin.loadWhitelistedPlayers();
               this.plugin.loadWhitelistedUsernames();
               this.plugin.loadAllowTechworkJoinSetting();
               this.plugin.loadCustomMotdSettings();
               this.plugin.messageManager.sendMessage(sender, "reload.success");
               return true;
            }

            this.plugin.messageManager.sendMessage(sender, "no-permission");
            return true;
         case 3:
            if (sender.hasPermission("techwork.command.time")) {
               if (args.length == 2) {
                  try {
                     hour = Integer.parseInt(args[1]);
                     if (hour > 0) {
                        this.startMaintenanceWithDelay(sender, hour);
                        return true;
                     }

                     this.plugin.messageManager.sendMessage(sender, "time.invalid");
                     return false;
                  } catch (NumberFormatException var14) {
                     this.plugin.messageManager.sendMessage(sender, "time.invalid");
                     return false;
                  }
               }

               this.plugin.messageManager.sendMessage(sender, "usage.time");
               return false;
            }

            this.plugin.messageManager.sendMessage(sender, "no-permission");
            return false;
         case 4:
            if (sender.hasPermission("techwork.command.set")) {
               if (args.length == 3) {
                  try {
                     hour = Integer.parseInt(args[1]);
                     int minute = Integer.parseInt(args[2]);
                     if (hour >= 0 && hour <= 23 && minute >= 0 && minute <= 59) {
                        this.scheduleMaintenanceAtTime(sender, hour, minute);
                        return true;
                     }

                     this.plugin.messageManager.sendMessage(sender, "time.invalid");
                     return false;
                  } catch (NumberFormatException var13) {
                     this.plugin.messageManager.sendMessage(sender, "time.invalid");
                     return false;
                  }
               }

               this.plugin.messageManager.sendMessage(sender, "usage.set");
               return false;
            }

            this.plugin.messageManager.sendMessage(sender, "no-permission");
            return false;
         case 5:
            if (sender.hasPermission("techwork.command.cancel")) {
               if (this.plugin.techworkStartTimeTaskId != -1) {
                  this.plugin.getServer().getScheduler().cancelTask(this.plugin.techworkStartTimeTaskId);
                  this.plugin.techworkStartTimeTaskId = -1;
                  this.plugin.scheduledTaskEndTime = 0L;
                  this.plugin.messageManager.sendMessage(sender, "time.canceled");
               } else {
                  this.plugin.messageManager.sendMessage(sender, "time.not-scheduled");
               }

               return true;
            }

            this.plugin.messageManager.sendMessage(sender, "no-permission");
            return false;
         case 6:
            if (!sender.hasPermission("techwork.command.info")) {
               this.plugin.messageManager.sendMessage(sender, "no-permission");
               return false;
            }

            if (this.plugin.techworkStartTimeTaskId != -1 && this.plugin.scheduledTaskEndTime > 0L) {
               long currentTime = System.currentTimeMillis();
               long remainingTime = (this.plugin.scheduledTaskEndTime - currentTime) / 1000L;
               if (remainingTime > 0L) {
                  String message = this.plugin.messageManager.getMessages().getString("time.remaining", "&#55ff55До начала технических работ осталось: &#ffffff%time% &#55ff55секунд").replace("%time%", String.valueOf(remainingTime));
                  sender.sendMessage(HEXPreobraZovator.parse(message));
               } else {
                  this.plugin.messageManager.sendMessage(sender, "time.not-scheduled");
               }
            } else {
               this.plugin.messageManager.sendMessage(sender, "time.not-scheduled");
            }

            return true;
         default:
            if (sender.hasPermission("techwork.command.help")) {
               this.plugin.messageManager.sendMessage(sender, "help.header");
               if (sender.hasPermission("techwork.command.toggle")) {
                  this.plugin.messageManager.sendMessage(sender, "help.toggle");
               }

               if (sender.hasPermission("techwork.command.reload")) {
                  this.plugin.messageManager.sendMessage(sender, "help.reload");
               }

               if (sender.hasPermission("techwork.command.time")) {
                  this.plugin.messageManager.sendMessage(sender, "help.time");
               }

               if (sender.hasPermission("techwork.command.set")) {
                  this.plugin.messageManager.sendMessage(sender, "help.set");
               }

               if (sender.hasPermission("techwork.command.cancel")) {
                  this.plugin.messageManager.sendMessage(sender, "help.cancel");
               }

               if (sender.hasPermission("techwork.command.info")) {
                  this.plugin.messageManager.sendMessage(sender, "help.info");
               }
            } else {
               this.plugin.messageManager.sendMessage(sender, "no-permission");
            }

            return true;
         }
      }
   }

   private void startMaintenanceWithDelay(CommandSender sender, int seconds) {
      if (this.plugin.techworkStartTimeTaskId != -1) {
         this.plugin.getServer().getScheduler().cancelTask(this.plugin.techworkStartTimeTaskId);
      }

      if (this.plugin.isTechworkMode()) {
         this.plugin.messageManager.sendMessage(sender, "techwork.already-enabled");
      } else {
         this.plugin.techworkStartTimeTaskId = this.plugin.getServer().getScheduler().runTaskLater(this.plugin, () -> {
            if (!this.plugin.isTechworkMode()) {
               this.plugin.toggleTechworkMode(sender);
            }

            this.plugin.techworkStartTimeTaskId = -1;
         }, (long)seconds * 20L).getTaskId();
         long startTime = System.currentTimeMillis();
         long endTime = startTime + (long)seconds * 1000L;
         this.plugin.scheduledTaskEndTime = endTime;
         this.plugin.messageManager.sendMessage(sender, "time.started");
         String shutdownMessage = this.plugin.messageManager.getMessages().getString("announcement.shutdown-soon", "&#ff5555Сервер закроется на технические работы через %сек% сек.").replace("%сек%", String.valueOf(seconds));
         Component component = HEXPreobraZovator.parse(shutdownMessage);
         this.plugin.getServer().broadcast(component);
         if (seconds > 60 && this.plugin.configManager.getConfig().getBoolean("pre-techwork-bossbar.enabled", false)) {
            this.plugin.getServer().getScheduler().runTaskLater(this.plugin, () -> {
               this.showPreMaintenanceBossBar(seconds);
            }, (long)(seconds - 60) * 20L);
         }

         this.scheduleShutdownAnnouncements(seconds);
      }
   }

   private void scheduleShutdownAnnouncements(int totalSeconds) {
      int[] announcementIntervals = new int[]{3600, 1800, 600, 300, 120, 60, 30, 10, 5, 4, 3, 2, 1};
      int[] var3 = announcementIntervals;
      int var4 = announcementIntervals.length;

      for(int var5 = 0; var5 < var4; ++var5) {
         int interval = var3[var5];
         if (totalSeconds > interval) {
            int delay = totalSeconds - interval;
            this.plugin.getServer().getScheduler().runTaskLater(this.plugin, () -> {
               String announcementMessage = this.plugin.messageManager.getMessages().getString("announcement.shutdown-soon", "&#ff5555Сервер закроется на технические работы через %сек% сек.").replace("%сек%", String.valueOf(interval));
               Component component = HEXPreobraZovator.parse(announcementMessage);
               this.plugin.getServer().broadcast(component);
            }, (long)delay * 20L);
         }
      }

   }

   private void showPreMaintenanceBossBar(int totalTime) {
      String message = this.plugin.configManager.getConfig().getString("pre-techwork-bossbar.message", "&#ff5555До начала тех. работ - &#55ff55%time% сек.");
      message = message.replace("%time%", String.valueOf(60));
      Component component = HEXPreobraZovator.parse(message);
      Color color = Color.valueOf(this.plugin.configManager.getConfig().getString("pre-techwork-bossbar.color", "YELLOW").toUpperCase());
      String overlayStr = this.plugin.configManager.getConfig().getString("pre-techwork-bossbar.overlay", "PROGRESS").toUpperCase();
      if ("SOLID".equals(overlayStr)) {
         overlayStr = "PROGRESS";
      } else if (overlayStr.startsWith("SEGMENTED_")) {
         overlayStr = "NOTCHED_" + overlayStr.substring(10);
      }

      Overlay overlay = Overlay.valueOf(overlayStr);
      this.plugin.preMaintenanceBossBar = BossBar.bossBar(component, 1.0F, color, overlay);
      Iterator var7 = this.plugin.getServer().getOnlinePlayers().iterator();

      while(var7.hasNext()) {
         Player player = (Player)var7.next();
         player.showBossBar(this.plugin.preMaintenanceBossBar);
      }

      for(int i = 59; i >= 0; --i) {
         final int currentTime = i;
         this.plugin.getServer().getScheduler().runTaskLater(this.plugin, () -> {
            if (this.plugin.preMaintenanceBossBar != null && this.plugin.isTechworkMode()) {
               String updatedMessage = this.plugin.configManager.getConfig().getString("pre-techwork-bossbar.message", "&#ff5555До начала тех. работ - &#55ff55%time% сек.");
               updatedMessage = updatedMessage.replace("%time%", String.valueOf(currentTime));
               Component updatedComponent = HEXPreobraZovator.parse(updatedMessage);
               this.plugin.preMaintenanceBossBar.name(updatedComponent);
            }

         }, (long)(totalTime - 60 + (60 - currentTime)) * 20L);
      }

      this.plugin.getServer().getScheduler().runTaskLater(this.plugin, () -> {
         if (this.plugin.preMaintenanceBossBar != null) {
            Iterator var1 = this.plugin.getServer().getOnlinePlayers().iterator();

            while(var1.hasNext()) {
               Player player = (Player)var1.next();
               player.hideBossBar(this.plugin.preMaintenanceBossBar);
            }

            this.plugin.preMaintenanceBossBar = null;
         }

      }, (long)(totalTime - 60) * 20L + 1200L);
   }

   private void scheduleMaintenanceAtTime(CommandSender sender, int hour, int minute) {
      Calendar now = Calendar.getInstance(TimeZone.getTimeZone("Europe/Moscow"));
      Calendar scheduledTime = Calendar.getInstance(TimeZone.getTimeZone("Europe/Moscow"));
      scheduledTime.set(11, hour);
      scheduledTime.set(12, minute);
      scheduledTime.set(13, 0);
      scheduledTime.set(14, 0);
      if (scheduledTime.compareTo(now) <= 0) {
         scheduledTime.add(5, 1);
      }

      long delayInMillis = scheduledTime.getTimeInMillis() - now.getTimeInMillis();
      int delayInSeconds = (int)(delayInMillis / 1000L);
      this.startMaintenanceWithDelay(sender, delayInSeconds);
      String scheduledMessage = this.plugin.messageManager.getMessages().getString("announcement.shutdown-scheduled", "&#55ff55Режим технических работ запланирован на %time%.").replace("%time%", String.format("%02d:%02d", hour, minute));
      Component component = HEXPreobraZovator.parse(scheduledMessage);
      this.plugin.getServer().broadcast(component);
   }

   @Nullable
   public List<String> onTabComplete(@NotNull CommandSender sender, @NotNull Command command, @NotNull String alias, @NotNull String[] args) {
      List<String> completions = new ArrayList();
      if (args.length == 1) {
         if (sender.hasPermission("techwork.command.toggle")) {
            completions.add("on");
            completions.add("off");
         }

         if (sender.hasPermission("techwork.command.reload")) {
            completions.add("reload");
         }

         if (sender.hasPermission("techwork.command.time")) {
            completions.add("time");
         }

         if (sender.hasPermission("techwork.command.set")) {
            completions.add("set");
         }

         if (sender.hasPermission("techwork.command.cancel")) {
            completions.add("cancel");
         }

         if (sender.hasPermission("techwork.command.info")) {
            completions.add("info");
         }
      }

      int i;
      if (args.length == 2 && args[0].equalsIgnoreCase("set")) {
         for(i = 0; i < 24; ++i) {
            completions.add(String.valueOf(i));
         }
      }

      if (args.length == 3 && args[0].equalsIgnoreCase("set")) {
         for(i = 0; i < 60; ++i) {
            completions.add(String.valueOf(i));
         }
      }

      return completions;
   }
}