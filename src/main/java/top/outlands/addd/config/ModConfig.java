package top.outlands.addd.config;

import net.minecraftforge.common.config.Config;
import top.outlands.addd.Reference;

@Config(modid = Reference.MOD_ID)
public class ModConfig {

    @Config.Name("Item Dice Damage")
    @Config.Comment("""
        Format: registry_name[|conditions];[(type, dice_expr), ...]
          conditions (optional): comma-separated key=value pairs after |
          type: s=slashing, p=piercing, b=bludgeoning, ddd_*=other types
        Matrix format: @registry_name:classifier1=[v1,v2];classifier2=[...];spec1,spec2,...
          Row-major order: first classifier varies slowest (leftmost in key)""")
    public static String[] itemDiceDamage = new String[]{
            "minecraft:blaze_rod;[(ddd_fire, d4)]",
            "minecraft:nether_star;[(ddd_necrotic, d4-1), (ddd_force, d4-1)]",
            "minecraft:torch;[(ddd_fire, 1)]",
            "minecraft:redstone_torch;[(b, d4), (ddd_lightning, 1)]",
            "minecraft:arrow;[(p, d4)]",
            "minecraft:tipped_arrow;[(p, d4)]",
            "minecraft:spectral_arrow;[(p, d4)]",
            "minecraft:wooden_sword;[(s, d4-1), (b, d4-1)]",
            "minecraft:wooden_axe;[(s, d4), (b, d4-1)]",
            "minecraft:wooden_pickaxe;[(p, d4-1), (b, d4-1)]",
            "minecraft:wooden_shovel;[(b, d4)]",
            "minecraft:wooden_hoe;[(p, d4-1)]",
            "minecraft:stone_sword;[(s, d4), (b, d4-1)]",
            "minecraft:stone_axe;[(s, d6), (b, d4-1)]",
            "minecraft:stone_pickaxe;[(p, d4), (b, d4-1)]",
            "minecraft:stone_shovel;[(b, d6)]",
            "minecraft:stone_hoe;[(p, d4)]",
            "minecraft:iron_sword;[(s, d6), (p, d4-1)]",
            "minecraft:iron_axe;[(s, d6), (b, d4)]",
            "minecraft:iron_pickaxe;[(p, d6), (b, d4)]",
            "minecraft:iron_shovel;[(b, d6), (p, d4-1)]",
            "minecraft:iron_hoe;[(p, d6)]",
            "minecraft:golden_sword;[(s, 1d4)]",
            "minecraft:golden_axe;[(s, d4), (b, d4)]",
            "minecraft:golden_pickaxe;[(p, d4), (b, d4)]",
            "minecraft:golden_shovel;[(b, d4)]",
            "minecraft:golden_hoe;[(p, d4)]",
            "minecraft:diamond_sword;[(s, 1d8)]",
            "minecraft:diamond_axe;[(s, 1d8), (b, d6)]",
            "minecraft:diamond_pickaxe;[(p, 1d8)]",
            "minecraft:diamond_shovel;[(b, 1d8)]",
            "minecraft:diamond_hoe;[(p, 1d8)]",
    };

    @Config.Name("Entity Dice Damage")
    @Config.Comment("""
        Format: registry_name[|conditions];[(type, dice_expr), ...]
          conditions (optional): comma-separated key=value pairs after |
          type: s=slashing, p=piercing, b=bludgeoning, ddd_*=other types
        Matrix format: @registry_name:classifier1=[v1,v2];classifier2=[...];spec1,spec2,...
          Row-major order: first classifier varies slowest (leftmost in key)""")
    public static String[] entityDiceDamage = new String[]{
            "minecraft:zombie;[(b, 1d4)]",
            "minecraft:zombie_villager;[(b, 1d4)]",
            "minecraft:skeleton;[(p, 1d6)]",
            "minecraft:stray;[(p, 1d4), (ddd_cold, d4)]",
            "minecraft:spider;[(p, 1d4)]",
            "minecraft:cave_spider;[(p, 1d4), (ddd_poison, d2)]",
            "minecraft:silverfish;[(p, 1)]",
            "minecraft:endermite;[(p, 1d4)]",
            "minecraft:blaze;[(ddd_fire, 1d6)]",
            "minecraft:wither_skeleton;[(s, 1d8), (ddd_necrotic, d4)]",
            "minecraft:wolf;[(p, 1d4)]",
            "minecraft:polar_bear;[(b, 1d8), (s, 1d4)]",
            "minecraft:iron_golem;[(b, 7d3)]",
            "minecraft:enderman;[(b, 3d6)]",
            "minecraft:wither;[(ddd_necrotic, 3d6)]",
            "minecraft:ghast;[(ddd_fire, 2d6)]",
            "minecraft:magma_cube;[(b, 1d4), (ddd_fire, d2)]",
            "minecraft:vindication_illager;[(s, 2d6)]",
            "minecraft:evocation_illager;[(ddd_psychic, 2d6)]",
            "minecraft:vex;[(p, 1d6), (ddd_psychic, d4)]",
            "minecraft:shulker;[(ddd_psychic, d4)]",
            "minecraft:husk;[(b, 1d4)]",
            "@minecraft:slime:slime_size=[1,2,4];[(b,d2)],[(b,1d4)],[(b,1d6+1)]",
            "minecraft:slime;[(b, 1d4)]",
            "@minecraft:magma_cube:slime_size=[1,2,4];[(b,d4),(ddd_fire,d2)],[(b,1d6),(ddd_fire,d4)],[(b,1d8+1),(ddd_fire,d6)]",
    };
}
