package siozy.dev.hitcheck.commands;

import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.novasparkle.lunaspring.API.commands.LunaExecutor;
import org.novasparkle.lunaspring.API.commands.annotations.Flags;
import org.novasparkle.lunaspring.API.commands.annotations.Permissions;
import org.novasparkle.lunaspring.API.commands.annotations.SubCommand;
import org.novasparkle.lunaspring.API.commands.processor.NoArgCommand;
import siozy.dev.hitcheck.check.Check;
import siozy.dev.hitcheck.configs.Config;
import siozy.dev.hitcheck.manager.CheckManager;

import java.util.List;

@SubCommand(appliedCommand = "hitcheck", commandIdentifiers = {"freeze", "pause", "freezeTime"})
@Permissions("@.staff")
@Flags(NoArgCommand.AccessFlag.PLAYER_ONLY)
public class FreezeSubCommand implements LunaExecutor {
    @Override
    public void invoke(CommandSender sender, String[] args) {
        Player player = (Player) sender;
        Check check = CheckManager.getCheck(player, true);

        if (check == null) {
            Config.sendMessage(player, "youAreNotChecking");
            return;
        }

        boolean freeze = !check.getCheckTask().isFreeze();
        check.getCheckTask().setFreeze(freeze);

        var strings = Config.getSection("strings");
        if (strings == null) return;
        Config.sendMessage(player, "onSwitchFreezeStatus", "newStatus-%-" + (freeze ? strings.getString("enabled") : strings.getString("disabled")));
    }

    @Override
    public List<String> tabComplete(CommandSender sender, List<String> args) {
        return List.of();
    }
}
