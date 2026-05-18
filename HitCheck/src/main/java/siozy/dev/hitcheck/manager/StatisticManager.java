package siozy.dev.hitcheck.manager;

import lombok.experimental.UtilityClass;
import org.bukkit.Bukkit;
import org.bukkit.OfflinePlayer;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import siozy.dev.hitcheck.HitCheck;
import siozy.dev.hitcheck.configs.Config;
import siozy.dev.hitcheck.configs.data.MainData;
import siozy.dev.hitcheck.configs.data.players.PlayerData;

import java.io.File;
import java.util.*;

@UtilityClass
public class StatisticManager {
    private final Set<PlayerData> playerData = new HashSet<>();

    static {
        loadData();
    }

    public void loadData() {
        File dir = new File(HitCheck.getInstance().getDataFolder(), "data/players");
        if (!dir.exists() || !dir.isDirectory()) return;
        File[] files = dir.listFiles();
        if (files == null || files.length < 1) return;

        playerData.forEach(PlayerData::reloadConfig);
        playerData.clear();
        Arrays.stream(files).map(PlayerData::new).forEach(playerData::add);
    }

    public PlayerData getData(Player player) {
        return playerData.stream()
                .filter(data -> data.getUuid().equals(player.getUniqueId()))
                .findFirst()
                .orElseGet(() -> {
                    PlayerData data = new PlayerData(player);
                    playerData.add(data);

                    return data;
                });
    }

    public PlayerData getData(OfflinePlayer player) {
        return playerData.stream()
                .filter(data -> data.getUuid().equals(player.getUniqueId()))
                .findFirst()
                .orElse(null);
    }

    public void getGlobalStatistic(CommandSender requester) {
        int checks = MainData.getInt("checksSize", 0);
        int positive = MainData.getInt("positiveChecks", 0);
        int negative = MainData.getInt("negativeChecks", 0);
        int undefined = MainData.getInt("undefinedChecks", 0);

        double positivePercent = (checks > 0) ? (double) positive * 100 / checks : 0;
        double negativePercent = (checks > 0) ? (double) negative * 100 / checks : 0;
        double undefinedPercent = (checks > 0) ? (double) undefined * 100 / checks : 0;

        Config.sendMessage(requester, "statistic.global",
                "checks-%-" + checks,
                "positive-%-" + positive,
                "negative-%-" + negative,
                "undefined-%-" + undefined,
                "positivePercent-%-" + positivePercent,
                "negativePercent-%-" + negativePercent,
                "undefinedPercent-%-" + undefinedPercent);
    }

    // TODO: Add info about last check, if player is Staff, add statistic about checks, which he did;
    public void getPlayerStatistic(CommandSender requester, PlayerData playerData) {
        int checks = playerData.getInt("checksSize", 0);
        int positive = playerData.getInt("positiveChecks", 0);
        int negative = playerData.getInt("negativeChecks", 0);
        int undefined = playerData.getInt("undefinedChecks", 0);

        double positivePercent = (checks > 0) ? (double) positive * 100 / checks : 0;
        double negativePercent = (checks > 0) ? (double) negative * 100 / checks : 0;
        double undefinedPercent = (checks > 0) ? (double) undefined * 100 / checks : 0;

        var strings = Config.getSection("strings");
        if (strings == null) throw new NullPointerException();

        Player player = Bukkit.getPlayer(playerData.getUuid());

        List<String> placeholders = new ArrayList<>(List.of(
                "uuid-%-" + playerData.getUuid(),
                "checks-%-" + checks,
                "positive-%-" + positive,
                "positivePercent-%-" + String.format("%.2f", positivePercent),
                "negative-%-" + negative,
                "negativePercent-%-" + String.format("%.2f", negativePercent),
                "undefined-%-" + undefined,
                "undefinedPercent-%-" + String.format("%.2f", undefinedPercent)
        ));

        if (player != null) {
            boolean isStaff = player.hasPermission("hitcheck.staff");

            String status = player.hasPermission("hitcheck.admin") ? strings.getString("admin") :
                    isStaff ? strings.getString("staff") :
                            strings.getString("defaultUser");

            placeholders.add("name-%-" + player.getName());
            placeholders.add("status-%-" + status);

            if (isStaff) {

            }
        }

        Config.sendMessage(requester, "statistic.playerData.default", placeholders.toArray(new String[0]));
    }
}
