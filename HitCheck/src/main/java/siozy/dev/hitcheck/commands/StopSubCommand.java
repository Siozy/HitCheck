package siozy.dev.hitcheck.commands;

import org.bukkit.Bukkit;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.novasparkle.lunaspring.API.commands.LunaExecutor;
import org.novasparkle.lunaspring.API.commands.annotations.Flags;
import org.novasparkle.lunaspring.API.commands.annotations.Permissions;
import org.novasparkle.lunaspring.API.commands.annotations.SubCommand;
import org.novasparkle.lunaspring.API.commands.processor.NoArgCommand;
import org.novasparkle.lunaspring.API.util.utilities.Utils;
import siozy.dev.hitcheck.check.Check;
import siozy.dev.hitcheck.check.StopReason;
import siozy.dev.hitcheck.configs.Config;
import siozy.dev.hitcheck.manager.CheckManager;

import java.util.Collection;
import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

@SubCommand(appliedCommand = "hitcheck", commandIdentifiers = {"exempt", "stop", "release"})
@Permissions("@.staff")
public class StopSubCommand implements LunaExecutor {
    @Override
    public void invoke(CommandSender sender, String[] args) {
        if (args.length >= 2) {
            String targetStr = args[1];
            Player target = Bukkit.getPlayer(targetStr);

            if (target == null) {
                Config.sendMessage(sender, "playerNotFound", "player-%-" + targetStr);
                return;
            }

            Check check = CheckManager.getCheck(target, false);
            if (check == null) {
                Config.sendMessage(sender, "playerNotAtChecking", "player-%-" + targetStr);
                return;
            }

            CheckManager.stopCheck(check, StopReason.FORCE);
            Config.sendMessage(sender, "successStop");
        }
    }

    @Override
    public List<String> tabComplete(CommandSender sender, List<String> args) {
        return args.size() == 1 ? Utils.tabCompleterFiltering(CheckManager.getActiveChecks().stream().map(check -> check.getTarget().getName()), args.get(0)) : Collections.emptyList();
    }
}
