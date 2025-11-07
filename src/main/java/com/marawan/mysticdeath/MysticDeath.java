package com.marawan.mysticdeath;

import org.bukkit.Bukkit;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Player;
import org.bukkit.entity.Projectile;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDamageEvent;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.entity.PlayerDeathEvent;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.projectiles.ProjectileSource;

public class MysticDeath extends JavaPlugin implements Listener {

    private String deathMessage;

    @Override
    public void onEnable() {
        saveDefaultConfig();
        deathMessage = getConfig().getString("death-message", "%player% Is Rip");
        Bukkit.getPluginManager().registerEvents(this, this);
    }

    @Override
    public void onDisable() { }

    @EventHandler
    public void onPlayerDeath(PlayerDeathEvent event) {
        Player victim = event.getEntity();
        String playerName = victim.getName();
        String killerName = "Unknown";

        if (victim.getKiller() != null) {
            killerName = victim.getKiller().getName();
        } else {
            EntityDamageEvent last = victim.getLastDamageCause();
            if (last instanceof EntityDamageByEntityEvent) {
                Entity damager = ((EntityDamageByEntityEvent) last).getDamager();

                if (damager instanceof Player) {
                    killerName = ((Player) damager).getName();
                } else if (damager instanceof Projectile) {
                    Projectile proj = (Projectile) damager;
                    ProjectileSource shooter = proj.getShooter();
                    if (shooter instanceof Player) {
                        killerName = ((Player) shooter).getName();
                    } else {
                        killerName = proj.getType().name().toLowerCase();
                    }
                } else {
                    killerName = damager.getType().name().toLowerCase();
                }
            } else {
                killerName = last != null ? last.getCause().name().toLowerCase() : "environment";
            }
        }

        String message = deathMessage.replace("%player%", playerName).replace("%killer%", killerName);
        Bukkit.broadcastMessage(message);
    }
}
