package siozy.dev.hitcheck.listeners;

import org.bukkit.Bukkit;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.player.AsyncPlayerChatEvent;
import org.novasparkle.lunaspring.API.events.LunaHandler;
import org.novasparkle.lunaspring.API.util.utilities.AnnounceUtils;
import siozy.dev.hitcheck.HitCheck;
import siozy.dev.hitcheck.check.Check;
import siozy.dev.hitcheck.check.StopReason;
import siozy.dev.hitcheck.configs.Config;
import siozy.dev.hitcheck.manager.CheckManager;

import java.util.List;

@LunaHandler
public class ChatListener implements Listener {

    @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
    public void onPlayerChat(AsyncPlayerChatEvent event) {
        Player sender = event.getPlayer();
        var formats = Config.getSection("ChatSettings.formats");

        Check check = CheckManager.getCheck(sender, false);
        if (check != null) {
            event.setCancelled(true);
            Player staff = check.getStaff();

            String message = event.getMessage();
            this.processContent(check, message);
            AnnounceUtils.sendMessage(staff, formats.getString("fromTarget"), "target-%-" + check.getTarget().getName(), "message-%-" + event.getMessage());
            AnnounceUtils.sendMessage(sender, formats.getString("asSelf"), "message-%-" + message);
        }

        Check staffCheck = CheckManager.getCheck(sender, true);
        if (staffCheck != null) {
            String message = event.getMessage();

            if (message.startsWith("!")) {
                String globalMessage = message.substring(1).trim();
                event.setMessage(globalMessage);

                Player target = staffCheck.getTarget();
                event.getRecipients().remove(target);

                return;
            } else {
                event.setCancelled(true);
                Player target = staffCheck.getTarget();

                AnnounceUtils.sendMessage(target, formats.getString("fromStaff"), "staff-%-" + sender.getName(), "message-%-" + message);
                AnnounceUtils.sendMessage(sender, formats.getString("asSelf"), "message-%-" + message);
                return;
            }
        }

        event.getRecipients().removeIf(recipient -> CheckManager.getCheck(recipient, false) != null);
    }

    private void processContent(Check check, String content) {
        var autoBan = Config.getSection("Check.autoBan.byWords");
        if (autoBan == null || !autoBan.getBoolean("enabled")) return;

        String lowerContent = content.toLowerCase();

        for (String key : autoBan.getKeys(false)) {
            var params = autoBan.getConfigurationSection(key);
            if (params == null) continue;

            List<String> checkContent = params.getStringList("content");
            if (checkContent.isEmpty()) continue;

            String type = params.getString("type", "contains").toLowerCase();

            if (type.equalsIgnoreCase("equals")) {
                boolean match = checkContent.stream().anyMatch(word -> word.toLowerCase().equalsIgnoreCase(lowerContent));

                if (match) {
                    executeAutoBan(check, params);
                    return;
                }
            } else if (type.equalsIgnoreCase("contains")) {
                boolean match = checkContent.stream().anyMatch(word -> lowerContent.contains(word.toLowerCase()));

                if (match) {
                    executeAutoBan(check, params);
                    return;
                }
            }
        }
    }

    private void executeAutoBan(Check check, ConfigurationSection params) {
        Bukkit.getScheduler().runTask(HitCheck.getInstance(), () -> {
            CheckManager.stopCheck(check, StopReason.AUTO_BAN);

            AnnounceUtils.sendMessage(Bukkit.getConsoleSender(),
                    params.getStringList("additive_actions"),
                    "target-%-" + check.getLastTargetName(),
                    "staff-%-" + check.getLastStaffName());
        });
    }
}
