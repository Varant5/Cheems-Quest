package com.cheemsquest.domain;

import com.cheemsquest.engine.hero.CharacterClass;
import com.cheemsquest.engine.item.EquipmentSlot;
import com.cheemsquest.engine.item.ItemEffect;
import com.cheemsquest.engine.item.Rarity;
import com.cheemsquest.persistence.GameCharacter;
import com.cheemsquest.persistence.Item;
import com.cheemsquest.persistence.Location;

import java.util.List;

public record ShopView(String location, KeeperView keeper, int gold, List<OfferView> offers) {

    public record KeeperView(String code, String name, String greeting) {

        static KeeperView of(Location location) {
            return location.shopkeeper()
                    .map(keeper -> new KeeperView(keeper.getCode(), keeper.getName(), keeper.getGreeting()))
                    .orElseGet(() -> new KeeperView("merchant", "Shopkeeper Doge",
                            "Welcome to " + location.getName() + "! Such deals. Very fresh. No refunds."));
        }
    }

    public record OfferView(
            String code,
            String name,
            String description,
            EquipmentSlot slot,
            Rarity rarity,
            CharacterClass requiredClass,
            BonusView bonus,
            ItemEffect effect,
            int effectPower,
            int price) {

        static OfferView from(Item item) {
            return new OfferView(item.getCode(), item.getName(), item.getDescription(), item.getSlot(),
                    item.getRarity(), item.getRequiredClass(), BonusView.of(item.bonus()), item.getEffect(),
                    item.getEffectPower(), item.buyPrice().orElseThrow());
        }
    }

    static ShopView from(GameCharacter character) {
        Location location = character.getLocation();
        List<OfferView> offers = location.getShopItems().stream().map(OfferView::from).toList();
        return new ShopView(location.getName(), KeeperView.of(location), character.getGold(), offers);
    }
}
