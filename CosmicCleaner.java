package ru.cosmicfluff.cleaner;

import net.kyori.adventure.text.minimessage.MiniMessage;
import org.bukkit.Bukkit;
import org.bukkit.World;
import org.bukkit.entity.Enemy;
import org.bukkit.entity.Entity;
import org.bukkit.entity.ExperienceOrb;
import org.bukkit.entity.Item;
import org.bukkit.entity.Tameable;
import org.bukkit.plugin.java.JavaPlugin;

public final class CosmicCleaner extends JavaPlugin {
    private final MiniMessage miniMessage = MiniMessage.miniMessage();

    @Override
    public void onEnable() {
        saveDefaultConfig();
        long seconds = Math.max(10L, getConfig().getLong("interval-seconds", 120L));
        long ticks = seconds * 20L;

        Bukkit.getScheduler().runTaskTimer(
                this, this::cleanAllWorlds, ticks, ticks
        );

        getLogger().info("CosmicCleaner включён. Интервал: " + seconds + " сек.");
    }

    private void cleanAllWorlds() {
        int mobs = 0;
        int items = 0;
        int exp = 0;

        for (World world : Bukkit.getWorlds()) {
            for (Entity entity : world.getEntities()) {
                if (entity instanceof Item) {
                    entity.remove();
                    items++;
                    continue;
                }

                if (getConfig().getBoolean("clear-experience-orbs", true)
                        && entity instanceof ExperienceOrb) {
                    entity.remove();
                    exp++;
                    continue;
                }

                if (entity instanceof Tameable tameable && tameable.isTamed()) {
                    continue;
                }

                if (entity instanceof Enemy) {
                    entity.remove();
                    mobs++;
                }
            }
        }

        getLogger().info("Очистка: мобов=" + mobs + ", предметов=" + items
                + ", сфер опыта=" + exp);

        if (getConfig().getBoolean("messages.enabled", true)) {
            String message = getConfig().getString("messages.cleanup", "");
            if (message != null && !message.isBlank()) {
                message = message.replace("%mobs%", String.valueOf(mobs))
                        .replace("%items%", String.valueOf(items))
                        .replace("%exp%", String.valueOf(exp));
                Bukkit.broadcast(miniMessage.deserialize(message));
            }
        }
    }

    @Override
    public void onDisable() {
        getLogger().info("CosmicCleaner выключен.");
    }
}
