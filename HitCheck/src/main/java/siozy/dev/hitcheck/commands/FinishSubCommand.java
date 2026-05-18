package siozy.dev.hitcheck.commands;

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

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

@SubCommand(appliedCommand = "hitcheck", commandIdentifiers = "finish")
@Permissions("@.staff")
@Flags(NoArgCommand.AccessFlag.PLAYER_ONLY)
public class FinishSubCommand implements LunaExecutor {
    @Override
    public void invoke(CommandSender sender, String[] args) {
        Player staff = (Player) sender;

        Check check = CheckManager.getCheck(staff, true);
        if (check == null) {
            Config.sendMessage(staff, "youAreNotChecking");
            return;
        }

        if (args.length < 2) {
            Config.sendMessage(staff, "noStopReasonSelected");
            return;
        }

        StopReason stopReason = StopReason.valueOf(args[1]);
        CheckManager.stopCheck(check, stopReason);
    }

    @Override
    public List<String> tabComplete(CommandSender sender, List<String> args) {
        return args.size() == 1 ? Utils.tabCompleterFiltering(Arrays.stream(StopReason.values()).map(StopReason::getKey), args.get(0)) : Collections.emptyList();
    }
}
