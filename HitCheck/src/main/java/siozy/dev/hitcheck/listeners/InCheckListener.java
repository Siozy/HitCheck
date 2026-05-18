package siozy.dev.hitcheck.listeners;

import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryDragEvent;
import org.bukkit.event.player.*;
import org.novasparkle.lunaspring.API.events.LunaHandler;
import org.novasparkle.lunaspring.API.util.utilities.AnnounceUtils;
import siozy.dev.hitcheck.check.Check;
import siozy.dev.hitcheck.configs.Config;
import siozy.dev.hitcheck.manager.CheckManager;

@LunaHandler
public class InCheckListener implements Listener {

    @EventHandler
    public void onMove(PlayerMoveEvent event) {
        Player player = event.getPlayer();

        Check check = CheckManager.getCheck(player, false);
        if (check != null) {
            var section = Config.getSection("Check.settings.targetActions.move");
            if (section == null) return;
            if (section.getBoolean("cancel")) {
                event.setCancelled(true);
                AnnounceUtils.sendMessage(player, section.getStringList("cancelMessage"));
            }
        }

    }

    @EventHandler
    public void onItemDrop(PlayerDropItemEvent event) {
        Player player = event.getPlayer();

        Check check = CheckManager.getCheck(player, false);
        if (check != null) {
            var section = Config.getSection("Check.settings.targetActions.dropItem");
            if (section == null) return;
            if (section.getBoolean("cancel")) {
                event.setCancelled(true);
                AnnounceUtils.sendMessage(player, section.getStringList("cancelMessage"));
            }
        }
    }

    @EventHandler
    public void onInteract(PlayerInteractEvent event) {
        Player player = event.getPlayer();

        Check check = CheckManager.getCheck(player, false);
        if (check != null) {
            var section = Config.getSection("Check.settings.targetActions.interact");
            if (section == null) return;
            if (section.getBoolean("cancel")) {
                event.setCancelled(true);
                AnnounceUtils.sendMessage(player, section.getStringList("cancelMessage"));
            }
        }
    }

    @EventHandler
    public void onDrag(InventoryDragEvent event) {
        Player player = (Player) event.getWhoClicked();

        Check check = CheckManager.getCheck(player, false);
        if (check != null) {
            var section = Config.getSection("Check.settings.targetActions.inventoryDrag");
            if (section == null) return;
            if (section.getBoolean("cancel")) {
                event.setCancelled(true);
                AnnounceUtils.sendMessage(player, section.getStringList("cancelMessage"));
            }
        }
    }

    @EventHandler
    public void onConsume(PlayerItemConsumeEvent event) {
        Player player = event.getPlayer();

        Check check = CheckManager.getCheck(player, false);
        if (check != null) {
            var section = Config.getSection("Check.settings.targetActions.consume");
            if (section == null) return;
            if (section.getBoolean("cancel")) {
                event.setCancelled(true);
                AnnounceUtils.sendMessage(player, section.getStringList("cancelMessage"));
            }
        }
    }

    @EventHandler
    public void onCommand(PlayerCommandPreprocessEvent event) {
        Player player = event.getPlayer();
        String command = event.getMessage();

        Check check = CheckManager.getCheck(player, false);
        if (check != null) {
            var section = Config.getSection("Check.settings.targetActions.otherCommands");
            if (section == null) return;
            if (section.getBoolean("cancel")) {
                var whitelisted = section.getStringList("whitelisted");
                if (!whitelisted.contains(command)) {
                    event.setCancelled(true);
                    AnnounceUtils.sendMessage(player, section.getStringList("cancelMessage"));
                }
            }
        }
    }
}
