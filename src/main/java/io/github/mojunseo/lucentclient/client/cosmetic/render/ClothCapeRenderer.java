package io.github.mojunseo.lucentclient.client.cosmetic.render;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
//? if >=26.1 {
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
//?} else {
/*import net.minecraft.client.renderer.entity.state.PlayerRenderState;
*///?}
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.util.Mth;

/**
 * Draws a cape as a finely subdivided cloth instead of the vanilla single box. The cape keeps the
 * vanilla orientation and physics (it is drawn in the vanilla cape part's space) and adds a curve
 * that increases towards the hem plus travelling ripples along and across it.
 *
 * <p>Cape space matches the vanilla cape box: x in [-5, 5], hanging along +y for 16 pixels, with the
 * outer face at z = -1 and the inner face at z = 0. Texture layout is the vanilla 64x32 cape layout.
 */
public final class ClothCapeRenderer {
	/** One grid square per texture pixel: enough for the curve and ripples, and every vertex costs. */
	private static final int COLUMNS = 10;
	private static final int ROWS = 16;
	private static final float WIDTH = 10.0F;
	private static final float LENGTH = 16.0F;
	private static final float THICKNESS = 1.0F;
	private static final float PIXEL = 1.0F / 16.0F;

	/** Values copied out of the render state, since drawing happens later than the layer's submit. */
	public record Params(float phase, float lean, float moving, int light) {
		//? if >=26.1 {
		public static Params of(AvatarRenderState state, CosmeticMotion motion, int light) {
		//?} else {
		/*public static Params of(PlayerRenderState state, CosmeticMotion motion, int light) {
		*///?}
			return new Params(motion.clothPhase(), state.capeLean, motion.moving(), light);
		}
	}

	private ClothCapeRenderer() {
	}

