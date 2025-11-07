package ru.javaroot.maintenance;

import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.server.ServerListPingEvent;

public class ServerListPingListener implements Listener {
    
    private final MaintenanceMode plugin;
    
    public ServerListPingListener(MaintenanceMode plugin) {
        this.plugin = plugin;
    }
    
    @EventHandler
    public void onServerListPing(ServerListPingEvent event) {
        if (plugin.isTechworkMode() && plugin.isCustomMotdEnabled()) {
            event.motd(HEXPreobraZovator.parse(plugin.getCustomMotdMessage()));
        }
    }
}
