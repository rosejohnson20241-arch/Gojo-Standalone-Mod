package com.rose.gojo.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.rose.gojo.GojoMod;
import com.mojang.math.Axis;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RenderLevelStageEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import org.joml.Matrix3f;
import org.joml.Matrix4f;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

@Mod.EventBusSubscriber(modid = GojoMod.MOD_ID, value = Dist.CLIENT)
public final class GojoVfx {
    private static final List<Effect> EFFECTS = new ArrayList<>();

    private static final class Effect {
        final String type;
        final Vec3 position;
        final Vec3 direction;
        int age;
        Effect(String type, Vec3 position, Vec3 direction) {
            this.type = type; this.position = position; this.direction = direction;
        }
    }

    private GojoVfx() {}

    public static void add(String type, Vec3 position, Vec3 direction) {
        if (EFFECTS.size() > 48) EFFECTS.remove(0);
        EFFECTS.add(new Effect(type, position, direction.normalize()));
    }

    @SubscribeEvent
    public static void tick(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.END) return;
        Iterator<Effect> iterator = EFFECTS.iterator();
        while (iterator.hasNext()) {
            Effect effect = iterator.next();
            effect.age++;
            if (effect.age > lifetime(effect.type)) iterator.remove();
        }
    }

    private static int lifetime(String type) {
        return switch (type) {
            case "domain" -> 90;
            case "purple" -> 42;
            case "purple_charge" -> 40;
            case "blue", "red" -> 32;
            default -> 18;
        };
    }

    @SubscribeEvent
    public static void render(RenderLevelStageEvent event) {
        if (event.getStage() != RenderLevelStageEvent.Stage.AFTER_PARTICLES) return;
        Minecraft mc = Minecraft.getInstance();
        if (mc.level == null || (EFFECTS.isEmpty() && (mc.player == null || !GojoClientState.infinity()))) return;
        Vec3 camera = event.getCamera().getPosition();
        PoseStack pose = event.getPoseStack();
        pose.pushPose();
        pose.translate(-camera.x, -camera.y, -camera.z);
        Matrix4f matrix = pose.last().pose();
        Matrix3f normal = pose.last().normal();
        VertexConsumer lines = mc.renderBuffers().bufferSource().getBuffer(RenderType.lines());
        for (Effect effect : EFFECTS) draw(effect, lines, matrix, normal);
        if (mc.player != null && GojoClientState.infinity()) {
            Vec3 p = mc.player.position().add(0, 0.05, 0);
            draw(new Effect("infinity", p, Vec3.ZERO), lines, matrix, normal);
        }
        mc.renderBuffers().bufferSource().endBatch(RenderType.lines());
        pose.popPose();
    }

    private static void draw(Effect e, VertexConsumer out, Matrix4f m, Matrix3f n) {
        float t = e.age;
        double pulse = 1.0 + Math.sin(t * 0.32) * 0.12;
        switch (e.type) {
            case "infinity" -> {
                ring(out,m,n,e.position,1.05*pulse,0.25,0.65,0.95,0.95f);
                ring(out,m,n,e.position.add(0,0.8,0),0.78*pulse,0.25,0.65,0.95,0.7f);
                ring(out,m,n,e.position.add(0,1.6,0),0.42*pulse,0.35,0.8,1.0,0.7f);
            }
            case "blue" -> {
                // A conspicuous, expanding Limitless core with layered orbital arcs.
                double charge = Math.min(1.0, t / 7.0);
                double radius = 0.65 + charge * 1.65 + Math.sin(t * 0.55) * 0.10;
                Vec3 center=e.position.add(e.direction.scale(2.8)).add(0,1.15,0);
                sphere(out,m,n,center,radius,0.02,0.28,1.0,1.0f);
                ring(out,m,n,center,radius*1.22,0.05,0.55,1.0,1.0f);
                ringTilt(out,m,n,center,radius*1.08,t*0.24,0.12,0.78,1.0,1.0f);
                ringTilt(out,m,n,center,radius*0.92,-t*0.31,0.02,0.30,1.0,1.0f);
                ringTilt(out,m,n,center,radius*0.70,t*0.18+1.4,0.32,0.9,1.0,0.95f);
                spiral(out,m,n,center,radius*1.28,t,0.08,0.58,1.0,1.0f);
                burst(out,m,n,center,radius*1.55,t,0.05,0.48,1.0,28,1.0f);
                debris(out,m,n,center,t,0.12,0.62,1.0,32,0.45);
            }
            case "red" -> {
                // Reversal: Red detonates outward as a hot core and expanding pressure rings.
                Vec3 center=e.position.add(e.direction.scale(3.0)).add(0,1.05,0);
                double radius=0.75+Math.min(1.0,t/5.0)*2.35;
                sphere(out,m,n,center,radius*0.58,1.0,0.035,0.015,1.0f);
                ring(out,m,n,center,radius,1.0,0.08,0.025,1.0f);
                ringTilt(out,m,n,center,radius*0.88,t*0.23,1.0,0.25,0.04,1.0f);
                ringTilt(out,m,n,center,radius*0.66,-t*0.19,1.0,0.48,0.12,0.95f);
                ring(out,m,n,center.add(e.direction.scale(0.2)),radius*1.22,1.0,0.36,0.12,0.95f);
                spokes(out,m,n,center,radius*1.35,1.0,0.12,0.035);
                burst(out,m,n,center,radius*1.8,t,1.0,0.20,0.055,36,1.0f);
                debris(out,m,n,center,t,1.0,0.18,0.06,42,0.9);
            }
            case "purple_charge" -> {
                Vec3 center=e.position.add(0,1.1,0);
                double radius=0.5+Math.min(1.0,t/30.0)*1.1;
                ring(out,m,n,center,radius,0.7,0.25,1.0,1.0f);
                ringTilt(out,m,n,center,radius*0.85,t*0.19,0.35,0.2,0.95,0.95f);
                ringTilt(out,m,n,center,radius*0.65,-t*0.14,0.9,0.8,1.0,0.95f);
                sphere(out,m,n,center,radius*0.42,0.5,0.15,0.95,0.7f);
            }
            case "purple" -> {
                Vec3 start=e.position.add(0,1.0,0);
                Vec3 end=start.add(e.direction.scale(32));
                line(out,m,n,start,end,0.55,0.25,1.0,1.0f);
                line(out,m,n,start.add(0.18,0,0),end.add(0.18,0,0),0.9,0.7,1.0,0.85f);
                line(out,m,n,start.add(-0.18,0,0),end.add(-0.18,0,0),0.45,0.2,1.0,0.85f);
                ring(out,m,n,start.add(e.direction.scale(Math.min(26,t*0.7))),0.9,0.75,0.35,1.0,1.0f);
                debris(out,m,n,start.add(e.direction.scale(Math.min(24,t*0.65))),t,0.72,0.48,1.0,26,1.15);
            }
            case "domain" -> {
                double radius=2.0+Math.min(1.0,t/24.0)*10.0;
                Vec3 center=e.position.add(0,1.0,0);
                sphere(out,m,n,center,radius,0.2,0.05,0.38,0.85f);
                ring(out,m,n,center,radius,0.4,0.08,0.65,0.95f);
                ringTilt(out,m,n,center,radius*0.72,t*0.035,0.65,0.35,1.0,0.7f);
                debris(out,m,n,center,t,0.7,0.25,1.0,20,0.75);
            }
            case "dash", "step" -> {
                Vec3 start=e.position.add(0,0.8,0);
                Vec3 end=start.add(e.direction.scale(e.type.equals("dash")?6:4));
                for(int i=0;i<4;i++){
                    double offset=(i-1.5)*0.18;
                    line(out,m,n,start.add(0,offset,0),end.add(0,offset,0),0.35,0.75,1.0,0.75f);
                }
                ring(out,m,n,start,0.55,0.35,0.75,1.0,0.8f);
            }
            case "airhang" -> {
                Vec3 center=e.position.add(0,1.0,0);
                ring(out,m,n,center,1.1,0.35,0.8,1.0,0.9f);
                ringTilt(out,m,n,center,0.8,t*0.07,0.65,0.85,1.0,0.8f);
            }
        }
    }

    private static void vertex(VertexConsumer out, Matrix4f m, Matrix3f n, Vec3 p,
                               double r,double g,double b,float a) {
        out.vertex(m,(float)p.x,(float)p.y,(float)p.z).color((float)r,(float)g,(float)b,a)
                .normal(n,0,1,0).endVertex();
    }

    private static void line(VertexConsumer out,Matrix4f m,Matrix3f n,Vec3 a,Vec3 b,
                             double r,double g,double bl,float alpha) {
        vertex(out,m,n,a,r,g,bl,alpha); vertex(out,m,n,b,r,g,bl,alpha);
    }

    private static void ring(VertexConsumer out,Matrix4f m,Matrix3f n,Vec3 c,double radius,
                             double r,double g,double b,float alpha) {
        for(int i=0;i<48;i++){
            double a=i*Math.PI*2/48, z=(i+1)*Math.PI*2/48;
            line(out,m,n,c.add(Math.cos(a)*radius,0,Math.sin(a)*radius),
                    c.add(Math.cos(z)*radius,0,Math.sin(z)*radius),r,g,b,alpha);
        }
    }

    private static void ringTilt(VertexConsumer out,Matrix4f m,Matrix3f n,Vec3 c,double radius,
                                 double angle,double r,double g,double b,float alpha) {
        Vec3 axis=new Vec3(Math.cos(angle),0.35,Math.sin(angle)).normalize();
        Vec3 side=new Vec3(-axis.z,0,axis.x).normalize();
        for(int i=0;i<48;i++){
            double a=i*Math.PI*2/48,z=(i+1)*Math.PI*2/48;
            Vec3 p=c.add(axis.scale(Math.cos(a)*radius)).add(side.scale(Math.sin(a)*radius));
            Vec3 q=c.add(axis.scale(Math.cos(z)*radius)).add(side.scale(Math.sin(z)*radius));
            line(out,m,n,p,q,r,g,b,alpha);
        }
    }

    private static void spokes(VertexConsumer out,Matrix4f m,Matrix3f n,Vec3 c,double radius,
                               double r,double g,double b) {
        for(int i=0;i<16;i++){
            double a=i*Math.PI*2/16;
            line(out,m,n,c,c.add(Math.cos(a)*radius,Math.sin(a)*radius,0),r,g,b,0.8f);
        }
    }

    // Deterministic custom-rendered debris shards; no vanilla particle entities are spawned.
    private static void debris(VertexConsumer out, Matrix4f m, Matrix3f n, Vec3 center,
                               double age, double red, double green, double blue,
                               int count, double speed) {
        for (int i = 0; i < count; i++) {
            double seed = i * 2.399963229728653;
            double vertical = Math.sin(i * 1.731 + 0.4) * 0.82;
            Vec3 direction = new Vec3(Math.cos(seed), vertical, Math.sin(seed)).normalize();
            double travel = 0.18 + (i % 7) * 0.105 + age * speed * (0.72 + (i % 5) * 0.09);
            Vec3 tip = center.add(direction.scale(travel));
            Vec3 side = direction.cross(new Vec3(0, 1, 0));
            if (side.lengthSqr() < 0.001) side = direction.cross(new Vec3(1, 0, 0));
            side = side.normalize().scale(0.055 + (i % 4) * 0.018);
            Vec3 up = direction.cross(side).normalize().scale(0.045 + (i % 3) * 0.014);
            Vec3 base = tip.subtract(direction.scale(0.12 + (i % 4) * 0.025));
            Vec3 a = base.add(side);
            Vec3 b = base.subtract(side);
            Vec3 c = base.add(up);
            line(out,m,n,a,tip,red,green,blue,0.95f);
            line(out,m,n,b,tip,red,green,blue,0.9f);
            line(out,m,n,c,tip,Math.min(1.0,red+0.12),Math.min(1.0,green+0.12),
                    Math.min(1.0,blue+0.12),0.85f);
            line(out,m,n,a,b,red*0.8,green*0.8,blue*0.9,0.7f);
            line(out,m,n,b,c,red*0.8,green*0.8,blue*0.9,0.7f);
        }
    }

    private static void burst(VertexConsumer out, Matrix4f m, Matrix3f n, Vec3 center,
                               double radius, double age, double r, double g, double b,
                               int count, float alpha) {
        for (int i=0;i<count;i++) {
            double a=i*Math.PI*2.0/count + (i%3)*0.07;
            double lift=Math.sin(i*4.13)*0.48;
            Vec3 dir=new Vec3(Math.cos(a),lift,Math.sin(a)).normalize();
            double inner=radius*(0.22+0.05*Math.sin(age*0.5+i));
            double outer=radius*(0.72+0.28*Math.sin(age*0.22+i*1.7));
            Vec3 start=center.add(dir.scale(inner));
            Vec3 end=center.add(dir.scale(outer));
            line(out,m,n,start,end,r,g,b,alpha);
            Vec3 fork=end.add(dir.scale(0.22+0.08*(i%4)));
            line(out,m,n,end,fork,Math.min(1,r+0.08),Math.min(1,g+0.12),b,alpha*0.8f);
        }
    }

    private static void spiral(VertexConsumer out, Matrix4f m, Matrix3f n, Vec3 center,
                               double radius, double age, double r, double g, double b, float alpha) {
        Vec3 previous=null;
        for(int i=0;i<=96;i++) {
            double a=i*Math.PI*4.0/96.0 + age*0.16;
            double y=(i/96.0-0.5)*radius*1.8;
            double rr=radius*(0.45+0.55*i/96.0);
            Vec3 point=center.add(Math.cos(a)*rr,y,Math.sin(a)*rr);
            if(previous!=null) line(out,m,n,previous,point,r,g,b,alpha);
            previous=point;
        }
    }

    private static void sphere(VertexConsumer out,Matrix4f m,Matrix3f n,Vec3 c,double radius,
                               double r,double g,double b,float alpha) {
        ring(out,m,n,c,radius,r,g,b,alpha);
        ringTilt(out,m,n,c,radius,0.0,r,g,b,alpha);
        ringTilt(out,m,n,c,radius,1.05,r,g,b,alpha);
        ringTilt(out,m,n,c,radius,2.1,r,g,b,alpha);
    }
}
