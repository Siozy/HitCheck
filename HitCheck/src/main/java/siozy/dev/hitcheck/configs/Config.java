package siozy.dev.hitcheck.configs;

import lombok.experimental.UtilityClass;
import org.bukkit.command.CommandSender;
import org.bukkit.configuration.ConfigurationSection;
import org.novasparkle.lunaspring.API.configuration.PluginConfig;
import siozy.dev.hitcheck.HitCheck;

import java.util.List;

@UtilityClass
public class Config {
    private final PluginConfig config;

    static {
        HitCheck.getInstance().saveDefaultConfig();
        config = new PluginConfig(HitCheck.getInstance());
    }

    public void reload() {
        config.reload();
    }

    public void sendMessage(CommandSender sender, String messageID, String...rpl) {
        config.sendMessage(sender, messageID, rpl);
    }

    public int getInt(String path, int def) {
        return config.self().getInt(path, def);
    }

    public ConfigurationSection getSection(String path) {
        return config.getSection(path);
    }

    public List<String> getStrList(String path) {
        return config.getStringList(path);
    }
}
