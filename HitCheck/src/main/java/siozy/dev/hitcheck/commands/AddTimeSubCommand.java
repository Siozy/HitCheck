package siozy.dev.hitcheck.commands;

import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.novasparkle.lunaspring.API.commands.LunaExecutor;
import org.novasparkle.lunaspring.API.commands.annotations.Flags;
import org.novasparkle.lunaspring.API.commands.annotations.Permissions;
import org.novasparkle.lunaspring.API.commands.annotations.SubCommand;
import org.novasparkle.lunaspring.API.commands.processor.NoArgCommand;
import org.novasparkle.lunaspring.API.util.utilities.LunaMath;
import org.novasparkle.lunaspring.API.util.utilities.Utils;
import siozy.dev.hitcheck.check.Check;
import siozy.dev.hitcheck.configs.Config;
import siozy.dev.hitcheck.manager.CheckManager;

import java.util.Collections;
import java.util.List;

@SubCommand(appliedCommand = "hitcheck", commandIdentifiers = "addtime")
@Permissions("@.staff")
@Flags(NoArgCommand.AccessFlag.PLAYER_ONLY)
public class AddTimeSubCommand implements LunaExecutor {
    @Override
    public void invoke(CommandSender sender, String[] args) {
        if (args.length >= 2) {
            Player player = (Player) sender;
            Check check = CheckManager.getCheck(player, true);

            if (check == null) {
                Config.sendMessage(player, "youAreNotChecking");
                return;
            }

            int additiveTime = LunaMath.toInt(args[1]);
            if (additiveTime < 1) additiveTime = 1;

            check.getCheckTask().addTime(additiveTime);
            Config.sendMessage(player, "successAddTime", "additive-%-" + additiveTime);
        }
    }

    @Override
    public List<String> tabComplete(CommandSender sender, List<String> args) {
        return args.size() == 1 ? Utils.tabCompleterFiltering(List.of("[время]"), args.get(0)) : Collections.emptyList();
    }
}
