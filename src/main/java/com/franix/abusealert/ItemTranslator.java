package com.franix.abusealert;

import org.bukkit.Material;
import java.util.HashMap;
import java.util.Map;

public class ItemTranslator {

    private static final Map<Material, String> translations = new HashMap<>();

    static {
        translations.put(Material.GOLDEN_APPLE, "золотых яблок");
        translations.put(Material.ENCHANTED_GOLDEN_APPLE, "зачарованных золотых яблок");
        translations.put(Material.EXPERIENCE_BOTTLE, "бутылок опыта");
        translations.put(Material.COOKED_BEEF, "жареной говядины");
        translations.put(Material.COBWEB, "паутины");
        translations.put(Material.WIND_CHARGE, "зарядов ветра");
        translations.put(Material.TNT_MINECART, "вагонеток с динамитом");
        translations.put(Material.SPLASH_POTION, "взрывных зелий");
        translations.put(Material.DIAMOND_CHESTPLATE, "предметов зачарованной алмазной брони");
        translations.put(Material.DIAMOND_LEGGINGS, "предметов зачарованной алмазной брони");
        translations.put(Material.DIAMOND_HELMET, "предметов зачарованной алмазной брони");
        translations.put(Material.DIAMOND_BOOTS, "предметов зачарованной алмазной брони");
        translations.put(Material.MACE, "булава");
        translations.put(Material.NETHERITE_SWORD, "незеритовый меч");
        translations.put(Material.NETHERITE_AXE, "незеритовый топор");
        translations.put(Material.NETHERITE_PICKAXE, "незеритовая кирка");
        translations.put(Material.NETHERITE_SHOVEL, "незеритовая лопата");
        translations.put(Material.NETHERITE_HOE, "незеритовая мотыга");
        translations.put(Material.NETHERITE_CHESTPLATE, "незеритовый нагрудник");
        translations.put(Material.NETHERITE_LEGGINGS, "незеритовые поножи");
        translations.put(Material.NETHERITE_HELMET, "незеритовый шлем");
        translations.put(Material.NETHERITE_BOOTS, "незеритовые ботинки");
    }

    public static String translate(Material material) {
        return translations.getOrDefault(material, material.name().toLowerCase().replace("_", " "));
    }
}
