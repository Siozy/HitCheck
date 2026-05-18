package siozy.dev.hitcheck.commands;

import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.novasparkle.lunaspring.API.commands.Invocation;
import org.novasparkle.lunaspring.API.commands.LunaExecutor;
import org.novasparkle.lunaspring.API.commands.annotations.Flags;
import org.novasparkle.lunaspring.API.commands.annotations.Permissions;
import org.novasparkle.lunaspring.API.commands.annotations.SubCommand;
import org.novasparkle.lunaspring.API.commands.processor.NoArgCommand;
import siozy.dev.hitcheck.configs.Config;
import siozy.dev.hitcheck.configs.LocationConfig;
import siozy.dev.hitcheck.manager.LocationManager;

import java.util.List;

@SubCommand(appliedCommand = "hitcheck", commandIdentifiers = {"addloc", "addlocation"})
@Permissions("@.admin")
@Flags(NoArgCommand.AccessFlag.PLAYER_ONLY)
public class AddLocationSubCommand implements Invocation {
    @Override
    public void invoke(CommandSender sender, String[] args) {
        Player player = (Player) sender;
        var loc = player.getLocation();
        LocationConfig.setLocation(loc);
        Config.sendMessage(player, "successAddLocation", "x-%-" + loc.getBlockX(), "y-%-" + loc.getBlockY(), "z-%-" + loc.getBlockZ());
    }
}
