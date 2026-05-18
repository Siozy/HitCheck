package siozy.dev.hitcheck.manager;

import lombok.Getter;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.entity.Player;
import org.novasparkle.lunaspring.API.util.utilities.AnnounceUtils;

import java.util.Collections;
import java.util.List;

@Getter
public class NotificationSettings {
    private final boolean enabled;
    private final List<String> content;
    private final boolean repeat;
    private final int delay;

    public NotificationSettings(ConfigurationSection section) {
        this.enabled = section.getBoolean("enabled");
        if (section.isList("content")) {
            this.content = section.getStringList("content");
        } else {
            this.content = Collections.singletonList(section.getString("content", ""));
        }
        this.repeat = section.getConfigurationSection("repeat").getBoolean("enabled");
        this.delay = section.getConfigurationSection("repeat").getInt("delay", 1);
    }

    public boolean shouldNotify(int elapsedSeconds) {
        if (!enabled) return false;
        if (!repeat) return elapsedSeconds == 0;
        return elapsedSeconds % delay == 0;
    }

    public void sendNotify(Player player, String...rpl) {
        AnnounceUtils.sendMessage(player, this.content, rpl);
    }
}