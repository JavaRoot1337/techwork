package ru.javaroot.techwork.list;

import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.server.ServerListPingEvent;
import ru.javaroot.techwork.cfg.Cfg;
import ru.javaroot.techwork.svc.MaintSvc;

public final class PingList implements Listener {
    private final MaintSvc svc;
    private final Cfg cfg;

    public PingList(MaintSvc svc, Cfg cfg) {
        this.svc = svc;
        this.cfg = cfg;
    }

    @EventHandler
    public void onPing(ServerListPingEvent event) {
        Cfg.Snap s = cfg.snap();
        if (svc.isActive() && s.motdEnabled()) {
            event.motd(s.motdComp());
        }
    }
}
