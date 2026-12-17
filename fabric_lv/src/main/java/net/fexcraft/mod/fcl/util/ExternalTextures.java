package net.fexcraft.mod.fcl.util;

import com.mojang.blaze3d.platform.NativeImage;
import com.mojang.renderpearl.api.textures.GpuSampler;
import com.mojang.renderpearl.api.textures.GpuTextureView;
import net.fexcraft.mod.uni.impl.ResLoc;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.texture.ExternalTextureProvider;
import net.minecraft.client.renderer.texture.TextureHandle;
import net.minecraft.client.renderer.texture.TextureResources;
import net.minecraft.resources.Identifier;

import java.io.File;
import java.io.IOException;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutionException;

/**
 * @author Ferdinand Calo' (FEX___96)
 */
public class ExternalTextures {

	private static final Map<String, ResLoc> MAP = new HashMap<>();

	public static ResLoc get(String mid, String url){
		if(MAP.containsKey(url)) return MAP.get(url);
		ResLoc texture = new ResLoc(mid, url.replaceAll("[^a-z0-9_.-]", ""));
		MAP.put(url, texture);
		File file = new File("./temp/fcl_download/" + texture.path());
		if(!file.getParentFile().exists()) file.getParentFile().mkdirs();
		file.deleteOnExit();
		var var = Minecraft.getInstance().getSkinManager().skinTextureDownloader.downloadAndRegisterSkin(texture.local(), file.toPath(), url, false);
		var.defaultExecutor().execute(() -> {
			try{
				var.get();
			}
			catch(InterruptedException | ExecutionException e){
				throw new RuntimeException(e);
			}
		});
		return texture;
	}

	public static Identifier get(String s, byte[] arr) throws IOException {
		if(MAP.containsKey(s)){
			if(arr != null) MAP.remove(s);
			else return MAP.get(s).local();
		}
		if(arr == null) return Identifier.parse(s);
		Identifier tex = Identifier.parse(s);
		File file = new File("./temp/fcl_download/" + tex.getPath());
		if(!file.getParentFile().exists()) file.getParentFile().mkdirs();
		file.deleteOnExit();
		CompletableFuture.runAsync(() -> {
			try{
				Minecraft.getInstance().getTextureManager().registerProvider(tex, new ExternalTextureProvider(TextureResources.from2dImage(s::toString, NativeImage.read(arr))));
			}
			catch(IOException e){
				e.printStackTrace();
			}
		});
		return tex;
	}

}
