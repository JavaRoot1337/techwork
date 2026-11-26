package ru.javaroot.techwork;

import org.bukkit.plugin.PluginManager;
import org.bukkit.plugin.java.JavaPlugin;
import ru.javaroot.techwork.cfg.Cfg;
import ru.javaroot.techwork.cfg.Msg;
import ru.javaroot.techwork.cmd.TwCmd;
import ru.javaroot.techwork.list.JoinList;
import ru.javaroot.techwork.list.PingList;
import ru.javaroot.techwork.plat.Exec;
import ru.javaroot.techwork.svc.MaintSvc;

public final class TechWork extends JavaPlugin {
    private MaintSvc svc;

    @Override
    public void onEnable() {
        Exec exec = new Exec(this);
        Cfg cfg = new Cfg(this, exec);
        Msg msg = new Msg(this);
        this.svc = new MaintSvc(this, exec, cfg, msg);

        PluginManager pm = getServer().getPluginManager();
        pm.registerEvents(new JoinList(svc), this);
        pm.registerEvents(new PingList(svc, cfg), this);

        new TwCmd(this, svc, msg).register();
        svc.init();
        getLogger().info("TechWork v" + getPluginMeta().getVersion() + " включен");
    }

    @Override
    public void onDisable() {
        if (svc != null) {
            svc.shutdown();
        }
        getLogger().info("TechWork выключен");
    }
}
