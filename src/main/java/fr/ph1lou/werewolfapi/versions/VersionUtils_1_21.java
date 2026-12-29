package fr.ph1lou.werewolfapi.versions;

import fr.ph1lou.werewolfapi.enums.PotionUtil;
import org.bukkit.Bukkit;
import org.bukkit.GameRule;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.Registry;
import org.bukkit.World;
import org.bukkit.attribute.Attribute;
import org.bukkit.attribute.AttributeInstance;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.PotionMeta;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionType;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.List;
import java.util.regex.Pattern;

public class VersionUtils_1_21 extends VersionUtils_1_16 {

    private static final int DEFAULT_FIRE_SPREAD_RADIUS = 128;
    private static final Pattern VALID_KEY_PATTERN = Pattern.compile("^[a-z0-9/._-]+$");

    @Override
    public void addPlayerAbsorptionHealth(Player player, double health) {
        AttributeInstance attribute = getAttribute(player, AttributeResolver.maxAbsorption());
        if (attribute != null) {
            attribute.setBaseValue(Math.max(20, health));
        }
        player.setAbsorptionAmount(health);
    }

    @Override
    public void setPlayerMaxHealth(@NotNull Player player, double maxHealth) {
        AttributeInstance attribute = getAttribute(player, AttributeResolver.maxHealth());
        if (attribute == null) return;
        attribute.setBaseValue(maxHealth);
    }

    @Override
    public double getPlayerMaxHealth(@NotNull Player player) {
        AttributeInstance attribute = getAttribute(player, AttributeResolver.maxHealth());
        if (attribute == null) return 20;
        return attribute.getBaseValue();
    }

    @Override
    public ItemStack getPotionItem(short id) {
        byte data = (byte) id;
        byte data2 = (byte) (id >> 8);
        String baseName = PotionUtil.getPotion((byte) (data & 0b00011111));
        boolean extended = (data & 0b01000000) == 0b01000000;
        boolean upgraded = (data & 0b00100000) == 0b00100000;
        PotionType type = resolvePotionType(baseName, extended, upgraded);
        ItemStack item = new ItemStack((data2 & 0b01000000) == 0b01000000 ?
                Material.SPLASH_POTION :
                Material.POTION);
        PotionMeta potionMeta = (PotionMeta) item.getItemMeta();
        if (potionMeta != null && type != null) {
            potionMeta.setBasePotionType(type);
            item.setItemMeta(potionMeta);
        }
        return item;
    }

    @Override
    public Collection<PotionEffect> getPotionEffect(@NotNull ItemStack itemStack) {
        if (!(itemStack.getItemMeta() instanceof PotionMeta)) {
            return Collections.emptyList();
        }
        PotionMeta potionMeta = (PotionMeta) itemStack.getItemMeta();
        List<PotionEffect> effects = new ArrayList<>(potionMeta.getCustomEffects());
        PotionType baseType = potionMeta.getBasePotionType();
        if (baseType != null) {
            effects.addAll(baseType.getPotionEffects());
        }
        return effects;
    }

    @Override
    public <T> void setGameRuleValue(World world, String name, T value) {
        if (world == null || name == null || value == null) {
            return;
        }
        if (applyGameRule(world, name, value)) {
            return;
        }

        String mappedName = name;
        Object mappedValue = value;
        switch (name) {
            case "doFireTick":
                mappedName = "fire_spread_radius_around_player";
                if (value instanceof Boolean) {
                    mappedValue = (Boolean) value ? DEFAULT_FIRE_SPREAD_RADIUS : 0;
                }
                break;
            case "reducedDebugInfo":
                mappedName = "reduced_debug_info";
                break;
            case "naturalRegeneration":
                mappedName = "natural_health_regeneration";
                break;
            case "keepInventory":
                mappedName = "keep_inventory";
                break;
            case "announceAdvancements":
                mappedName = "show_advancement_messages";
                break;
            default:
                break;
        }
        if (!mappedName.equals(name) && applyGameRule(world, mappedName, mappedValue)) {
            return;
        }
        Bukkit.getLogger().warning("[WereWolfAPI] Unable to set gamerule " + name);
    }

    @SuppressWarnings("unchecked")
    private static boolean applyGameRule(World world, String name, Object value) {
        try {
            GameRule<Object> gameRule = (GameRule<Object>) GameRule.getByName(name);
            if (gameRule != null) {
                world.setGameRule(gameRule, value);
                return true;
            }
        } catch (IllegalArgumentException ignored) {
        }
        if (!VALID_KEY_PATTERN.matcher(name).matches()) {
            return false;
        }
        GameRule<Object> registryRule = resolveRegistryGameRule(name);
        if (registryRule == null) {
            return false;
        }
        try {
            world.setGameRule(registryRule, value);
            return true;
        } catch (IllegalArgumentException ignored) {
            return false;
        }
    }

    @SuppressWarnings("unchecked")
    private static GameRule<Object> resolveRegistryGameRule(String name) {
        try {
            Field field = Registry.class.getField("GAME_RULE");
            Object registry = field.get(null);
            if (!(registry instanceof Registry)) {
                return null;
            }
            Object rule = ((Registry<?>) registry).get(NamespacedKey.minecraft(name));
            if (rule instanceof GameRule) {
                return (GameRule<Object>) rule;
            }
        } catch (ReflectiveOperationException | IllegalArgumentException ignored) {
        }
        try {
            Method method = GameRule.class.getMethod("getByName", String.class);
            Object rule = method.invoke(null, name);
            if (rule instanceof GameRule) {
                return (GameRule<Object>) rule;
            }
        } catch (ReflectiveOperationException ignored) {
        }
        return null;
    }

    @Nullable
    private static PotionType resolvePotionType(@Nullable String baseName, boolean extended, boolean upgraded) {
        if (baseName == null || baseName.isEmpty()) {
            return null;
        }
        String modernName = modernPotionName(baseName);
        if (modernName == null) {
            return PotionType.WATER;
        }
        String candidate = upgraded ? "STRONG_" + modernName : extended ? "LONG_" + modernName : modernName;
        try {
            return PotionType.valueOf(candidate);
        } catch (IllegalArgumentException ignored) {
        }
        try {
            return PotionType.valueOf(modernName);
        } catch (IllegalArgumentException ignored) {
        }
        PotionType registryType = resolveRegistryPotionType(candidate);
        if (registryType != null) {
            return registryType;
        }
        return resolveRegistryPotionType(modernName);
    }

    @Nullable
    private static PotionType resolveRegistryPotionType(String name) {
        try {
            Field field = Registry.class.getField("POTION");
            Object registry = field.get(null);
            if (!(registry instanceof Registry)) {
                return null;
            }
            Object type = ((Registry<?>) registry).get(NamespacedKey.minecraft(name.toLowerCase(java.util.Locale.ROOT)));
            if (type instanceof PotionType) {
                return (PotionType) type;
            }
        } catch (ReflectiveOperationException | IllegalArgumentException ignored) {
        }
        return null;
    }

    @Nullable
    private static String modernPotionName(String baseName) {
        switch (baseName) {
            case "REGEN":
                return "REGENERATION";
            case "SPEED":
                return "SWIFTNESS";
            case "JUMP":
                return "LEAPING";
            case "INSTANT_HEAL":
                return "HEALING";
            case "INSTANT_DAMAGE":
                return "HARMING";
            case "UNCRAFTABLE":
                return null;
            default:
                return baseName;
        }
    }

    @Nullable
    private static AttributeInstance getAttribute(Player player, @Nullable Attribute attribute) {
        return attribute == null ? null : player.getAttribute(attribute);
    }
}
