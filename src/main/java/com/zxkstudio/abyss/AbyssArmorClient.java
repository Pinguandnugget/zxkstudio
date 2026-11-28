package com.zxkstudio.abyss;

import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.rendering.v1.ArmorRenderer;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.model.ModelPart;
import net.minecraft.client.render.*;
import net.minecraft.client.render.entity.model.BipedEntityModel;
import net.minecraft.client.render.item.ItemRenderer;
import net.minecraft.client.texture.NativeImage;
import net.minecraft.client.texture.NativeImageBackedTexture;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.LivingEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.util.Identifier;
import java.io.*;
import java.nio.charset.StandardCharsets;
import java.util.*;
import org.slf4j.LoggerFactory;

public final class AbyssArmorClient implements ClientModInitializer {
    @Override public void onInitializeClient(){
        ArmorRenderer.register(new Renderer(),AbyssArmor.HELMET,AbyssArmor.CHESTPLATE,AbyssArmor.LEGGINGS,AbyssArmor.BOOTS);
    }
    private static final class Renderer implements ArmorRenderer {
        private static final String ROOT="/assets/zxkstudio/abyss/";
        private static final int SIZE=512, FRAMES=24, PARTS=21;
        private final Map<String,float[][]> mesh;
        private NativeImage strip;
        private NativeImageBackedTexture animated,glow;
        private Identifier texture=Identifier.of("zxkstudio","textures/armor/soberano_abisal.png"), glowId;
        private boolean attempted;
        private int last=-1;
        Renderer(){
            try(var reader=new InputStreamReader(Objects.requireNonNull(getClass().getResourceAsStream(ROOT+"mesh.json")),StandardCharsets.UTF_8)){
                mesh=new Gson().fromJson(reader,new TypeToken<Map<String,float[][]>>(){}.getType());
            }catch(IOException e){throw new UncheckedIOException(e);}
        }
        private void frame(){
            if(!attempted){
                attempted=true;
                List<InputStream> streams=new ArrayList<>();
                try{
                    for(int i=0;i<PARTS;i++)streams.add(Objects.requireNonNull(getClass().getResourceAsStream(ROOT+"frames/part"+String.format(Locale.ROOT,"%02d",i)+".bin")));
                    try(var combined=new SequenceInputStream(Collections.enumeration(streams))){strip=NativeImage.read(combined);}
                    if(strip.getWidth()!=SIZE||strip.getHeight()!=SIZE*FRAMES)throw new IOException("Atlas animado V6 incorrecto");
                    animated=new NativeImageBackedTexture(SIZE,SIZE,true);
                    glow=new NativeImageBackedTexture(SIZE,SIZE,true);
                    var tm=MinecraftClient.getInstance().getTextureManager();
                    texture=tm.registerDynamicTexture("zxkstudio_abyss",animated);
                    glowId=tm.registerDynamicTexture("zxkstudio_abyss_glow",glow);
                }catch(Exception ex){
                    LoggerFactory.getLogger("zxkstudio").warn("No se pudo cargar animacion abisal V6; se usa textura estatica",ex);
                    if(strip!=null){strip.close();strip=null;}
                    for(InputStream s:streams)try{s.close();}catch(IOException ignored){}
                }
            }
            if(strip==null)return;
            int f=(int)((System.nanoTime()/100_000_000L)%FRAMES);
            if(f==last)return;last=f;
            NativeImage target=Objects.requireNonNull(animated.getImage()), mask=Objects.requireNonNull(glow.getImage());
            strip.copyRect(target,0,f*SIZE,0,0,SIZE,SIZE,false,false);
            for(int y=0;y<SIZE;y++)for(int x=0;x<SIZE;x++){
                int c=target.getColor(x,y),r=c&255,g=(c>>>8)&255,b=(c>>>16)&255;
                boolean energy=(y>=256&&y<384)||(y>=384&&x<384)||(y>=128&&y<256&&x>=384);
                mask.setColor(x,y,energy&&g>95&&b>110&&g>r*1.35&&b>r*1.35?c:0);
            }
            animated.upload();glow.upload();
        }
        @Override public void render(MatrixStack matrices,VertexConsumerProvider consumers,ItemStack stack,LivingEntity entity,EquipmentSlot slot,int light,BipedEntityModel<LivingEntity> model){
            frame();
            VertexConsumer vc=ItemRenderer.getArmorGlintConsumer(consumers,RenderLayer.getArmorCutoutNoCull(texture),stack.hasGlint());
            drawSlot(matrices,vc,model,slot,light);
            if(glowId!=null&&strip!=null){
                VertexConsumer em=consumers.getBuffer(RenderLayer.getEyes(glowId));
                drawSlot(matrices,em,model,slot,0xF000F0);
            }
        }
        private void drawSlot(MatrixStack ms,VertexConsumer vc,BipedEntityModel<LivingEntity> m,EquipmentSlot slot,int light){
            switch(slot){
                case HEAD -> draw(ms,vc,m.head,"armorHead",light);
                case CHEST -> {draw(ms,vc,m.body,"armorBody",light);draw(ms,vc,m.rightArm,"armorRightArm",light);draw(ms,vc,m.leftArm,"armorLeftArm",light);}
                case LEGS -> {draw(ms,vc,m.rightLeg,"armorRightLeg",light);draw(ms,vc,m.leftLeg,"armorLeftLeg",light);}
                case FEET -> {draw(ms,vc,m.rightLeg,"armorRightBoot",light);draw(ms,vc,m.leftLeg,"armorLeftBoot",light);}
                default -> {}
            }
        }
        private void draw(MatrixStack ms,VertexConsumer vc,ModelPart bone,String name,int light){
            ms.push();bone.rotate(ms);var entry=ms.peek();
            for(float[] q:mesh.get(name))for(int i=3;i<23;i+=5)
                vc.vertex(entry,q[i],q[i+1],q[i+2]).color(255,255,255,255).texture(q[i+3],q[i+4])
                    .overlay(OverlayTexture.DEFAULT_UV).light(light).normal(entry,q[0],q[1],q[2]);
            ms.pop();
        }
    }
}
