package com.zxkstudio.abyss;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.itemgroup.v1.ItemGroupEvents;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import net.minecraft.component.DataComponentTypes;
import net.minecraft.component.type.LoreComponent;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.attribute.*;
import net.minecraft.entity.effect.*;
import net.minecraft.item.*;
import net.minecraft.recipe.Ingredient;
import net.minecraft.registry.*;
import net.minecraft.registry.entry.RegistryEntry;
import net.minecraft.registry.tag.FluidTags;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.sound.SoundEvents;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;
import net.minecraft.util.Identifier;
import net.minecraft.util.Rarity;
import java.util.*;

public final class AbyssArmor implements ModInitializer {
    public static Item HELMET, CHESTPLATE, LEGGINGS, BOOTS;
    private record Air(int value,int phase){}
    private static final Map<UUID,Air> AIR = new HashMap<>();
    private static Identifier id(String path){return Identifier.of("zxkstudio",path);}
    @Override public void onInitialize(){
        var material=Registry.registerReference(Registries.ARMOR_MATERIAL,
            RegistryKey.of(RegistryKeys.ARMOR_MATERIAL,id("soberano_abisal")),
            new ArmorMaterial(Map.of(ArmorItem.Type.HELMET,5, ArmorItem.Type.CHESTPLATE,11,
                ArmorItem.Type.LEGGINGS,8,ArmorItem.Type.BOOTS,5,ArmorItem.Type.BODY,0),
                15,SoundEvents.ITEM_ARMOR_EQUIP_NETHERITE,
                ()->Ingredient.ofItems(Registries.ITEM.get(id("escama_abisal"))),
                List.of(new ArmorMaterial.Layer(id("soberano_abisal"))),2f,0f));
        HELMET=piece(material,ArmorItem.Type.HELMET,"casco",557,"Casco del Soberano Abisal","Respiración IV integrada · reserva de oxígeno de aprox. 2 min");
        CHESTPLATE=piece(material,ArmorItem.Type.CHESTPLATE,"pechera",742,"Pechera del Soberano Abisal","Corazón del abismo");
        LEGGINGS=piece(material,ArmorItem.Type.LEGGINGS,"grebas",705,"Grebas del Soberano Abisal","Escamas del Leviathan");
        BOOTS=piece(material,ArmorItem.Type.BOOTS,"botas",631,"Botas del Soberano Abisal","Gracia del delfín y +15% movilidad sumergido");
        ItemGroupEvents.modifyEntriesEvent(ItemGroups.COMBAT).register(e->{e.add(HELMET);e.add(CHESTPLATE);e.add(LEGGINGS);e.add(BOOTS);});
        ServerTickEvents.END_SERVER_TICK.register(s->{for(var p:s.getPlayerManager().getPlayerList())tick(p);});
        ServerPlayConnectionEvents.DISCONNECT.register((h,s)->AIR.remove(h.getPlayer().getUuid()));
    }
    private static Item piece(RegistryEntry<ArmorMaterial> m,ArmorItem.Type t,String path,int durability,String name,String perk){
        return Registry.register(Registries.ITEM,id("soberano_abisal_"+path),
          new ArmorItem(m,t,new Item.Settings().maxDamage(durability).rarity(Rarity.EPIC)
            .component(DataComponentTypes.ITEM_NAME,Text.literal(name).formatted(Formatting.AQUA))
            .component(DataComponentTypes.LORE,new LoreComponent(List.of(
                Text.literal(perk).formatted(Formatting.AQUA),
                Text.literal("Conjunto completo: +8 corazones máximos").formatted(Formatting.GRAY))))));
    }
    private static void modifier(ServerPlayerEntity p,RegistryEntry<EntityAttribute> a,String key,double value,EntityAttributeModifier.Operation op){
        var inst=p.getAttributeInstance(a);if(inst==null)return;
        var ident=id("abyss/"+key);var old=inst.getModifier(ident);
        if(old!=null&&Double.compare(old.value(),value)==0)return;
        if(old!=null)inst.removeModifier(ident);
        if(value!=0)inst.addTemporaryModifier(new EntityAttributeModifier(ident,value,op));
    }
    private static void tick(ServerPlayerEntity p){
        boolean active=p.isAlive()&&!p.isSpectator();
        boolean helmet=active&&p.getEquippedStack(EquipmentSlot.HEAD).isOf(HELMET);
        boolean boots=active&&p.getEquippedStack(EquipmentSlot.FEET).isOf(BOOTS);
        boolean full=helmet&&boots&&p.getEquippedStack(EquipmentSlot.CHEST).isOf(CHESTPLATE)&&p.getEquippedStack(EquipmentSlot.LEGS).isOf(LEGGINGS);
        boolean submerged=p.isSubmergedIn(FluidTags.WATER);
        var add=EntityAttributeModifier.Operation.ADD_VALUE;
        modifier(p,EntityAttributes.GENERIC_MAX_HEALTH,"health",full?16:0,add);
        if(p.getHealth()>p.getMaxHealth())p.setHealth(p.getMaxHealth());
        modifier(p,EntityAttributes.GENERIC_OXYGEN_BONUS,"respiration",helmet?4:0,add);
        modifier(p,EntityAttributes.GENERIC_MOVEMENT_SPEED,"swim",boots&&submerged?.15:0,EntityAttributeModifier.Operation.ADD_MULTIPLIED_TOTAL);
        if(boots&&submerged&&p.age%4==0)
            p.addStatusEffect(new StatusEffectInstance(StatusEffects.DOLPHINS_GRACE,12,0,false,false,true));
        // Finite air. Normalize loss to one air unit per eight ticks (300*8/20 = 120s),
        // including packs that consume five units per tick. Do not fill on equip or cancel drowning.
        UUID uid=p.getUuid();
        if(!helmet||!submerged||p.isCreative()||p.hasStatusEffect(StatusEffects.WATER_BREATHING)){AIR.remove(uid);return;}
        int now=p.getAir();Air previous=AIR.get(uid);
        if(previous==null){AIR.put(uid,new Air(now,0));return;}
        if(now>previous.value()&&previous.value()>0){AIR.put(uid,new Air(now,previous.phase()));return;}
        if(previous.value()<=0){AIR.put(uid,new Air(now,0));return;}
        int phase=(previous.phase()+1)%8;
        int target=Math.max(0,previous.value()-(phase==0?1:0));
        p.setAir(Math.min(p.getMaxAir(),target));
        AIR.put(uid,new Air(p.getAir(),phase));
    }
}
