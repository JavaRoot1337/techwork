package ru.javaroot.techwork.svc;

import io.papermc.paper.threadedregions.scheduler.ScheduledTask;
import net.kyori.adventure.bossbar.BossBar;
import net.kyori.adventure.text.Component;
import org.bukkit.Bukkit;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.plugin.Plugin;
import ru.javaroot.techwork.cfg.Cfg;
import ru.javaroot.techwork.cfg.Msg;
import ru.javaroot.techwork.plat.Exec;
import ru.javaroot.techwork.plat.Hex;

import java.time.Duration;
import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

public final class MaintSvc {
    private static final int[] ANNOUNCE_STEPS = {3600, 1800, 600, 300, 120, 60, 30, 10, 5, 4, 3, 2, 1};
    private static final DateTimeFormatter HM_FMT = DateTimeFormatter.ofPattern("HH:mm");

    private final Plugin plug;
    private final Exec exec;
    private final Cfg cfg;
    private final Msg msg;
    private final Object lock = new Object();

    private volatile boolean active;
    private volatile BossBar activeBar;
    private volatile BossBar preBar;
    private volatile long endAtMs;
    private ScheduledTask timerTask;
    private long lastTickSec;

    public MaintSvc(Plugin plug, Exec exec, Cfg cfg, Msg msg) {
        this.plug = plug;
        this.exec = exec;
        this.cfg = cfg;
        this.msg = msg;
    }

    public void init() {
        if (cfg.readEnabledState()) {
            enable(false);
        }
    }

    public boolean isActive() {
        return active;
    }

    public boolean canJoin(Player p) {
        Cfg.Snap s = cfg.snap();
        if (s.allowUuids().contains(p.getUniqueId())) return true;
        if (s.allowNicks().contains(p.getName().toLowerCase(Locale.ROOT))) return true;
        if (s.allowAdmins() && p.hasPermission("techwork.bypass")) return true;
        return s.allowJoinPerm() && p.hasPermission("techwork.join");
    }

    public void enableCmd(CommandSender snd) {
        if (active) {
            msg.send(snd, "techwork.already-enabled");
            return;
        }
        enable(true);
        msg.send(snd, "techwork.enabled");
    }

    public void disableCmd(CommandSender snd) {
        if (!active) {
            msg.send(snd, "techwork.already-disabled");
            return;
        }
        disable();
        msg.send(snd, "techwork.disabled");
    }

    public long reload() {
        long start = System.nanoTime();
        cfg.reload();
        msg.reload();
        if (active) {
            syncActiveState();
        }
        return (System.nanoTime() - start) / 1_000_000L;
    }

    public void scheduleDelay(CommandSender snd, int sec) {
        if (active) {
            msg.send(snd, "techwork.already-enabled");
            return;
        }
        synchronized (lock) {
            cancelTimerLocked();
            endAtMs = System.currentTimeMillis() + sec * 1000L;
            lastTickSec = sec;
            if (sec <= 60 && cfg.snap().preBarEnabled()) {
                initPreBar(sec);
            }
            timerTask = exec.globalTimer(20L, 20L, task -> tickCountdown());
        }
        msg.send(snd, "time.started");
        msg.broadcast("announcement.shutdown-soon", "%time%", String.valueOf(sec));
    }

    public void scheduleAt(CommandSender snd, int hour, int minute) {
        if (active) {
            msg.send(snd, "techwork.already-enabled");
            return;
        }
        ZonedDateTime now = ZonedDateTime.now(cfg.snap().zone());
        ZonedDateTime target = now.withHour(hour).withMinute(minute).withSecond(0).withNano(0);
        if (!target.isAfter(now)) {
            target = target.plusDays(1);
        }
        int sec = (int) Math.max(1L, Duration.between(now, target).getSeconds());
        scheduleDelay(snd, sec);
        msg.broadcast("announcement.shutdown-scheduled", "%time%", target.format(HM_FMT));
    }

    public void cancel(CommandSender snd) {
        boolean hadTask;
        synchronized (lock) {
            hadTask = timerTask != null;
            cancelTimerLocked();
        }
        msg.send(snd, hadTask ? "time.canceled" : "time.not-scheduled");
    }

    public void info(CommandSender snd) {
        long target = endAtMs;
        if (target <= 0L) {
            msg.send(snd, "time.not-scheduled");
            return;
        }
        long rem = Math.max(0L, (target - System.currentTimeMillis() + 500L) / 1000L);
        if (rem <= 0L) {
            msg.send(snd, "time.not-scheduled");
            return;
        }
        msg.send(snd, "time.remaining", "%time%", String.valueOf(rem));
    }

    public void onJoin(Player p) {
        if (active) {
            if (!canJoin(p)) {
                Component reason = msg.comp("kick.message");
                exec.entityDelayed(p, 1L, () -> {
                    if (p.isOnline() && active && !canJoin(p)) {
                        p.kick(reason);
                    }
                });
                return;
            }
            BossBar bar = activeBar;
            if (bar != null && p.hasPermission("techwork.bypass")) {
                p.showBossBar(bar);
            }
            return;
        }
        BossBar pre = preBar;
        if (pre != null) {
            p.showBossBar(pre);
        }
    }

