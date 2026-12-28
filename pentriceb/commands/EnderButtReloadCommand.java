/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  org.bukkit.ChatColor
 *  org.bukkit.command.Command
 *  org.bukkit.command.CommandExecutor
 *  org.bukkit.command.CommandSender
 */
package pentriceb.commands;

import org.bukkit.ChatColor;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import pentriceb.Main;

public final class EnderButtReloadCommand
implements CommandExecutor {
    private final Main plugin;

    public EnderButtReloadCommand(Main main) {
        this.plugin = main;
    }

    public boolean onCommand(CommandSender commandSender, Command command, String string, String[] stringArray) {
        if (commandSender.hasPermission("pentriceb.reload") || commandSender.hasPermission("enderbutt.reload")) {
            this.plugin.reloadConfig();
            commandSender.sendMessage(ChatColor.translateAlternateColorCodes((char)'&', (String)"&aPentricEB config reloaded."));
            return true;
        }
        String string2 = this.plugin.getConfig().getString("nopermissions", "&cYou don't have permission");
        commandSender.sendMessage(ChatColor.translateAlternateColorCodes((char)'&', (String)(string2 == null ? "&cYou don't have permission" : string2)));
        return true;
    }
}

