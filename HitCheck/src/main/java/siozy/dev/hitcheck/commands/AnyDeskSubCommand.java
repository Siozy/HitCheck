package siozy.dev.hitcheck.commands;

import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabExecutor;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import org.novasparkle.lunaspring.API.commands.LunaExecutor;
import org.novasparkle.lunaspring.API.commands.annotations.Flags;
import org.novasparkle.lunaspring.API.commands.annotations.LunaCommand;
import org.novasparkle.lunaspring.API.commands.annotations.Permissions;
import org.novasparkle.lunaspring.API.commands.processor.NoArgCommand;
import org.novasparkle.lunaspring.API.util.utilities.Utils;
import siozy.dev.hitcheck.check.Check;
import siozy.dev.hitcheck.configs.Config;
import siozy.dev.hitcheck.manager.CheckManager;

import java.util.Collections;
import java.util.List;

@LunaCommand("anydesk")
@Permissions("@.sendcode")
@Flags(NoArgCommand.AccessFlag.PLAYER_ONLY)
public class AnyDeskSubCommand implements TabExecutor {
    @Override
    public boolean onCommand(@NotNull CommandSender sender, @NotNull Command command, @NotNull String label, @NotNull String[] args) {
        Player player = (Player) sender;

        Check check = CheckManager.getCheck(player, false);
        if (check == null) {
            Config.sendMessage(player, "youAreNotInCheck");
            return true;
        }

        if (!player.equals(check.getTarget())) {
            Config.sendMessage(player, "youAreNotTarget");
            return true;
        }

        String code = args[0];
        if (code == null || code.isEmpty()) return true;
        Player staff = check.getStaff();
        Config.sendMessage(staff, "anyDeskCode", "code-%-" + code);
        Config.sendMessage(player, "successSendAnyDesk");
        return true;
    }

    @Override
    public @Nullable List<String> onTabComplete(@NotNull CommandSender sender, @NotNull Command command, @NotNull String alias, @NotNull String[] args) {
        return args.length == 1 ? Utils.tabCompleterFiltering(List.of("[код из анидеска]"), args[0]) : Collections.emptyList();
    }
}
