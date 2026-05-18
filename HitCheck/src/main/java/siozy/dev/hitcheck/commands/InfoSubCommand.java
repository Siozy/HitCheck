package siozy.dev.hitcheck.commands;

import org.bukkit.Bukkit;
import org.bukkit.OfflinePlayer;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.novasparkle.lunaspring.API.commands.LunaExecutor;
import org.novasparkle.lunaspring.API.commands.annotations.Permissions;
import org.novasparkle.lunaspring.API.commands.annotations.SubCommand;
import org.novasparkle.lunaspring.API.util.utilities.Utils;
import siozy.dev.hitcheck.configs.Config;
import siozy.dev.hitcheck.configs.data.players.PlayerData;
import siozy.dev.hitcheck.manager.StatisticManager;

import java.util.Collections;
import java.util.List;

@SubCommand(appliedCommand = "hitcheck", commandIdentifiers = {"info", "information"})
@Permissions("@.staff")
public class InfoSubCommand implements LunaExecutor {
    @Override
    public void invoke(CommandSender sender, String[] args) {
        if (args.length >= 2) {
            String targetStr = args[1];
            Player player = Bukkit.getPlayer(targetStr);
            PlayerData playerData;
            if (player == null) {
                OfflinePlayer offlinePlayer = Bukkit.getOfflinePlayerIfCached(targetStr);
                if (offlinePlayer == null) {
                    Config.sendMessage(sender, "playerNotFound", "player-%-" + targetStr);
                    return;
                }

                playerData = StatisticManager.getData(offlinePlayer);
                if (playerData == null) {
                    Config.sendMessage(sender, "playerNotFound", "player-%-" + targetStr);
                    return;
                }
            }

            playerData = StatisticManager.getData(player);

            StatisticManager.getPlayerStatistic(sender, playerData);
        }
    }

    @Override
    public List<String> tabComplete(CommandSender sender, List<String> args) {
        return args.size() == 1 ? Utils.getPlayerNicks(args.get(0), sender) : Collections.emptyList();
    }
}
