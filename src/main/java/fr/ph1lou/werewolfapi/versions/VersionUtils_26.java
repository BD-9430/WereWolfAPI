package fr.ph1lou.werewolfapi.versions;

import org.bukkit.GameRule;
import org.bukkit.NamespacedKey;
import org.bukkit.Registry;
import org.bukkit.World;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.regex.Pattern;

public class VersionUtils_26 extends VersionUtils_1_21 {

    private static final Pattern VALID_KEY_PATTERN = Pattern.compile("^[a-z0-9/._-]+$");
    private static final Method GET_BY_NAME_METHOD = resolveGetByNameMethod();
    private static final Registry<?> GAME_RULE_REGISTRY = resolveGameRuleRegistry();

    @Override
    public <T> void setGameRuleValue(World world, String name, T value) {
        if (name == null || value == null) {
            return;
        }
        String targetName = name;
        Object targetValue = value;

        switch (name) {
            case "doFireTick":
                targetName = "fire_spread_radius_around_player";
                if (value instanceof Boolean) {
                    targetValue = (Boolean) value ? 128 : 0;
                }
                break;
            case "reducedDebugInfo":
                targetName = "reduced_debug_info";
                break;
            case "naturalRegeneration":
                targetName = "natural_health_regeneration";
                break;
            case "keepInventory":
                targetName = "keep_inventory";
                break;
            case "announceAdvancements":
                targetName = "show_advancement_messages";
                break;
            default:
                break;
        }

        GameRule<Object> gameRule = resolveGameRule(targetName);
        if (gameRule != null) {
            world.setGameRule(gameRule, targetValue);
            return;
        }
        GameRule<Object> fallbackRule = resolveGameRule(name);
        if (fallbackRule != null) {
            world.setGameRule(fallbackRule, value);
        }
    }

    @SuppressWarnings("unchecked")
    private static GameRule<Object> resolveGameRule(String name) {
        if (GET_BY_NAME_METHOD != null) {
            try {
                Object rule = GET_BY_NAME_METHOD.invoke(null, name);
                if (rule instanceof GameRule) {
                    return (GameRule<Object>) rule;
                }
            } catch (ReflectiveOperationException ignored) {
            }
        }
        if (GAME_RULE_REGISTRY != null && VALID_KEY_PATTERN.matcher(name).matches()) {
            try {
                Object rule = GAME_RULE_REGISTRY.get(NamespacedKey.minecraft(name));
                if (rule instanceof GameRule) {
                    return (GameRule<Object>) rule;
                }
            } catch (IllegalArgumentException ignored) {
            }
        }
        return null;
    }

    private static Method resolveGetByNameMethod() {
        try {
            return GameRule.class.getMethod("getByName", String.class);
        } catch (NoSuchMethodException ignored) {
            return null;
        }
    }

    private static Registry<?> resolveGameRuleRegistry() {
        try {
            Field field = Registry.class.getField("GAME_RULE");
            Object registry = field.get(null);
            if (registry instanceof Registry) {
                return (Registry<?>) registry;
            }
        } catch (ReflectiveOperationException ignored) {
        }
        return null;
    }
}
