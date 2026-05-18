package siozy.dev.hitcheck.configs.data.players;

import lombok.Getter;
import org.bukkit.entity.Player;
import org.novasparkle.lunaspring.API.configuration.Configuration;
import siozy.dev.hitcheck.HitCheck;
import siozy.dev.hitcheck.check.Check;
import siozy.dev.hitcheck.check.StopReason;
import siozy.dev.hitcheck.configs.data.MainData;

import java.io.File;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.UUID;

@Getter
public class PlayerData {
    private final Configuration config;
    private final UUID uuid;

    public PlayerData(File file) {
        this.config = new Configuration(file);
        this.uuid = UUID.fromString(file.getName().replace(".yml", ""));
    }

    public PlayerData(Player player) {
        this.config = new Configuration(HitCheck.getInstance().getDataFolder(), "data/players/" + player.getUniqueId());
        this.uuid = player.getUniqueId();
        this.config.setInt("negativeChecks", 0);
        this.config.setInt("positiveChecks", 0);
        this.config.setInt("undefinedChecks", 0);
        this.config.setInt("checksSize", 0);
    }

    public void reloadConfig() {
        config.reload();
    }

    public void setInt(String path, int value) {
        this.config.setInt(path, value);
        this.config.save();
    }

    public int getInt(String path, int def) {
        return config.self().getInt(path, def);
    }

    private void setCheck(Check endCheck, boolean isStaff, String endReason) {
        var section = this.config.createSection("checks", endCheck.getIdentifier());
        String path = section.getName() + ".";

        if (isStaff) {
            this.config.setString(path + "target", endCheck.getLastTargetName());
        } else this.config.setString(path + "staff", endCheck.getLastStaffName());

        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm");
        String formattedDate = LocalDateTime.now().format(formatter);
        this.config.setString(path + "endDate", formattedDate);
        this.config.setString(path+ "endReason", endReason);

        MainData.setInt("checksSize", MainData.getInt("checksSize", 0) + 1);
        this.config.setInt("checksSize", this.config.getInt("checksSize") + 1);

        this.config.save();
    }

    public void setCheck(Check check, boolean isStaff, StopReason reason) {
        switch (reason) {
            case LEAVE, AUTO_BAN, TIME_LEFT, CONFESSION, CHEAT_PLAYER -> {
                this.config.setInt("negativeChecks", this.config.getInt("negativeChecks") + 1);
                MainData.setInt("negativeChecks", MainData.getInt("negativeChecks", 0) + 1);
            }
            case FORCE, STAFF_LEAVE -> {
                this.config.setInt("undefinedChecks", this.config.getInt("undefinedChecks") + 1);
                MainData.setInt("undefinedChecks", MainData.getInt("undefinedChecks", 0) + 1);
            }
            case FAIR_PLAYER -> {
                this.config.setInt("positiveChecks", this.config.getInt("positiveChecks") + 1);
                MainData.setInt("positiveChecks", MainData.getInt("positiveChecks", 0) + 1);
            }
        }
        this.setCheck(check, isStaff, reason.getKey());
    }
}
