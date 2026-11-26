package ru.javaroot.techwork.cfg;

import net.kyori.adventure.text.Component;
import org.bukkit.Bukkit;
import org.bukkit.command.CommandSender;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.plugin.Plugin;
import ru.javaroot.techwork.plat.Hex;

import java.io.File;
import java.util.HashMap;
import java.util.Map;

public final class Msg {
    private final Plugin plug;
    private final File msgFile;
    private volatile Map<String, String> cache = Map.of();

    public Msg(Plugin plug) {
        this.plug = plug;
        this.msgFile = new File(plug.getDataFolder(), "messages.yml");
        reload();
    }

    public void reload() {
        if (!msgFile.exists()) {
            plug.saveResource("messages.yml", false);
        }
        YamlConfiguration yml = YamlConfiguration.loadConfiguration(msgFile);
        Map<String, String> loaded = new HashMap<>();
        for (String key : yml.getKeys(true)) {
            if (yml.isString(key)) {
                loaded.put(key, yml.getString(key));
            }
        }
        this.cache = Map.copyOf(loaded);
    }

    public String raw(String path) {
        String val = cache.get(path);
        if (val != null) return val;
        plug.getLogger().warning("Не найден ключ сообщения: " + path);
        return "&cСообщение не найдено: " + path;
    }

    public Component comp(String path) {
        return Hex.parse(raw(path));
    }

    public Component comp(String path, String key, String val) {
        return Hex.parse(raw(path), key, val);
    }

    public void send(CommandSender snd, String path) {
        snd.sendMessage(comp(path));
    }

    public void send(CommandSender snd, String path, String key, String val) {
        snd.sendMessage(comp(path, key, val));
    }

    public void broadcast(String path, String key, String val) {
        Bukkit.broadcast(comp(path, key, val));
    }
}
