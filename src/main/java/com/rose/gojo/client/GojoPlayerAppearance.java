package com.rose.gojo.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.rose.gojo.GojoMod;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.world.entity.player.Player;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RenderPlayerEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import org.joml.Matrix3f;
import org.joml.Matrix4f;

@Mod.EventBusSubscriber(modid = GojoMod.MOD_ID, value = Dist.CLIENT)
public final class GojoPlayerAppearance {
    private GojoPlayerAppearance() {}

    @SubscribeEvent
    public static void renderGojoHair(RenderPlayerEvent.Post event) {
        Player player = event.getEntity();
        if (player != net.minecraft.client.Minecraft.getInstance().player || !GojoClientState.awakened()) return;

        PoseStack pose = event.getPoseStack();
        pose.pushPose();
        pose.translate(0.0, 1.5, 0.0);
        Matrix4f matrix = pose.last().pose();
        Matrix3f normal = pose.last().normal();
        VertexConsumer out = event.getMultiBufferSource().getBuffer(RenderType.lines());

        // Angular white hair silhouette: swept crown and separated spikes.
        cube(out, matrix, normal, -0.255, -0.055, -0.245, 0.255, 0.205, 0.245, 0.92, 0.96, 1.0);
        spike(out,matrix,normal,-0.20,0.12,-0.12,-0.31,0.56,-0.08,0.95,0.98,1.0);
        spike(out,matrix,normal,-0.10,0.17,0.04,-0.13,0.66,0.11,0.95,0.98,1.0);
        spike(out,matrix,normal,0.00,0.18,-0.04,0.04,0.72,-0.10,1.0,1.0,1.0);
        spike(out,matrix,normal,0.12,0.15,0.06,0.23,0.59,0.12,0.92,0.97,1.0);
        spike(out,matrix,normal,0.20,0.10,-0.10,0.32,0.48,-0.18,0.92,0.97,1.0);

        // Raised dark collar of the Jujutsu Tech uniform.\n        cube(out,matrix,normal,-0.19,-0.34,-0.15,0.19,-0.19,0.15,0.035,0.055,0.095);\n\n        // Dark blindfold / glasses band and Six Eyes glint.
        if (GojoClientState.blindfold()) {
            cube(out,matrix,normal,-0.257,-0.105,-0.258,0.257,0.005,-0.235,0.015,0.025,0.045);
            line(out,matrix,normal,-0.18,-0.045,-0.263,0.18,-0.045,-0.263,0.25,0.82,1.0);
        } else {
            cube(out,matrix,normal,-0.245,-0.10,-0.262,-0.025,0.015,-0.235,0.015,0.025,0.045);
            cube(out,matrix,normal,0.025,-0.10,-0.262,0.245,0.015,-0.235,0.015,0.025,0.045);
            line(out,matrix,normal,-0.025,-0.045,-0.263,0.025,-0.045,-0.263,0.25,0.82,1.0);
            line(out,matrix,normal,-0.18,-0.055,-0.264,-0.07,-0.055,-0.264,0.5,0.9,1.0);
            line(out,matrix,normal,0.07,-0.055,-0.264,0.18,-0.055,-0.264,0.5,0.9,1.0);
        }
        pose.popPose();
    }

    private static void spike(VertexConsumer out, Matrix4f m, Matrix3f n,
                              double bx,double by,double bz,double tx,double ty,double tz,
                              double r,double g,double b) {
        line(out,m,n,bx-0.08,by,bz-0.06,tx,ty,tz,r,g,b);
        line(out,m,n,bx+0.08,by,bz-0.06,tx,ty,tz,r,g,b);
        line(out,m,n,bx-0.08,by,bz+0.06,tx,ty,tz,r,g,b);
        line(out,m,n,bx+0.08,by,bz+0.06,tx,ty,tz,r,g,b);
        line(out,m,n,bx-0.08,by,bz-0.06,bx+0.08,by,bz-0.06,r,g,b);
        line(out,m,n,bx-0.08,by,bz+0.06,bx+0.08,by,bz+0.06,r,g,b);
    }

    private static void cube(VertexConsumer out, Matrix4f m, Matrix3f n,
                             double x1,double y1,double z1,double x2,double y2,double z2,
                             double r,double g,double b) {
        double[][] p={{x1,y1,z1},{x2,y1,z1},{x2,y2,z1},{x1,y2,z1},
                {x1,y1,z2},{x2,y1,z2},{x2,y2,z2},{x1,y2,z2}};
        int[][] edges={{0,1},{1,2},{2,3},{3,0},{4,5},{5,6},{6,7},{7,4},
                {0,4},{1,5},{2,6},{3,7}};
        for(int[] edge:edges) line(out,m,n,p[edge[0]][0],p[edge[0]][1],p[edge[0]][2],
                p[edge[1]][0],p[edge[1]][1],p[edge[1]][2],r,g,b);
    }

    private static void line(VertexConsumer out, Matrix4f m, Matrix3f n,
                             double x1,double y1,double z1,double x2,double y2,double z2,
                             double r,double g,double b) {
        out.vertex(m,(float)x1,(float)y1,(float)z1).color((float)r,(float)g,(float)b,1.0f)
                .normal(n,0,1,0).endVertex();
        out.vertex(m,(float)x2,(float)y2,(float)z2).color((float)r,(float)g,(float)b,1.0f)
                .normal(n,0,1,0).endVertex();
    }
}
