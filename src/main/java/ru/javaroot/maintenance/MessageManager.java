package ru.javaroot.maintenance;

import java.io.File;
import java.io.IOException;

import org.bukkit.command.CommandSender;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.configuration.file.YamlConfiguration;

public class MessageManager {

    private final MaintenanceMode plugin;
    private FileConfiguration messages;
    private File messagesFile;

    public MessageManager(MaintenanceMode plugin) {
        this.plugin = plugin;
        this.messagesFile = new File(plugin.getDataFolder(), "messages.yml");
        createDefaultMessages();
    }

    private void createDefaultMessages() {
        if (!messagesFile.exists()) {
            plugin.saveResource("messages.yml", false);
        }
    }

    public void reloadMessages() {
        this.messages = YamlConfiguration.loadConfiguration(messagesFile);
    }

    public FileConfiguration getMessages() {
        if (messages == null) {
            reloadMessages();
        }
        return messages;
    }

    public void saveMessages() {
        try {
            getMessages().save(messagesFile);
        } catch (IOException e) {
            plugin.getLogger().severe("Could not save messages to " + messagesFile);
            e.printStackTrace();
        }
    }

    public void saveDefaultMessages() {
        if (!messagesFile.exists()) {
            plugin.saveResource("messages.yml", false);
        }
    }

    public String getMessage(String path) {
        String message = getMessages().getString(path);
        if (message == null) {
            plugin.getLogger().warning("Message not found: " + path);
            return "Message not found: " + path;
        }
        return message;
    }

    public net.kyori.adventure.text.Component getComponent(String text) {
        return HEXPreobraZovator.parse(text);
    }

    public void sendMessage(CommandSender sender, String path) {
        String message = getMessage(path);
        sender.sendMessage(HEXPreobraZovator.parse(message));
    }
}