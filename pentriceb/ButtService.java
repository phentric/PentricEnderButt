/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  org.bukkit.ChatColor
 *  org.bukkit.Material
 *  org.bukkit.configuration.file.FileConfiguration
 *  org.bukkit.entity.Player
 *  org.bukkit.inventory.ItemStack
 *  org.bukkit.inventory.meta.ItemMeta
 */
package pentriceb;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import pentriceb.Main;

public final class ButtService {
    private final Main plugin;

    public ButtService(Main main) {
        this.plugin = main;
    }

    private FileConfiguration cfg() {
        return this.plugin.getConfig();
    }

    public List<String> getEnabledWorlds() {
        List list = this.cfg().getStringList("enabled-worlds");
        return list == null ? new ArrayList() : list;
    }

    public boolean isEnabledWorld(String string) {
        if (string == null) {
            return false;
        }
        List<String> list = this.getEnabledWorlds();
        if (list.isEmpty()) {
            return true;
        }
        for (String string2 : list) {
            if (string2 == null || !string2.equalsIgnoreCase(string)) continue;
            return true;
        }
        return false;
    }

    public boolean isEnabledWorld(Player player) {
        return player != null && this.isEnabledWorld(player.getWorld().getName());
    }

    public int getSlot() {
        int n = this.cfg().getInt("slot", 2);
        if (n < 0 || n > 35) {
            n = 2;
        }
        return n;
    }

    public String getItemName() {
        String string = this.cfg().getString("item.name", "&b&lEnderButt");
        if (string == null || string.trim().isEmpty()) {
            string = "&b&lEnderButt";
        }
        return string;
    }

    public ItemStack createItem() {
        ItemStack itemStack = new ItemStack(Material.ENDER_PEARL, 1);
        ItemMeta itemMeta = itemStack.getItemMeta();
        if (itemMeta != null) {
            itemMeta.setDisplayName(ChatColor.translateAlternateColorCodes((char)'&', (String)this.getItemName()));
            List list = this.cfg().getStringList("item.lore");
            if (list != null && !list.isEmpty()) {
                ArrayList<String> arrayList = new ArrayList<String>();
                for (String string : list) {
                    arrayList.add(ChatColor.translateAlternateColorCodes((char)'&', (String)(string == null ? "" : string)));
                }
                itemMeta.setLore(arrayList);
            }
            itemStack.setItemMeta(itemMeta);
        }
        return itemStack;
    }

    public boolean isButt(ItemStack itemStack) {
        if (itemStack == null || itemStack.getType() != Material.ENDER_PEARL) {
            return false;
        }
        if (!itemStack.hasItemMeta() || !itemStack.getItemMeta().hasDisplayName()) {
            return false;
        }
        String string = ChatColor.stripColor((String)itemStack.getItemMeta().getDisplayName());
        if (string == null) {
            return false;
        }
        String string2 = ChatColor.stripColor((String)ChatColor.translateAlternateColorCodes((char)'&', (String)this.getItemName()));
        if (string.equals(string2)) {
            return true;
        }
        return string.equals("EnderButt") || string.equals("Ender Butt");
    }

    public void ensure(Player player) {
        if (player == null || !player.isOnline() || !this.isEnabledWorld(player)) {
            return;
        }
        int n = this.getSlot();
        ItemStack itemStack = player.getInventory().getItem(n);
        if (this.isButt(itemStack)) {
            if (itemStack.getAmount() != 1) {
                itemStack.setAmount(1);
            }
            this.removeButtsExcept(player, n);
            return;
        }
        ItemStack itemStack2 = null;
        int n2 = -1;
        ItemStack[] itemStackArray = player.getInventory().getContents();
        for (int i = 0; i < itemStackArray.length; ++i) {
            if (i == n || !this.isButt(itemStackArray[i])) continue;
            itemStack2 = itemStackArray[i];
            n2 = i;
            break;
        }
        if (itemStack != null && itemStack.getType() != Material.AIR) {
            HashMap hashMap = new HashMap();
            hashMap.putAll(player.getInventory().addItem(new ItemStack[]{itemStack.clone()}));
            for (ItemStack itemStack3 : hashMap.values()) {
                player.getWorld().dropItemNaturally(player.getLocation(), itemStack3);
            }
        }
        if (itemStack2 != null) {
            player.getInventory().setItem(n2, null);
            itemStack2.setAmount(1);
            player.getInventory().setItem(n, itemStack2);
        } else {
            player.getInventory().setItem(n, this.createItem());
        }
        this.removeButtsExcept(player, n);
    }

    private void removeButtsExcept(Player player, int n) {
        ItemStack[] itemStackArray = player.getInventory().getContents();
        for (int i = 0; i < itemStackArray.length; ++i) {
            if (i == n || !this.isButt(itemStackArray[i])) continue;
            player.getInventory().setItem(i, null);
        }
    }

    public void remove(Player player) {
        if (player == null) {
            return;
        }
        ItemStack[] itemStackArray = player.getInventory().getContents();
        for (int i = 0; i < itemStackArray.length; ++i) {
            if (!this.isButt(itemStackArray[i])) continue;
            player.getInventory().setItem(i, null);
        }
    }
}

