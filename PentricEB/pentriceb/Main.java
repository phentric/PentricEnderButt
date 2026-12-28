/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  org.bukkit.command.CommandExecutor
 *  org.bukkit.command.PluginCommand
 *  org.bukkit.entity.Player
 *  org.bukkit.event.Listener
 *  org.bukkit.plugin.Plugin
 *  org.bukkit.plugin.java.JavaPlugin
 */
package pentriceb;

import java.util.List;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.PluginCommand;
import org.bukkit.entity.Player;
import org.bukkit.event.Listener;
import org.bukkit.plugin.Plugin;
import org.bukkit.plugin.java.JavaPlugin;
import pentriceb.ButtService;
import pentriceb.InventoryListener;
import pentriceb.PlayerListener;
import pentriceb.commands.EnderButtCommand;
import pentriceb.commands.EnderButtReloadCommand;

public final class Main
extends JavaPlugin {
    private ButtService buttService;

    public void onEnable() {
        PluginCommand pluginCommand;
        this.saveDefaultConfig();
        this.buttService = new ButtService(this);
        this.getServer().getPluginManager().registerEvents((Listener)new PlayerListener(this), (Plugin)this);
        this.getServer().getPluginManager().registerEvents((Listener)new InventoryListener(this), (Plugin)this);
        this.getServer().getScheduler().runTaskTimer((Plugin)this, new Runnable(){

            @Override
            public void run() {
                for (Player player : Main.this.getServer().getOnlinePlayers()) {
                    Main.this.buttService.ensure(player);
                }
            }
        }, 20L, 20L);
        PluginCommand pluginCommand2 = this.getCommand("pentriceb");
        if (pluginCommand2 != null) {
            pluginCommand2.setExecutor((CommandExecutor)new EnderButtCommand(this));
        }
        if ((pluginCommand = this.getCommand("pentricebreload")) != null) {
            pluginCommand.setExecutor((CommandExecutor)new EnderButtReloadCommand(this));
        }
        List<String> list = this.buttService.getEnabledWorlds();
        this.getLogger().info("Enabled worlds: " + (list.isEmpty() ? "ALL" : list.toString()) + " | Slot: " + this.buttService.getSlot() + " | Cooldown: " + this.getConfig().getDouble("cooldown", 5.0) + "s | Remove on leave: " + this.getConfig().getBoolean("remove-on-leave", true));
    }

    public void onDisable() {
    }

    public ButtService getButtService() {
        return this.buttService;
    }
}

