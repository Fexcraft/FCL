package net.fexcraft.mod.fcl.util;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.blaze3d.vertex.VertexFormat;
import com.mojang.math.*;
import net.fexcraft.lib.common.math.RGB;
import net.fexcraft.lib.common.math.V3D;
import net.fexcraft.lib.frl.*;
import net.fexcraft.mod.uni.IDL;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.BlockPos;

/**
 * @author Ferdinand Calo' (FEX___96)
 */
public class Renderer18 extends Renderer {

	public static final Vector3f AY = new Vector3f(0, 1, 0);
	public static final Vector3f AX = new Vector3f(1, 0, 0);
	public static final Vector3f AZ = new Vector3f(0, 0, 1);
	public static final Vector3f NULLVEC = new Vector3f(0, 0, 0);
	//
	public static final int LIGHT_FULL = LightTexture.pack(15, 15);
	private static float[] color = { 1, 1, 1 };
	private static RGB conv = RGB.WHITE.copy();
	private static float alpha = 1;
	//
	private static BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();
	public static PoseStack pose;
	private static MultiBufferSource buffer;
	private static VertexConsumer cons;
	public static RenderType rentype;
	public static int overlay = OverlayTexture.NO_OVERLAY;
	public static int light;

	public static void setColor(RGB col){
		col.cpToArray(color);
	}

	public static void setColor(RGB col, float al){
		setColor(col);
		alpha = al;
	}

	public static void setColor(float[] col){
		color[0] = col[0];
		color[1] = col[1];
		color[2] = col[2];
	}

	public static void setColor(int col){
		conv.packed = col;
		setColor(conv);
	}

	public static void resetColor(){
		color[0] = color[1] = color[2] = 1;
	}

	public static void rotateDeg(float by, Vector3f axe){
		pose.mulPose(axe.rotationDegrees(by));
	}

	public static void rotateRad(float by, Vector3f axe){
		pose.mulPose(axe.rotation(by));
	}

	public static void rotateDeg(PoseStack pose, float by, Vector3f axe){
		pose.mulPose(axe.rotationDegrees(by));
	}

	public static void rotateRad(PoseStack pose, float by, Vector3f axe){
		pose.mulPose(axe.rotation(by));
	}

	public static void pushPose(){
		pose.pushPose();
	}

	public static void popPose(){
		pose.popPose();
	}

	public static RenderType rentype(){
		return rentype;
	}

	public static MultiBufferSource buffer(){
		return buffer;
	}

	public void render(Polyhedron poly){
		if(!poly.visible) return;
		pose.pushPose();
		pose.translate(poly.posX, poly.posY, poly.posZ);
		if(poly.rotX != 0.0F || poly.rotY != 0.0F || poly.rotZ != 0.0F){
			pose.mulPose(AY.rotationDegrees(poly.rotY));
			pose.mulPose(AX.rotationDegrees(poly.rotX));
			pose.mulPose(AZ.rotationDegrees(poly.rotZ));
		}
		if(buffer != null) cons = buffer.getBuffer(rentype);
		Matrix4f verma = pose.last().pose();
		Matrix3f norma = pose.last().normal();
		for(Polygon poli : poly.polygons){
			if(rentype.mode() == VertexFormat.Mode.QUADS){
				for(Vertex vert : poli.vertices){
					fillVert(verma, norma, vert);
				}
				if(poli.vertices.length < 4){
					fillVert(verma, norma, poli.vertices[2]);
				}
			}
			else{
				if(poli.vertices.length == 4){
					fillVert(verma, norma, poli.vertices[0]);
					fillVert(verma, norma, poli.vertices[1]);
					fillVert(verma, norma, poli.vertices[2]);
					fillVert(verma, norma, poli.vertices[0]);
					fillVert(verma, norma, poli.vertices[2]);
					fillVert(verma, norma, poli.vertices[3]);
				}
				else{
					for(Vertex vert : poli.vertices){
						fillVert(verma, norma, vert);
					}
				}
			}
		}
		pose.popPose();
	}

	private void fillVert(Matrix4f verma, Matrix3f norma, Vertex vert){
		Vector4f vec = new Vector4f(vert.vector.x, vert.vector.y, vert.vector.z, 1.0F);
		vec.transform(verma);
		Vector3f norm = vert.norm == null ? new Vector3f(1, 1, 1) : new Vector3f(vert.norm.x, vert.norm.y, vert.norm.z);
		norm.transform(norma);
		cons.vertex(vec.x(), vec.y(), vec.z(), color[0], color[1], color[2], alpha, vert.u, vert.v, overlay, light, norm.x(), norm.y(), norm.z());
	}

	public void delete(Polyhedron poly){
		//
	}

	@Override
	public void push(){
		pose.pushPose();
	}

	@Override
	public void pop(){
		pose.popPose();
	}

	@Override
	public void translate(float x, float y, float z){
		pose.translate(x, y, z);
	}

	@Override
	public void translate(double x, double y, double z){
		pose.translate(x, y, z);
	}

	@Override
	public void rotate(float deg, int x, int y, int z){
		if(x > 0) pose.mulPose(AX.rotationDegrees(deg));
		else if(y > 0) pose.mulPose(AY.rotationDegrees(deg));
		else if(z > 0) pose.mulPose(AZ.rotationDegrees(deg));
	}

	@Override
	public void rotate(double deg, int x, int y, int z){
		if(x > 0) pose.mulPose(AX.rotationDegrees((float)deg));
		else if(y > 0) pose.mulPose(AY.rotationDegrees((float)deg));
		else if(z > 0) pose.mulPose(AZ.rotationDegrees((float)deg));
	}

	@Override
	public void rotateRad(float rad, int x, int y, int z){
		if(x > 0) pose.mulPose(AX.rotation(rad));
		else if(y > 0) pose.mulPose(AY.rotation(rad));
		else if(z > 0) pose.mulPose(AZ.rotation(rad));
	}

	@Override
	public void rotateRad(double rad, int x, int y, int z){
		if(x > 0) pose.mulPose(AX.rotation((float)rad));
		else if(y > 0) pose.mulPose(AY.rotation((float)rad));
		else if(z > 0) pose.mulPose(AZ.rotation((float)rad));

	}

	@Override
	public void scale(double x, double y, double z){
		pose.scale((float)x, (float)y, (float)z);
	}

	@Override
	public void bind(IDL tex){
		FCLRenderTypes.setCutout(tex);
	}

	@Override
	public void color(int rgb){
		DefaultRenderer.conv.packed = rgb;
		setColor(DefaultRenderer.conv);
	}

	@Override
	public void light(V3D vec){
		light = LevelRenderer.getLightColor(Minecraft.getInstance().level, pos.set(vec.x, vec.y, vec.z));
	}

	public static void set(PoseStack ps, MultiBufferSource mbs, int lgt, int ol){
		pose = ps;
		buffer = mbs;
		cons = null;
		light = lgt;
		overlay = ol;
	}

	public static void set(PoseStack ps, MultiBufferSource mbs, int lgt){
		pose = ps;
		buffer = mbs;
		cons = null;
		light = lgt;
		overlay = OverlayTexture.NO_OVERLAY;
	}

	public static void set(PoseStack ps, VertexConsumer con, int lgt, int ol){
		pose = ps;
		buffer = null;
		cons = con;
		light = lgt;
		overlay = ol;
	}

	public static void set(PoseStack ps, VertexConsumer con, int lgt){
		pose = ps;
		buffer = null;
		cons = con;
		light = lgt;
		overlay = OverlayTexture.NO_OVERLAY;
	}

}