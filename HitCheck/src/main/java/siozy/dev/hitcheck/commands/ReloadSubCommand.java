package siozy.dev.hitcheck.commands;

import org.bukkit.command.CommandSender;
import org.novasparkle.lunaspring.API.commands.Invocation;
import org.novasparkle.lunaspring.API.commands.annotations.Permissions;
import org.novasparkle.lunaspring.API.commands.annotations.SubCommand;
import siozy.dev.hitcheck.configs.Config;
import siozy.dev.hitcheck.configs.LocationConfig;
import siozy.dev.hitcheck.configs.data.MainData;
import siozy.dev.hitcheck.manager.StatisticManager;

@SubCommand(appliedCommand = "hitcheck", commandIdentifiers = "reload")
@Permissions("@.admin")
public class ReloadSubCommand implements Invocation {
    @Override
    public void invoke(CommandSender sender, String[] args) {
        Config.reload();
        StatisticManager.loadData();
        MainData.reload();
        LocationConfig.reload();
        Config.sendMessage(sender, "reloaded");
    }
}
