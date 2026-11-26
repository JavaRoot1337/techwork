package ru.javaroot.techwork.cfg;

import net.kyori.adventure.bossbar.BossBar.Color;
import net.kyori.adventure.bossbar.BossBar.Overlay;
import net.kyori.adventure.text.Component;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.plugin.Plugin;
import ru.javaroot.techwork.plat.Exec;
import ru.javaroot.techwork.plat.Hex;

import java.io.File;
import java.io.IOException;
import java.time.ZoneId;
import java.util.HashSet;
import java.util.Locale;
import java.util.Set;
import java.util.UUID;
import java.util.logging.Level;

public final class Cfg {
    private final Plugin plug;
    private final Exec exec;
    private final File cfgFile;
    private final File stateFile;
    private final Object stateLock = new Object();
    private volatile Snap snap;

    public Cfg(Plugin plug, Exec exec) {
        this.plug = plug;
        this.exec = exec;
        this.cfgFile = new File(plug.getDataFolder(), "config.yml");
        this.stateFile = new File(plug.getDataFolder(), "state.yml");
        reload();
    }

    public Snap snap() {
        return snap;
    }

    public void reload() {
        if (!cfgFile.exists()) {
            plug.saveResource("config.yml", false);
        }
        YamlConfiguration yml = YamlConfiguration.loadConfiguration(cfgFile);

        Color barColor = parseColor(yml.getString("bossbar.color", "RED"), Color.RED);
        Overlay barOverlay = parseOverlay(yml.getString("bossbar.overlay", "PROGRESS"));
        String barMsg = yml.getString("bossbar.message", "&#ff5555Режим техработ - &#55ff55Активен");

        boolean preEnabled = yml.getBoolean("pre-techwork-bossbar.enabled", true);
        Color preColor = parseColor(yml.getString("pre-techwork-bossbar.color", "YELLOW"), Color.YELLOW);
        Overlay preOverlay = parseOverlay(yml.getString("pre-techwork-bossbar.overlay", "PROGRESS"));
        String preMsg = yml.getString("pre-techwork-bossbar.message", "&#ff5555До начала техработ - &#55ff55%time% сек.");

        Set<UUID> uuids = new HashSet<>();
        for (String raw : yml.getStringList("whitelisted-players")) {
            try {
                uuids.add(UUID.fromString(raw.trim()));
            } catch (IllegalArgumentException ex) {
                plug.getLogger().warning("Некорректный UUID в whitelisted-players: " + raw);
            }
        }

        Set<String> nicks = new HashSet<>();
        for (String name : yml.getStringList("whitelisted-usernames")) {
            String clean = name.trim().toLowerCase(Locale.ROOT);
            if (!clean.isEmpty()) nicks.add(clean);
        }

        boolean allowAdmins = yml.getBoolean("allow-admins", true);
        boolean allowJoinPerm = yml.getBoolean("allow-join-perm", false);

        boolean motdEnabled = yml.getBoolean("motd.enabled", true);
        String motdRaw = yml.getString("motd.message", "&#ff5555Сервер на технических работах");
        Component motdComp = Hex.parse(motdRaw);

        ZoneId zone = parseZone(yml.getString("timezone", "Europe/Moscow"));

        this.snap = new Snap(
                barColor,
                barOverlay,
                barMsg,
                preEnabled,
                preColor,
                preOverlay,
                preMsg,
                Set.copyOf(uuids),
                Set.copyOf(nicks),
                allowAdmins,
                allowJoinPerm,
                motdEnabled,
                motdComp,
                zone
        );
    }

    public boolean readEnabledState() {
        synchronized (stateLock) {
            if (stateFile.exists()) {
                return YamlConfiguration.loadConfiguration(stateFile).getBoolean("enabled", false);
            }
            if (cfgFile.exists()) {
                return YamlConfiguration.loadConfiguration(cfgFile).getBoolean("techwork.enabled", false);
            }
            return false;
        }
    }

    public void saveEnabledState(boolean enabled) {
        exec.async(() -> {
            synchronized (stateLock) {
                YamlConfiguration yml = new YamlConfiguration();
                yml.set("enabled", enabled);
                try {
                    if (!plug.getDataFolder().exists()) {
                        plug.getDataFolder().mkdirs();
                    }
                    yml.save(stateFile);
                } catch (IOException ex) {
                    plug.getLogger().log(Level.WARNING, "Не удалось сохранить состояние в state.yml", ex);
                }
            }
        });
    }

    private Color parseColor(String raw, Color def) {
        try {
            return Color.valueOf(raw.trim().toUpperCase(Locale.ROOT));
        } catch (IllegalArgumentException ex) {
            plug.getLogger().warning("Неизвестный цвет боссбара: " + raw + ", взят " + def.name());
            return def;
        }
    }

    private Overlay parseOverlay(String raw) {
        String norm = raw.trim().toUpperCase(Locale.ROOT);
        if ("SOLID".equals(norm)) norm = "PROGRESS";
        else if (norm.startsWith("SEGMENTED_")) norm = "NOTCHED_" + norm.substring(10);
        try {
            return Overlay.valueOf(norm);
        } catch (IllegalArgumentException ex) {
            plug.getLogger().warning("Неизвестный стиль боссбара: " + raw + ", взят PROGRESS");
            return Overlay.PROGRESS;
        }
    }

    private ZoneId parseZone(String raw) {
        try {
            return ZoneId.of(raw.trim());
        } catch (Exception ex) {
            plug.getLogger().warning("Неверная таймзона: " + raw + ", взята Europe/Moscow");
            return ZoneId.of("Europe/Moscow");
        }
    }

    public record Snap(
            Color barColor,
            Overlay barOverlay,
            String barMsg,
            boolean preBarEnabled,
            Color preBarColor,
            Overlay preBarOverlay,
            String preBarMsg,
            Set<UUID> allowUuids,
            Set<String> allowNicks,
            boolean allowAdmins,
            boolean allowJoinPerm,
            boolean motdEnabled,
            Component motdComp,
            ZoneId zone
    ) {
    }
}
