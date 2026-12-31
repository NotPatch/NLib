package com.notpatch.nlib.builder;

import com.notpatch.nlib.util.ColorUtil;
import lombok.Builder;
import lombok.Data;
import lombok.AllArgsConstructor;
import lombok.NoArgsConstructor;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.Registry;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.inventory.ItemFlag;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;

import java.util.*;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ItemBuilder {

    private Material material;
    private int amount;
    private String displayName;
    private List<String> lore;
    private Map<Enchantment, Integer> enchantments;
    private List<ItemFlag> itemFlags;
    private boolean unbreakable;
    private boolean glow;
    private int customModelData;

    public ItemStack build() {
        ItemStack item = new ItemStack(material != null ? material : Material.BARRIER,
                amount > 0 ? amount : 1);
        ItemMeta meta = item.getItemMeta();

        if (meta != null) {
            if (displayName != null) {
                meta.setDisplayName(displayName);
            }

            if (lore != null && !lore.isEmpty()) {
                meta.setLore(lore);
            }

            meta.setUnbreakable(unbreakable);

            if (customModelData > 0) {
                meta.setCustomModelData(customModelData);
            }

            if (itemFlags != null) {
                for (ItemFlag flag : itemFlags) {
                    meta.addItemFlags(flag);
                }
            }

            // An enchanted item already glows, and its real enchantments should stay visible
            if (glow && (enchantments == null || enchantments.isEmpty())) {
                meta.addEnchant(Enchantment.FLAME, 1, true);
                meta.addItemFlags(ItemFlag.HIDE_ENCHANTS);
            }

            item.setItemMeta(meta);
        }

        if (enchantments != null) {
            for (Map.Entry<Enchantment, Integer> entry : enchantments.entrySet()) {
                item.addUnsafeEnchantment(entry.getKey(), entry.getValue());
            }
        }

        return item;
    }

    public ItemBuilder addLore(String loreLine) {
        this.lore = this.lore == null ? new ArrayList<>() : new ArrayList<>(this.lore);
        this.lore.add(loreLine);
        return this;
    }

    public ItemBuilder addEnchantment(Enchantment enchantment, int level) {
        this.enchantments = this.enchantments == null ? new HashMap<>() : new HashMap<>(this.enchantments);
        this.enchantments.put(enchantment, level);
        return this;
    }

    public ItemBuilder addItemFlag(ItemFlag flag) {
        this.itemFlags = this.itemFlags == null ? new ArrayList<>() : new ArrayList<>(this.itemFlags);
        this.itemFlags.add(flag);
        return this;
    }

    public ItemBuilder lore(String... lines) {
        this.lore = this.lore == null ? new ArrayList<>() : new ArrayList<>(this.lore);
        Collections.addAll(this.lore, lines);
        return this;
    }

    public ItemBuilder flags(ItemFlag... flags) {
        this.itemFlags = this.itemFlags == null ? new ArrayList<>() : new ArrayList<>(this.itemFlags);
        Collections.addAll(this.itemFlags, flags);
        return this;
    }

    public static ItemStack getItemFromSection(ConfigurationSection section) {
        ItemBuilder builder = new ItemBuilder();
        builder.material = Material.getMaterial(section.getString("material", "BARRIER").toUpperCase(Locale.ROOT));
        builder.amount = section.getInt("amount", 1);
        builder.displayName = ColorUtil.hexColor(section.getString("name", null));
        builder.lore = ColorUtil.getColoredList(section.getStringList("lore"));
        builder.unbreakable = section.getBoolean("unbreakable", false);
        builder.customModelData = section.getInt("custom-model-data", 0);
        builder.glow = section.getBoolean("glow", false);

        if (section.isConfigurationSection("enchantments")) {
            ConfigurationSection enchantSection = section.getConfigurationSection("enchantments");
            if (enchantSection != null) {
                for (String key : enchantSection.getKeys(false)) {
                    Enchantment enchantment = findEnchantment(key);
                    int level = enchantSection.getInt(key, 1);
                    if (enchantment != null) {
                        builder.addEnchantment(enchantment, level);
                    }
                }
            }
        }

        if (section.isList("item-flags")) {
            List<String> flags = section.getStringList("item-flags");
            for (String flagStr : flags) {
                try {
                    ItemFlag flag = ItemFlag.valueOf(flagStr.toUpperCase(Locale.ROOT));
                    builder.addItemFlag(flag);
                } catch (IllegalArgumentException e) {
                }
            }
        }

        return builder.build();
    }

    // getByName() only knows the old names (DAMAGE_ALL), the registry the current ones (sharpness)
    private static Enchantment findEnchantment(String name) {
        Enchantment enchantment = Enchantment.getByName(name.toUpperCase(Locale.ROOT));
        if (enchantment != null) {
            return enchantment;
        }

        NamespacedKey key = NamespacedKey.fromString(name.toLowerCase(Locale.ROOT));
        return key != null ? Registry.ENCHANTMENT.get(key) : null;
    }

}