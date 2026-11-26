package ru.javaroot.techwork.list;

import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerJoinEvent;
import ru.javaroot.techwork.svc.MaintSvc;

public final class JoinList implements Listener {
    private final MaintSvc svc;

    public JoinList(MaintSvc svc) {
        this.svc = svc;
    }

    @EventHandler
    public void onJoin(PlayerJoinEvent event) {
        svc.onJoin(event.getPlayer());
    }
}
