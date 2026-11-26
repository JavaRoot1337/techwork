package ru.javaroot.techwork.cmd;

import com.mojang.brigadier.Command;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.tree.LiteralCommandNode;
import io.papermc.paper.command.brigadier.CommandSourceStack;
import io.papermc.paper.command.brigadier.Commands;
import io.papermc.paper.plugin.lifecycle.event.types.LifecycleEvents;
import org.bukkit.command.CommandSender;
import org.bukkit.plugin.Plugin;
import ru.javaroot.techwork.cfg.Msg;
import ru.javaroot.techwork.svc.MaintSvc;

import java.util.List;

public final class TwCmd {
    private final Plugin plug;
    private final MaintSvc svc;
    private final Msg msg;

    public TwCmd(Plugin plug, MaintSvc svc, Msg msg) {
        this.plug = plug;
        this.svc = svc;
        this.msg = msg;
    }

    public void register() {
        plug.getLifecycleManager().registerEventHandler(LifecycleEvents.COMMANDS, event -> {
            Commands cmds = event.registrar();
            cmds.register(buildRoot(), "Управление режимом технических работ", List.of("techwork", "twmaint"));
        });
    }

    private LiteralCommandNode<CommandSourceStack> buildRoot() {
        return Commands.literal("tw")
                .requires(src -> hasAnyPerm(src.getSender()))
                .executes(ctx -> {
                    sendHelp(ctx.getSource().getSender());
                    return Command.SINGLE_SUCCESS;
                })
                .then(Commands.literal("help")
                        .requires(src -> src.getSender().hasPermission("techwork.command.help"))
                        .executes(ctx -> {
                            sendHelp(ctx.getSource().getSender());
                            return Command.SINGLE_SUCCESS;
                        }))
                .then(Commands.literal("on")
                        .requires(src -> src.getSender().hasPermission("techwork.command.toggle"))
                        .executes(ctx -> {
                            svc.enableCmd(ctx.getSource().getSender());
                            return Command.SINGLE_SUCCESS;
                        }))
                .then(Commands.literal("off")
                        .requires(src -> src.getSender().hasPermission("techwork.command.toggle"))
                        .executes(ctx -> {
                            svc.disableCmd(ctx.getSource().getSender());
                            return Command.SINGLE_SUCCESS;
                        }))
                .then(Commands.literal("reload")
                        .requires(src -> src.getSender().hasPermission("techwork.command.reload"))
                        .executes(ctx -> {
                            long ms = svc.reload();
                            msg.send(ctx.getSource().getSender(), "reload.success", "%ms%", String.valueOf(ms));
                            return Command.SINGLE_SUCCESS;
                        }))
                .then(Commands.literal("time")
                        .requires(src -> src.getSender().hasPermission("techwork.command.time"))
                        .then(Commands.argument("seconds", IntegerArgumentType.integer(1))
                                .executes(ctx -> {
                                    int sec = IntegerArgumentType.getInteger(ctx, "seconds");
                                    svc.scheduleDelay(ctx.getSource().getSender(), sec);
                                    return Command.SINGLE_SUCCESS;
                                })))
                .then(Commands.literal("set")
                        .requires(src -> src.getSender().hasPermission("techwork.command.set"))
                        .then(Commands.argument("hour", IntegerArgumentType.integer(0, 23))
                                .then(Commands.argument("minute", IntegerArgumentType.integer(0, 59))
                                        .executes(ctx -> {
                                            int hour = IntegerArgumentType.getInteger(ctx, "hour");
                                            int min = IntegerArgumentType.getInteger(ctx, "minute");
                                            svc.scheduleAt(ctx.getSource().getSender(), hour, min);
                                            return Command.SINGLE_SUCCESS;
                                        }))))
                .then(Commands.literal("cancel")
                        .requires(src -> src.getSender().hasPermission("techwork.command.cancel"))
                        .executes(ctx -> {
                            svc.cancel(ctx.getSource().getSender());
                            return Command.SINGLE_SUCCESS;
                        }))
                .then(Commands.literal("info")
                        .requires(src -> src.getSender().hasPermission("techwork.command.info"))
                        .executes(ctx -> {
                            svc.info(ctx.getSource().getSender());
                            return Command.SINGLE_SUCCESS;
                        }))
                .build();
    }

    private void sendHelp(CommandSender snd) {
        if (!snd.hasPermission("techwork.command.help")) {
            msg.send(snd, "no-permission");
            return;
        }
        msg.send(snd, "help.header");
        if (snd.hasPermission("techwork.command.toggle")) msg.send(snd, "help.toggle");
        if (snd.hasPermission("techwork.command.reload")) msg.send(snd, "help.reload");
        if (snd.hasPermission("techwork.command.time")) msg.send(snd, "help.time");
        if (snd.hasPermission("techwork.command.set")) msg.send(snd, "help.set");
        if (snd.hasPermission("techwork.command.cancel")) msg.send(snd, "help.cancel");
        if (snd.hasPermission("techwork.command.info")) msg.send(snd, "help.info");
        msg.send(snd, "help.help");
    }

    private boolean hasAnyPerm(CommandSender snd) {
        return snd.hasPermission("techwork.command.help")
                || snd.hasPermission("techwork.command.toggle")
                || snd.hasPermission("techwork.command.reload")
                || snd.hasPermission("techwork.command.time")
                || snd.hasPermission("techwork.command.set")
                || snd.hasPermission("techwork.command.cancel")
                || snd.hasPermission("techwork.command.info");
    }
}
