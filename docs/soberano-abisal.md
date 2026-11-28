# Soberano Abisal V6 — Fabric 1.21.1

Model extracted from original Blockbench V6 (196 cubes, eight player bones), static atlas and exact 24-frame color strip. The PNG is stored in 21 binary chunks to avoid oversized uploads; the client decodes it and uploads one 512x512 frame at a time. Emissive mask derived from cyan energy pixels. No new library dependency. Inventory models temporarily reuse vanilla netherite icons.

Stats from the prior radioactive set (4/10/7/4 defense, 407/592/555/481 durability): 5/11/8/5 and 557/742/705/631. Diamond toughness, no knockback resistance. +16 max health only with all four pieces. Helmet has innate oxygen bonus +4 and finite 120 s reserve from full air (20 TPS), no water-breathing effect or drowning immunity. Boots give dolphin's grace and +15% movement speed underwater. Standard ArmorItem, enchantment slot tags, 15 enchantability, repair with abyssal scales. No automatic loot/crafting added.

Test on a copy of the server: equip/unequip, 120s underwater with x5 depletion mod, swim speed, enchant table/anvil, death/relog, armor stand/player render, glint, frames, and compatibility with rings. External mods that deal drowning damage directly may need an integration patch. Armor trims are not rendered by the custom renderer.
