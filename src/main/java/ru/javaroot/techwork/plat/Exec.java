package ru.javaroot.techwork.plat;

import io.papermc.paper.threadedregions.scheduler.ScheduledTask;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.plugin.Plugin;

import java.util.function.Consumer;

public final class Exec {
    private final Plugin plug;

    public Exec(Plugin plug) {
        this.plug = plug;
    }

    public void entity(Player p, Runnable task) {
        if (!plug.isEnabled() || !p.isOnline()) return;
        p.getScheduler().run(plug, t -> task.run(), null);
    }

    public void entityDelayed(Player p, long ticks, Runnable task) {
        if (!plug.isEnabled()) return;
        p.getScheduler().runDelayed(plug, t -> task.run(), null, ticks);
    }

    public ScheduledTask globalTimer(long delayTicks, long periodTicks, Consumer<ScheduledTask> task) {
        return Bukkit.getGlobalRegionScheduler().runAtFixedRate(plug, task, delayTicks, periodTicks);
    }

    public void async(Runnable task) {
        if (!plug.isEnabled()) return;
        Bukkit.getAsyncScheduler().runNow(plug, t -> task.run());
    }
}
