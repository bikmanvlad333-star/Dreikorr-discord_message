package com.franix.abusealert;

import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.ClickType;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.player.PlayerGameModeChangeEvent;
import org.bukkit.GameMode;
import org.bukkit.inventory.ItemStack;
import org.bukkit.plugin.java.JavaPlugin;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

public class AbuseAlertPlugin extends JavaPlugin implements Listener {

    private final Map<UUID, PlayerSession> activeSessions = new HashMap<>();
    private String webhookUrl;
    private String trackedPermission;
    private int minItemsToReport;
    private Set<Material> ignoredItems;

    @Override
    public void onEnable() {
        saveDefaultConfig();
        loadConfig();
        getServer().getPluginManager().registerEvents(this, this);
        getLogger().info("Dreikorr-discord_message активирован!");
    }

    @Override
    public void onDisable() {
        getLogger().info("Dreikorr-discord_message деактивирован!");
    }

    private void loadConfig() {
        reloadConfig();
        webhookUrl = getConfig().getString("discord-webhook-url", "");
        trackedPermission = getConfig().getString("tracked-permission", "abusealert.track");
        minItemsToReport = getConfig().getInt("min-items-to-report", 10);
        
        ignoredItems = new HashSet<>();
        for (String item : getConfig().getStringList("ignored-items")) {
            try {
                ignoredItems.add(Material.valueOf(item.toUpperCase()));
            } catch (IllegalArgumentException e) {
                getLogger().warning("Неизвестный предмет в ignored-items: " + item);
            }
        }
    }

    @EventHandler
    public void onGameModeChange(PlayerGameModeChangeEvent event) {
        Player player = event.getPlayer();
        
        if (!player.hasPermission(trackedPermission)) {
            return;
        }

        UUID playerId = player.getUniqueId();

        if (event.getNewGameMode() == GameMode.CREATIVE) {
            activeSessions.put(playerId, new PlayerSession(player.getName()));
            getLogger().info("Начата сессия креатива для " + player.getName());
        } else {
            PlayerSession session = activeSessions.remove(playerId);
            if (session != null && session.getTotalItems() >= minItemsToReport) {
                sendReport(player.getName(), session);
            }
        }
    }

    @EventHandler
    public void onInventoryClick(InventoryClickEvent event) {
        if (!(event.getWhoClicked() instanceof Player)) {
            return;
        }

        Player player = (Player) event.getWhoClicked();
        
        if (!player.hasPermission(trackedPermission)) {
            return;
        }

        if (player.getGameMode() != GameMode.CREATIVE) {
            return;
        }

        UUID playerId = player.getUniqueId();
        PlayerSession session = activeSessions.get(playerId);

        if (session == null) {
            return;
        }

        ItemStack item = event.getCurrentItem();
        if (item == null || item.getType() == Material.AIR) {
            return;
        }

        if (ignoredItems.contains(item.getType())) {
            return;
        }

        if (event.getClick() == ClickType.CREATIVE || event.getClick() == ClickType.CREATIVE_SWAP) {
            session.addItem(item.getType(), item.getAmount());
        }
    }

    private void sendReport(String playerName, PlayerSession session) {
        String date = LocalDateTime.now().format(DateTimeFormatter.ofPattern("dd.MM"));
        int minutes = session.getDurationMinutes();
        
        StringBuilder message = new StringBuilder();
        message.append(date).append(" администратор **").append(playerName).append("** злоупотребил креативом: за ")
               .append(minutes).append(" минут достал и разложил по сундукам на своей базе предметы, которые нельзя получать нечестно.\n\n");
        message.append("**Что было взято из креатива:**\n");

        Map<Material, Integer> items = session.getItems();
        for (Map.Entry<Material, Integer> entry : items.entrySet()) {
            Material material = entry.getKey();
            int amount = entry.getValue();
            String itemName = ItemTranslator.translate(material);
            
            if (amount >= 64) {
                message.append("• ~").append(amount).append(" ").append(itemName).append("\n");
            } else {
                message.append("• ").append(amount).append(" ").append(itemName).append("\n");
            }
        }

        Bukkit.getScheduler().runTaskAsynchronously(this, () -> {
            try {
                DiscordWebhook.send(webhookUrl, message.toString());
                getLogger().info("Отчет отправлен в Discord для " + playerName);
            } catch (Exception e) {
                getLogger().severe("Ошибка отправки отчета в Discord: " + e.getMessage());
            }
        });
    }

    private static class PlayerSession {
        private final String playerName;
        private final long startTime;
        private final Map<Material, Integer> items = new HashMap<>();

        public PlayerSession(String playerName) {
            this.playerName = playerName;
            this.startTime = System.currentTimeMillis();
        }

        public void addItem(Material material, int amount) {
            items.put(material, items.getOrDefault(material, 0) + amount);
        }

        public Map<Material, Integer> getItems() {
            return items;
        }

        public int getTotalItems() {
            return items.values().stream().mapToInt(Integer::intValue).sum();
        }

        public int getDurationMinutes() {
            return (int) ((System.currentTimeMillis() - startTime) / 60000);
        }
    }
}
