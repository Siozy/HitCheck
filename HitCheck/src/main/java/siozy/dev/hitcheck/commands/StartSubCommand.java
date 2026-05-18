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
import siozy.dev.hitcheck.configs.Config;
import siozy.dev.hitcheck.manager.CheckManager;

import java.util.Collections;
import java.util.List;

@SubCommand(appliedCommand = "hitcheck", commandIdentifiers = "start")
@Permissions("@.staff")
@Flags(NoArgCommand.AccessFlag.PLAYER_ONLY)
public class StartSubCommand implements LunaExecutor {
    @Override
    public void invoke(CommandSender sender, String[] args) {
        Player staff = (Player) sender;

        if (args.length >= 2) {
            String targetStr = args[1];
            Player target = Bukkit.getPlayer(targetStr);

            if (target == null) {
                Config.sendMessage(staff, "playerNotFound", "player-%-" + targetStr);
                return;
            }

            if (staff.equals(target)) {
                Config.sendMessage(staff, "cantCheckSelf");
            }

            Check staffCheck = CheckManager.getCheck(staff, true);
            if (staffCheck != null) {
                Config.sendMessage(staff, "alreadyChecking", "player-%-" + staffCheck.getTarget().getName());
                return;
            }

            Check targetCheck = CheckManager.getCheck(target, false);
            if (targetCheck != null) {
                Config.sendMessage(staff, "alreadyAtCheck", "staff-%-" + targetCheck.getStaff().getName());
                return;
            }

            new Check(staff, target);
        }
    }

    @Override
    public List<String> tabComplete(CommandSender sender, List<String> args) {
        return args.size() == 1 ? Utils.getPlayerNicks(args.get(0), sender) : Collections.emptyList();
    }
}
