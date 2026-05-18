package siozy.dev.hitcheck.configs.data;

import lombok.experimental.UtilityClass;
import org.novasparkle.lunaspring.API.configuration.Configuration;
import siozy.dev.hitcheck.HitCheck;

@UtilityClass
public class MainData {
    private final Configuration config;

    static {
        config = new Configuration(HitCheck.getInstance().getDataFolder(), "data/main");
    }

    public void reload() {
        config.reload();
    }

    public int getInt(String path, int def) {
        return config.self().getInt(path, def);
    }

    public void setInt(String path, int newValue) {
        config.setInt(path, newValue);
        config.save();
    }
}