	public static void render(PoseStack.Pose pose, VertexConsumer buffer, Params params) {
		// Center line of the cloth, sampled per row: y/z position and bend angle (radians, towards -z).
		float[] lineY = new float[ROWS + 1];
		float[] lineZ = new float[ROWS + 1];
		float[] angle = new float[ROWS + 1];
		float energy = 0.35F + params.moving * 0.9F + Mth.clamp(params.lean / 80.0F, 0.0F, 1.0F);
		float bend = 0.12F + Mth.clamp(params.lean, 0.0F, 150.0F) * 0.0015F;
		float y = 0.0F;
		float z = -THICKNESS / 2;
		for (int row = 0; row <= ROWS; row++) {
			float s = row / (float) ROWS;
			float ripple = Mth.sin(s * 7.5F - params.phase) * 0.07F * energy * s;
			angle[row] = bend * s + ripple;
			lineY[row] = y;
			lineZ[row] = z;
			float step = LENGTH / ROWS;
			y += step * Mth.cos(angle[row]);
			z -= step * Mth.sin(angle[row]);
		}

		// Cross-width flutter: small out-of-plane offset per column, strongest at the hem.
		float[][] offsetZ = new float[ROWS + 1][COLUMNS + 1];
		for (int row = 0; row <= ROWS; row++) {
			float s = row / (float) ROWS;
			for (int column = 0; column <= COLUMNS; column++) {
				float x = column / (float) COLUMNS * WIDTH - WIDTH / 2;
				offsetZ[row][column] = Mth.sin(x * 0.7F + params.phase * 1.6F + s * 3.0F) * 0.35F * energy * s * s;
			}
		}

		// Every grid point on both faces, computed once: the cloth's normal turns with the row's bend angle.
		float half = THICKNESS / 2;
		float[] outer = new float[(ROWS + 1) * (COLUMNS + 1) * 3];
		float[] inner = new float[(ROWS + 1) * (COLUMNS + 1) * 3];
		for (int row = 0; row <= ROWS; row++) {
			float ny = Mth.sin(angle[row]);
			float nz = Mth.cos(angle[row]);
			for (int column = 0; column <= COLUMNS; column++) {
				int i = index(row, column);
				float x = column / (float) COLUMNS * WIDTH - WIDTH / 2;
				float flutter = offsetZ[row][column];
				outer[i] = x;
				outer[i + 1] = lineY[row] + ny * (-half - flutter);
				outer[i + 2] = lineZ[row] + nz * (-half - flutter);
				inner[i] = x;
				inner[i + 1] = lineY[row] + ny * (half - flutter);
				inner[i + 2] = lineZ[row] + nz * (half - flutter);
			}
		}

		for (int row = 0; row < ROWS; row++) {
			float v0 = (1.0F + row * LENGTH / ROWS) / 32.0F;
			float v1 = (1.0F + (row + 1) * LENGTH / ROWS) / 32.0F;
			float mid = (angle[row] + angle[row + 1]) / 2;
			float ny = Mth.sin(mid);
			float nz = Mth.cos(mid);
			for (int column = 0; column < COLUMNS; column++) {
				float x0 = column / (float) COLUMNS * WIDTH - WIDTH / 2;
				float x1 = (column + 1) / (float) COLUMNS * WIDTH - WIDTH / 2;
				int a = index(row, column), b = index(row, column + 1), c = index(row + 1, column + 1), d = index(row + 1, column);
				// Outer face: normal points away from the body (towards -z in cape space).
				put(pose, buffer, outer, a, outerU(x0), v0, params.light, 0.0F, -ny, -nz);
				put(pose, buffer, outer, b, outerU(x1), v0, params.light, 0.0F, -ny, -nz);
				put(pose, buffer, outer, c, outerU(x1), v1, params.light, 0.0F, -ny, -nz);
				put(pose, buffer, outer, d, outerU(x0), v1, params.light, 0.0F, -ny, -nz);
				// Inner face, facing the body.
				put(pose, buffer, inner, b, innerU(x1), v0, params.light, 0.0F, ny, nz);
				put(pose, buffer, inner, a, innerU(x0), v0, params.light, 0.0F, ny, nz);
				put(pose, buffer, inner, d, innerU(x0), v1, params.light, 0.0F, ny, nz);
				put(pose, buffer, inner, c, innerU(x1), v1, params.light, 0.0F, ny, nz);
			}
			// Side edges, textured with the vanilla edge columns.
			edge(pose, buffer, params.light, outer, inner, index(row, 0), index(row + 1, 0), -1.0F, v0, v1, 0.5F / 64.0F);
			edge(pose, buffer, params.light, outer, inner, index(row, COLUMNS), index(row + 1, COLUMNS), 1.0F, v0, v1, 11.5F / 64.0F);
		}

		// Bottom edge.
		float hemY = Mth.cos(angle[ROWS]);
		float hemZ = -Mth.sin(angle[ROWS]);
		float hemV = 0.5F / 32.0F;
		for (int column = 0; column < COLUMNS; column++) {
			float x0 = column / (float) COLUMNS * WIDTH - WIDTH / 2;
			float x1 = (column + 1) / (float) COLUMNS * WIDTH - WIDTH / 2;
			float u0 = (11.0F + (x0 + WIDTH / 2)) / 64.0F;
			float u1 = (11.0F + (x1 + WIDTH / 2)) / 64.0F;
			int a = index(ROWS, column), b = index(ROWS, column + 1);
			put(pose, buffer, outer, a, u0, hemV, params.light, 0.0F, hemY, hemZ);
			put(pose, buffer, outer, b, u1, hemV, params.light, 0.0F, hemY, hemZ);
			put(pose, buffer, inner, b, u1, hemV, params.light, 0.0F, hemY, hemZ);
			put(pose, buffer, inner, a, u0, hemV, params.light, 0.0F, hemY, hemZ);
		}
	}

	/** Offset of a grid point in the outer and inner position arrays. */
	private static int index(int row, int column) {
		return (row * (COLUMNS + 1) + column) * 3;
	}

	private static float outerU(float x) {
		// Outer (north) face at (1, 1), 10x16, u increasing with x like a vanilla box face.
		return (1.0F + (x + WIDTH / 2)) / 64.0F;
	}

	private static float innerU(float x) {
		// Inner (south) face at (12, 1), mirrored.
		return (12.0F + (WIDTH / 2 - x)) / 64.0F;
	}

	private static void edge(PoseStack.Pose pose, VertexConsumer buffer, int light, float[] outer, float[] inner,
			int top, int bottom, float nx, float v0, float v1, float u) {
		put(pose, buffer, outer, top, u, v0, light, nx, 0.0F, 0.0F);
		put(pose, buffer, inner, top, u, v0, light, nx, 0.0F, 0.0F);
		put(pose, buffer, inner, bottom, u, v1, light, nx, 0.0F, 0.0F);
		put(pose, buffer, outer, bottom, u, v1, light, nx, 0.0F, 0.0F);
	}

	private static void put(PoseStack.Pose pose, VertexConsumer buffer, float[] points, int i, float u, float v, int light,
			float nx, float ny, float nz) {
		buffer.addVertex(pose, points[i] * PIXEL, points[i + 1] * PIXEL, points[i + 2] * PIXEL)
				.setColor(-1)
				.setUv(u, v)
				.setOverlay(OverlayTexture.NO_OVERLAY)
				.setLight(light)
				.setNormal(pose, nx, ny, nz);
	}
}
