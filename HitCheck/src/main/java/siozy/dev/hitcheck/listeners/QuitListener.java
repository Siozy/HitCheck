package siozy.dev.hitcheck.listeners;

import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerQuitEvent;
import org.novasparkle.lunaspring.API.events.LunaHandler;
import siozy.dev.hitcheck.check.Check;
import siozy.dev.hitcheck.check.StopReason;
import siozy.dev.hitcheck.manager.CheckManager;

@LunaHandler
public class QuitListener implements Listener {

    @EventHandler
    public void onLeave(PlayerQuitEvent event) {
        Player player = event.getPlayer();

        Check check = CheckManager.getCheck(player, false);
        if (check != null) CheckManager.stopCheck(check, StopReason.LEAVE);
        else {
            Check staffCheck = CheckManager.getCheck(player, true);
            if (staffCheck != null) CheckManager.stopCheck(staffCheck, StopReason.STAFF_LEAVE);
        }
    }
}