    public void shutdown() {
        synchronized (lock) {
            if (timerTask != null) {
                timerTask.cancel();
                timerTask = null;
            }
            endAtMs = 0L;
        }
        hideBarFromAllSync(preBar);
        preBar = null;
        hideBarFromAllSync(activeBar);
        activeBar = null;
    }

    private void enable(boolean announce) {
        synchronized (lock) {
            cancelTimerLocked();
        }
        active = true;
        cfg.saveEnabledState(true);
        Cfg.Snap s = cfg.snap();
        BossBar bar = BossBar.bossBar(Hex.parse(s.barMsg()), 1.0f, s.barColor(), s.barOverlay());
        activeBar = bar;

        if (announce) {
            Bukkit.broadcast(msg.comp("announcement.shutdown-started"));
        }

        Component kickMsg = msg.comp("kick.message");
        for (Player p : Bukkit.getOnlinePlayers()) {
            exec.entity(p, () -> {
                if (!canJoin(p)) {
                    p.kick(kickMsg);
                } else if (p.hasPermission("techwork.bypass")) {
                    p.showBossBar(bar);
                }
            });
        }
        plug.getLogger().info("Режим технических работ включен");
    }

    private void disable() {
        synchronized (lock) {
            cancelTimerLocked();
        }
        active = false;
        cfg.saveEnabledState(false);
        BossBar old = activeBar;
        activeBar = null;
        if (old != null) {
            for (Player p : Bukkit.getOnlinePlayers()) {
                exec.entity(p, () -> p.hideBossBar(old));
            }
        }
        plug.getLogger().info("Режим технических работ выключен");
    }

    private void syncActiveState() {
        Cfg.Snap s = cfg.snap();
        BossBar bar = activeBar;
        if (bar == null) {
            bar = BossBar.bossBar(Hex.parse(s.barMsg()), 1.0f, s.barColor(), s.barOverlay());
            activeBar = bar;
        } else {
            bar.name(Hex.parse(s.barMsg()));
            bar.color(s.barColor());
            bar.overlay(s.barOverlay());
        }

        BossBar targetBar = bar;
        Component kickMsg = msg.comp("kick.message");
        for (Player p : Bukkit.getOnlinePlayers()) {
            exec.entity(p, () -> {
                if (!canJoin(p)) {
                    p.kick(kickMsg);
                } else if (p.hasPermission("techwork.bypass")) {
                    p.showBossBar(targetBar);
                } else {
                    p.hideBossBar(targetBar);
                }
            });
        }
    }

    private void tickCountdown() {
        long remSec;
        long prev;
        synchronized (lock) {
            if (timerTask == null || active) {
                cancelTimerLocked();
                return;
            }
            remSec = Math.max(0L, (endAtMs - System.currentTimeMillis() + 500L) / 1000L);
            prev = lastTickSec;
            lastTickSec = remSec;
        }

        if (remSec <= 0L) {
            enable(true);
            return;
        }

        for (int step : ANNOUNCE_STEPS) {
            if (prev > step && remSec <= step) {
                msg.broadcast("announcement.shutdown-soon", "%time%", String.valueOf(step));
                break;
            }
        }

        Cfg.Snap s = cfg.snap();
        if (s.preBarEnabled() && remSec <= 60L) {
            if (preBar == null) {
                initPreBar(remSec);
            } else {
                preBar.name(Hex.parse(s.preBarMsg(), "%time%", String.valueOf(remSec)));
                preBar.progress(Math.clamp(remSec / 60.0f, 0.0f, 1.0f));
            }
        }
    }

    private void initPreBar(long remSec) {
        Cfg.Snap s = cfg.snap();
        Component title = Hex.parse(s.preBarMsg(), "%time%", String.valueOf(remSec));
        float progress = Math.clamp(remSec / 60.0f, 0.0f, 1.0f);
        BossBar bar = BossBar.bossBar(title, progress, s.preBarColor(), s.preBarOverlay());
        preBar = bar;
        for (Player p : Bukkit.getOnlinePlayers()) {
            exec.entity(p, () -> p.showBossBar(bar));
        }
    }

    private void cancelTimerLocked() {
        if (timerTask != null) {
            timerTask.cancel();
            timerTask = null;
        }
        endAtMs = 0L;
        lastTickSec = 0L;
        BossBar old = preBar;
        preBar = null;
        if (old != null) {
            for (Player p : Bukkit.getOnlinePlayers()) {
                exec.entity(p, () -> p.hideBossBar(old));
            }
        }
    }

    private void hideBarFromAllSync(BossBar bar) {
        if (bar == null) return;
        for (Player p : Bukkit.getOnlinePlayers()) {
            p.hideBossBar(bar);
        }
    }
}
