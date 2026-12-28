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

import java.util.Arrays;
import java.util.List;
import java.util.Locale;
import org.bukkit.ChatColor;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import pentriceb.Main;

public final class EnderButtCommand
implements CommandExecutor {
    private static final List<String> DEFAULT_HELP = Arrays.asList("&8&m--------&r &b&lPentricEB &8&m--------", "&e/pentriceb &7- Show this help message", "&e/pentriceb reload &7- Reload the PentricEB config", "&e/pentricebreload &7- Also reloads the PentricEB config", "&7You get the &bEnderButt &7automatically in &e%worlds% &7(placed in your %slot%).", "&7Right-click it to launch yourself. Cooldown: &e%cooldown%s", "&8&m----------------------------");
    private final Main plugin;

    public EnderButtCommand(Main main) {
        this.plugin = main;
    }

    public boolean onCommand(CommandSender commandSender, Command command, String string, String[] stringArray) {
        if (stringArray.length > 0 && stringArray[0].equalsIgnoreCase("reload")) {
            if (commandSender.hasPermission("pentriceb.reload") || commandSender.hasPermission("enderbutt.reload")) {
                this.plugin.reloadConfig();
                commandSender.sendMessage(this.color("&aPentricEB config reloaded."));
            } else {
                commandSender.sendMessage(this.noPermission());
            }
            return true;
        }
        List<String> list = this.plugin.getConfig().getStringList("help");
        if (list == null || list.isEmpty()) {
            list = DEFAULT_HELP;
        }
        for (String string2 : list) {
            if (string2 == null) continue;
            commandSender.sendMessage(this.color(this.applyPlaceholders(string2)));
        }
        return true;
    }

    private String applyPlaceholders(String string) {
        String string2;
        List<String> list = this.plugin.getButtService().getEnabledWorlds();
        if (list.isEmpty()) {
            string2 = "all worlds";
        } else {
            StringBuilder stringBuilder = new StringBuilder();
            for (String string3 : list) {
                if (stringBuilder.length() > 0) {
                    stringBuilder.append(", ");
                }
                stringBuilder.append(string3);
            }
            string2 = stringBuilder.toString();
        }
        int n = this.plugin.getButtService().getSlot();
        String string4 = n <= 8 ? this.ordinal(n + 1) + " hotbar slot" : "inventory slot " + (n + 1);
        double d = this.plugin.getConfig().getDouble("cooldown", 5.0);
        String string5 = String.format(Locale.ENGLISH, "%.1f", d);
        if (string5.endsWith(".0")) {
            string5 = string5.substring(0, string5.length() - 2);
        }
        return string.replace("%worlds%", string2).replace("%slot%", string4).replace("%cooldown%", string5);
    }

    private String ordinal(int n) {
        int n2 = n % 100;
        if (n2 >= 11 && n2 <= 13) {
            return n + "th";
        }
        switch (n % 10) {
            case 1: {
                return n + "st";
            }
            case 2: {
                return n + "nd";
            }
            case 3: {
                return n + "rd";
            }
        }
        return n + "th";
    }

    private String color(String string) {
        return ChatColor.translateAlternateColorCodes((char)'&', (String)string);
    }

    private String noPermission() {
        String string = this.plugin.getConfig().getString("nopermissions", "&cYou don't have permission");
        return this.color(string == null ? "&cYou don't have permission" : string);
    }
}

