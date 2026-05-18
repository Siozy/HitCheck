package siozy.dev.hitcheck.commands;

import org.bukkit.command.CommandSender;
import org.novasparkle.lunaspring.API.commands.Invocation;
import org.novasparkle.lunaspring.API.commands.annotations.Permissions;
import org.novasparkle.lunaspring.API.commands.annotations.SubCommand;
import siozy.dev.hitcheck.manager.StatisticManager;

@SubCommand(appliedCommand = "hitcheck", commandIdentifiers = {"stats", "statistic"})
@Permissions("@.admin")
public class StatisticSubCommand implements Invocation {
    @Override
    public void invoke(CommandSender sender, String[] args) {
        StatisticManager.getGlobalStatistic(sender);
    }
}
