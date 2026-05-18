package siozy.dev.hitcheck.commands;

import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.novasparkle.lunaspring.API.commands.Invocation;
import org.novasparkle.lunaspring.API.commands.annotations.Flags;
import org.novasparkle.lunaspring.API.commands.annotations.Permissions;
import org.novasparkle.lunaspring.API.commands.annotations.ZeroArgCommand;
import org.novasparkle.lunaspring.API.commands.processor.NoArgCommand;
import siozy.dev.hitcheck.check.Check;
import siozy.dev.hitcheck.check.StopReason;
import siozy.dev.hitcheck.configs.Config;
import siozy.dev.hitcheck.manager.CheckManager;

@ZeroArgCommand("confess")
@Permissions("@.confess")
@Flags(NoArgCommand.AccessFlag.PLAYER_ONLY)
public class ConfessCommand implements Invocation {
    @Override
    public void invoke(CommandSender sender, String[] args) {
        Player player = (Player) sender;

        Check check = CheckManager.getCheck(player, false);
        if (check == null) {
            Config.sendMessage(player, "youAreNotInCheck");
            return;
        }

        if (!player.equals(check.getTarget())) {
            Config.sendMessage(player, "youAreNotTarget");
            return;
        }

        CheckManager.stopCheck(check, StopReason.CONFESSION);
    }
}
