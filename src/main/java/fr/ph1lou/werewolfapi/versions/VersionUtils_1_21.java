package fr.ph1lou.werewolfapi.versions;

import fr.ph1lou.werewolfapi.enums.PotionUtil;
import org.bukkit.Material;
import org.bukkit.attribute.Attribute;
import org.bukkit.attribute.AttributeInstance;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.PotionMeta;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionType;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.List;

public class VersionUtils_1_21 extends VersionUtils_1_16 {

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

    @Nullable
    private static PotionType resolvePotionType(@Nullable String baseName, boolean extended, boolean upgraded) {
        if (baseName == null || baseName.isEmpty()) {
            return null;
        }
        String candidate = upgraded ? "STRONG_" + baseName : extended ? "LONG_" + baseName : baseName;
        try {
            return PotionType.valueOf(candidate);
        } catch (IllegalArgumentException ignored) {
        }
        try {
            return PotionType.valueOf(baseName);
        } catch (IllegalArgumentException ignored) {
            return null;
        }
    }

    @Nullable
    private static AttributeInstance getAttribute(Player player, @Nullable Attribute attribute) {
        return attribute == null ? null : player.getAttribute(attribute);
    }
}
