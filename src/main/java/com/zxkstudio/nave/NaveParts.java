package com.zxkstudio.nave;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.itemgroup.v1.ItemGroupEvents;
import net.minecraft.item.Item;
import net.minecraft.item.ItemGroups;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.util.Identifier;

public final class NaveParts implements ModInitializer {
    @Override
    public void onInitialize() {
        Item[] parts = {
            register("ala_izquierda_nave"),
            register("ala_derecha_nave"),
            register("cabina_nave"),
            register("propulsor_nave"),
            register("fuselaje_nave")
        };
        ItemGroupEvents.modifyEntriesEvent(ItemGroups.INGREDIENTS).register(entries -> {
            for (Item part : parts) entries.add(part);
        });
    }

    private static Item register(String name) {
        return Registry.register(Registries.ITEM, Identifier.of("zxkstudio", name),
                new Item(new Item.Settings().maxCount(1)));
    }
}
