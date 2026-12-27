package dev.zeyn.souls;

import com.mojang.serialization.Codec;
import net.fabricmc.fabric.api.attachment.v1.AttachmentRegistry;
import net.fabricmc.fabric.api.attachment.v1.AttachmentType;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.entity.boss.enderdragon.EnderDragon;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.levelgen.Heightmap;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public final class DropRules {
    static final int CAVE_CHANCE = 5;
    /** Blocks below the surface before a natural spawn counts as "in a cave". */
    static final int CAVE_DEPTH = 5;

    static final Map<String, Integer> CHANCES = new HashMap<>();

    private static void put(int chance, String... ids) {
        for (String id : ids) CHANCES.put(id, chance);
    }

    static {
        // Common Overworld hostiles
        put(2, "zombie", "zombie_villager", "husk", "drowned", "skeleton", "stray", "parched",
                "spider", "creeper", "slime", "silverfish", "pillager", "frostbite",
                "zombie_nautilus", "giant");
        // Strong Overworld hostiles
        put(5, "cave_spider", "witch", "enderman", "vindicator", "guardian", "phantom", "bogged");
        // Rare or dangerous
        put(8, "breeze", "vex", "creaking", "illusioner");
        // Nether
        put(8, "zombified_piglin", "piglin", "magma_cube", "blaze");
        put(10, "wither_skeleton", "hoglin", "zoglin", "ghast", "piglin_brute");
        // End (endermite is 10% only in the End, see baseChance)
        put(10, "shulker");
        put(2, "endermite");
        // Minibosses
        put(15, "elder_guardian", "warden", "evoker", "ravager");
        // Bosses
        put(100, "wither", "ender_dragon");
        // Never
        put(0, "villager", "wandering_trader", "iron_golem", "snow_golem", "copper_golem",
                "skeleton_horse", "zombie_horse", "camel_husk", "sulfur_cube");
    }

    private static final AttachmentType<Boolean> CAVE = AttachmentRegistry.<Boolean>create(
            ZeynSouls.id("cave_spawn"), b -> b.persistent(Codec.BOOL).copyOnDeath());
    private static final AttachmentType<Boolean> REWARDED = AttachmentRegistry.<Boolean>create(
            ZeynSouls.id("rewarded"), b -> b.persistent(Codec.BOOL));
    private static final AttachmentType<String> LAST_HITTER = AttachmentRegistry.<String>create(
            ZeynSouls.id("last_hitter"), b -> b.persistent(Codec.STRING));

    /** Forces class loading so the attachment types register during mod init. */
    static void init() {}

    /** Called from the finalizeSpawn mixin. Only true natural spawns are ever tagged. */
    public static void tagSpawn(Mob mob, ServerLevelAccessor level, EntitySpawnReason reason) {
        if (reason != EntitySpawnReason.NATURAL) return;
        // Apply the cave rule in every dimension; the rule is about natural cave
        // spawns, not specifically Overworld spawns.
        BlockPos pos = mob.blockPosition();
        // The lower of the two ignores both leaf canopies and open water.
        int surface = Math.min(
                level.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, pos.getX(), pos.getZ()),
                level.getHeight(Heightmap.Types.OCEAN_FLOOR, pos.getX(), pos.getZ()));
        if (pos.getY() < surface - CAVE_DEPTH) mob.setAttached(CAVE, true);
    }

    static int baseChance(String id, boolean monster, boolean nether, boolean end) {
        int chance = CHANCES.getOrDefault(id, monster ? 2 : 0);
        if (chance == 0) return 0;
        if (end) return Math.max(chance, 10);
        if (nether) return Math.max(chance, 8);
        return chance;
    }

    /** Cave spawns override ordinary chances, including zero-chance mobs, but not guaranteed bosses. */
    static int applyCaveOverride(int chance, boolean caveSpawn) {
        return caveSpawn && chance < 100 ? CAVE_CHANCE : chance;
    }

    static void onDeath(LivingEntity entity, DamageSource source) {
        if (!(entity instanceof Mob mob) || entity instanceof EnderDragon) return;
        if (!(mob.level() instanceof ServerLevel level)) return;
        ServerPlayer player = null;
        if (source.getEntity() instanceof ServerPlayer direct) player = direct;
        else if (mob.getKillCredit() instanceof ServerPlayer credited) player = credited;
        if (player == null || mob.getAttachedOrElse(REWARDED, false)) return;
        mob.setAttached(REWARDED, true);

        String id = BuiltInRegistries.ENTITY_TYPE.getKey(mob.getType()).getPath();
        int chance = baseChance(id, mob.getType().getCategory() == MobCategory.MONSTER,
                level.dimension() == Level.NETHER, level.dimension() == Level.END);
        // Cave rule overrides the category chance (never the guaranteed bosses).
        chance = applyCaveOverride(chance, mob.getAttachedOrElse(CAVE, false));
        if (level.getRandom().nextInt(100) < chance) SoulBank.award(player);
    }

    static void trackDragonHit(LivingEntity entity, DamageSource source) {
        if (entity instanceof EnderDragon && source.getEntity() instanceof ServerPlayer player) {
            entity.setAttached(LAST_HITTER, player.getUUID().toString());
        }
    }

    /** The dragon never goes through die(), so a mixin on tickDeath calls this. */
    public static void onDragonDeath(EnderDragon dragon) {
        if (!(dragon.level() instanceof ServerLevel level) || dragon.getAttachedOrElse(REWARDED, false)) return;
        dragon.setAttached(REWARDED, true);
        String uuid = dragon.getAttachedOrElse(LAST_HITTER, "");
        if (uuid.isEmpty()) return;
        ServerPlayer player = level.getServer().getPlayerList().getPlayer(UUID.fromString(uuid));
        if (player != null) SoulBank.award(player);
    }
}
