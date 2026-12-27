package dev.zeyn.souls;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.Item;

import java.util.LinkedHashMap;
import java.util.Map;

public final class ShopCatalog {
    public enum Category { ORES, BLOCKS, ITEMS }

    /** quantity = items per purchase; price = Soul per purchase. */
    public record Entry(String id, Category category, int quantity, int price) {
        public Item item() {
            return BuiltInRegistries.ITEM.getOptional(Identifier.fromNamespaceAndPath("minecraft", id)).orElse(null);
        }
    }

    public static final Map<String, Entry> ENTRIES = new LinkedHashMap<>();

    private static final String[] COLORS = {"white", "orange", "magenta", "light_blue", "yellow", "lime",
            "pink", "gray", "light_gray", "cyan", "purple", "blue", "brown", "green", "red", "black"};

    private static void add(Category category, String id, int quantity, int price) {
        if (ENTRIES.put(id, new Entry(id, category, quantity, price)) != null) {
            throw new IllegalStateException("Duplicate shop entry " + id);
        }
    }

    /** "id price id price ..." */
    private static void blocks(String list) {
        String[] p = list.trim().split("\\s+");
        for (int i = 0; i < p.length; i += 2) add(Category.BLOCKS, p[i], 64, Integer.parseInt(p[i + 1]));
    }

    /** "id quantity price ..." */
    private static void items(String list) {
        String[] p = list.trim().split("\\s+");
        for (int i = 0; i < p.length; i += 3) {
            add(Category.ITEMS, p[i], Integer.parseInt(p[i + 1]), Integer.parseInt(p[i + 2]));
        }
    }

    static {
        add(Category.ORES, "raw_iron", 1, 2);
        add(Category.ORES, "iron_ingot", 1, 3);
        add(Category.ORES, "raw_gold", 1, 3);
        add(Category.ORES, "gold_ingot", 1, 4);
        add(Category.ORES, "diamond", 1, 15);
        add(Category.ORES, "redstone", 1, 1);

        // Stone and deepslate
        blocks("""
            cobblestone 3 stone 4 smooth_stone 5 mossy_cobblestone 7 stone_bricks 5
            cracked_stone_bricks 6 mossy_stone_bricks 8 granite 4 polished_granite 5 diorite 4
            polished_diorite 5 andesite 4 polished_andesite 5 deepslate 6 cobbled_deepslate 5
            polished_deepslate 7 deepslate_bricks 8 deepslate_tiles 9 tuff 4 calcite 7 dripstone_block 6
            """);
        // Decorative
        blocks("""
            bricks 8 mud_bricks 8 quartz_block 18 quartz_pillar 18 sandstone 5 smooth_sandstone 7
            red_sandstone 8 prismarine 14 prismarine_bricks 18 dark_prismarine 20 terracotta 7
            white_terracotta 8 glass 5 glass_pane 4
            """);
        for (String c : COLORS) add(Category.BLOCKS, c + "_concrete", 64, 9);
        for (String c : COLORS) add(Category.BLOCKS, c + "_wool", 64, 7);
        for (String c : COLORS) add(Category.BLOCKS, c + "_carpet", 64, 4);
        for (String c : COLORS) add(Category.BLOCKS, c + "_glazed_terracotta", 64, 12);
        // Nether
        blocks("""
            netherrack 2 nether_bricks 12 red_nether_bricks 16 blackstone 8 polished_blackstone 10
            polished_blackstone_bricks 13 basalt 8 smooth_basalt 10 soul_sand 8 soul_soil 9
            magma_block 12 glowstone 15
            """);
        // Other
        blocks("""
            sand 3 red_sand 5 gravel 3 clay 8 mud 5 packed_mud 8 snow_block 4 ice 8 packed_ice 14
            blue_ice 28 obsidian 30 end_stone 14 end_stone_bricks 18 amethyst_block 22
            """);

        // Survival and utility
        items("""
            torch 32 2 lantern 8 3 campfire 4 3 furnace 4 2 blast_furnace 1 3 smoker 1 3
            crafting_table 2 1 chest 4 2 barrel 4 2 anvil 1 12 enchanting_table 1 15
            ender_chest 1 20 shulker_box 1 25
            """);
        // Tools and equipment
        items("""
            iron_pickaxe 1 5 iron_axe 1 5 iron_shovel 1 3 iron_sword 1 5 shield 1 5 bow 1 5
            crossbow 1 7 fishing_rod 1 3 flint_and_steel 1 3 shears 1 3 compass 1 4 clock 1 4
            """);
        // Food
        items("""
            bread 16 3 cooked_beef 16 5 cooked_porkchop 16 5 cooked_chicken 16 4 cooked_mutton 16 4
            baked_potato 16 3 golden_carrot 8 6 apple 16 3
            """);
        // Miscellaneous and redstone
        items("""
            arrow 32 3 bucket 1 3 water_bucket 1 4 lava_bucket 1 5 name_tag 1 8 lead 2 3 saddle 1 8
            minecart 1 4 rail 32 4 powered_rail 16 6 hopper 2 5 observer 2 5 piston 4 5
            sticky_piston 2 5 dispenser 2 4 dropper 2 3 repeater 4 3 comparator 2 3 lever 8 2
            stone_button 8 2
            """);
    }
}
