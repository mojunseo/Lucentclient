package io.github.mojunseo.lucentclient.client.cosmetic;

import com.mojang.blaze3d.platform.NativeImage;
import io.github.mojunseo.lucentclient.LucentClient;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.texture.DynamicTexture;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Objects;

/**
 * The player-painted "custom" cape: a 64x32 image held in memory and registered once as a live
 * texture under the same id the "custom" {@link Cosmetic}'s {@code texturePath()} resolves to.
 * Nothing in {@code CosmeticLayer}, {@code ClothCapeRenderer} or {@code PlayerPreview} caches a
 * resolved texture — they all re-look-up the id every frame — so edits made in
 * {@link io.github.mojunseo.lucentclient.client.gui.CapeEditorScreen} just need an
 * {@link #upload()} to show up immediately, with no restart and no screen reopen.
 */
public final class CustomCape {
	public static final int WIDTH = 64;
	public static final int HEIGHT = 32;
	/** Where the face regions the editor exposes live in the 64x32 sheet (see ClothCapeRenderer). */
	public static final int FACE_WIDTH = 10;
	public static final int FACE_HEIGHT = 16;
	public static final int FRONT_U = 1;
	public static final int BACK_U = 12;
	public static final int FACE_V = 1;
	/** A flat trim fill for the thin edge/hem seams and the elytra window; not user-editable yet. */
	private static final int TRIM = 0xFF2B2D33;

	private static final Path FILE = FabricLoader.getInstance().getConfigDir().resolve("lucentclient-custom-cape.png");

	private static NativeImage image;
	private static DynamicTexture texture;

	private CustomCape() {
	}

	/** Registers the dynamic texture. Called once the client (and its GL/texture manager) is up. */
	public static void register() {
		image = load();
		//? if >=26.1 {
		texture = new DynamicTexture(() -> "lucentclient custom cape", image);
		//?} else {
		/*texture = new DynamicTexture(image);
		*///?}
		Minecraft.getInstance().getTextureManager().register(
				Objects.requireNonNull(Cosmetics.get(CosmeticType.CAPE, "custom")).texturePath(), texture);
	}

	private static NativeImage load() {
		if (Files.exists(FILE)) {
			try (var in = Files.newInputStream(FILE)) {
				return NativeImage.read(in);
			} catch (IOException e) {
				LucentClient.LOGGER.error("[cosmetics] could not load the custom cape, starting blank", e);
			}
		}
		NativeImage blank = new NativeImage(WIDTH, HEIGHT, true);
		for (int y = 0; y < HEIGHT; y++) {
			for (int x = 0; x < WIDTH; x++) blank.setPixel(x, y, toAbgr(TRIM));
		}
		return blank;
	}

	/** Resets every pixel (face regions included) back to the flat trim fill. */
	public static void clear() {
		for (int y = 0; y < HEIGHT; y++) {
			for (int x = 0; x < WIDTH; x++) image.setPixel(x, y, toAbgr(TRIM));
		}
	}

	/** Reads a face pixel, local to one 10x16 face: {@code front} picks the front or back face. */
	public static int getFacePixel(boolean front, int x, int y) {
		return fromAbgr(image.getPixel(faceU(front, x), FACE_V + y));
	}

	/**
	 * Paints a face pixel. The back face is mirrored left-right in the sheet (see
	 * {@code ClothCapeRenderer#innerU}, which samples it that way so it reads correctly from
	 * behind the player); writing through {@code faceU} keeps that mirroring out of the editor.
	 */
	public static void setFacePixel(boolean front, int x, int y, int argb) {
		image.setPixel(faceU(front, x), FACE_V + y, toAbgr(argb));
	}

	private static int faceU(boolean front, int x) {
		return front ? FRONT_U + x : BACK_U + (FACE_WIDTH - 1 - x);
	}

	public static void upload() {
		texture.upload();
	}

	public static void save() {
		try {
			image.writeToFile(FILE);
		} catch (IOException e) {
			LucentClient.LOGGER.error("[cosmetics] could not save the custom cape", e);
		}
	}

	/** NativeImage packs pixels as ABGR, not the ARGB this mod uses everywhere else. */
	private static int toAbgr(int argb) {
		int a = (argb >>> 24) & 0xFF, r = (argb >>> 16) & 0xFF, g = (argb >>> 8) & 0xFF, b = argb & 0xFF;
		return (a << 24) | (b << 16) | (g << 8) | r;
	}

	private static int fromAbgr(int abgr) {
		int a = (abgr >>> 24) & 0xFF, b = (abgr >>> 16) & 0xFF, g = (abgr >>> 8) & 0xFF, r = abgr & 0xFF;
		return (a << 24) | (r << 16) | (g << 8) | b;
	}
}
