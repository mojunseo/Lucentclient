package io.github.mojunseo.lucentclient.client.gui;

import io.github.mojunseo.lucentclient.client.compat.Mc;
import com.mojang.blaze3d.platform.InputConstants;
import io.github.mojunseo.lucentclient.client.cosmetic.CustomCape;
import io.github.mojunseo.lucentclient.client.gui.ui.Theme;
import io.github.mojunseo.lucentclient.client.gui.ui.Ui;
import io.github.mojunseo.lucentclient.client.module.setting.ColorSetting;
//? if >=26.1 {
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.input.MouseButtonEvent;
//?} else {
/*import io.github.mojunseo.lucentclient.client.compat.GuiGraphicsExtractor;
*///?}
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

import java.util.ArrayList;
import java.util.List;

/**
 * Paints the player's "custom" cape, pixel by pixel: a palette of the sixteen dye colors plus an
 * eraser, and the front and back faces (the two regions always visible while standing — see
 * {@link CustomCape} for why the thin edge seams and the elytra window aren't exposed here yet).
 * Every stroke uploads straight to the live texture, so the 3D preview in the cosmetics tab
 * updates as you paint.
 */
public class CapeEditorScreen extends Screen {
	private static final int CELL = 12;
	private static final int SWATCH = 14;

	private record Hit(int x, int y, int w, int h, Runnable action) {
	}

	private final Screen parent;
	private final List<Hit> hits = new ArrayList<>();
	private int activeColor = ColorSetting.DYES[0];
	/** Set while the mouse is held down over a face, so dragging keeps painting. */
	private boolean painting;
	private int frontX, frontY, backX, backY;

	public CapeEditorScreen(Screen parent) {
		super(Component.translatable("screen.lucentclient.cape_editor"));
		this.parent = parent;
	}

	private void hit(int x, int y, int w, int h, Runnable action) {
		hits.add(new Hit(x, y, w, h, action));
	}

	//? if >=26.1 {
	@Override
	public void extractRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {
		super.extractRenderState(graphics, mouseX, mouseY, partialTick);
		extractContent(graphics, mouseX, mouseY);
	}
	//?} else {
	/*@Override
	public void render(net.minecraft.client.gui.GuiGraphics guiGraphics, int mouseX, int mouseY, float partialTick) {
		super.render(guiGraphics, mouseX, mouseY, partialTick);
		extractContent(new GuiGraphicsExtractor(guiGraphics), mouseX, mouseY);
	}
	*///?}

	private void extractContent(GuiGraphicsExtractor graphics, int mouseX, int mouseY) {
		hits.clear();

		int pw = Math.min(width - 24, 420);
		int ph = Math.min(height - 24, 360);
		int px = (width - pw) / 2;
		int py = (height - ph) / 2;

		graphics.fill(0, 0, width, height, Theme.BACKDROP);
		Ui.box(graphics, px - 1, py - 1, pw + 2, ph + 2, Theme.SLATE, Theme.SEAM);

		int cx = px + 14;
		Ui.text(graphics, font, title.getString(), cx, py + 14, Theme.CALCITE, 2);

		int paletteY = py + 44;
		extractPalette(graphics, mouseX, mouseY, cx, paletteY);

		int faceW = CustomCape.FACE_WIDTH * CELL;
		int faceH = CustomCape.FACE_HEIGHT * CELL;
		int labelY = paletteY + SWATCH + 16;
		frontX = cx;
		frontY = labelY + 12;
		backX = cx + faceW + 24;
		backY = frontY;

		graphics.text(font, Component.translatable("screen.lucentclient.cape_editor.front"), frontX, labelY, Theme.TUFF, false);
		graphics.text(font, Component.translatable("screen.lucentclient.cape_editor.back"), backX, labelY, Theme.TUFF, false);
		extractFace(graphics, mouseX, mouseY, true, frontX, frontY);
		extractFace(graphics, mouseX, mouseY, false, backX, backY);

		int clearY = frontY + faceH + 16;
		Component clear = Component.translatable("screen.lucentclient.cape_editor.clear");
		boolean clearHovered = Ui.inside(mouseX, mouseY, cx - 2, clearY - 3, font.width(clear) + 4, 14);
		graphics.text(font, clear, cx, clearY, clearHovered ? Theme.CALCITE : Theme.TUFF, false);
		hit(cx - 2, clearY - 3, font.width(clear) + 4, 14, () -> {
			CustomCape.clear();
			CustomCape.upload();
		});
	}

	private void extractPalette(GuiGraphicsExtractor graphics, int mouseX, int mouseY, int cx, int y) {
		int x = cx;
		for (int dye : ColorSetting.DYES) {
			boolean active = dye == activeColor;
			if (active) graphics.outline(x - 1, y - 1, SWATCH + 2, SWATCH + 2, Theme.CALCITE);
			graphics.fill(x, y, x + SWATCH, y + SWATCH, dye);
			hit(x, y, SWATCH, SWATCH, () -> activeColor = dye);
			x += SWATCH + 4;
		}
		Component eraser = Component.translatable("screen.lucentclient.cape_editor.eraser");
		int eraserX = x + 6;
		boolean eraserActive = activeColor == 0;
		boolean eraserHovered = Ui.inside(mouseX, mouseY, eraserX, y, font.width(eraser) + 4, SWATCH);
		int eraserColor = eraserActive ? Theme.CALCITE : eraserHovered ? Ui.lerpColor(Theme.TUFF, Theme.CALCITE, 0.5F) : Theme.TUFF;
		graphics.text(font, eraser, eraserX, y + 3, eraserColor, false);
		hit(eraserX - 2, y, font.width(eraser) + 6, SWATCH, () -> activeColor = 0);
	}

	private void extractFace(GuiGraphicsExtractor graphics, int mouseX, int mouseY, boolean front, int x0, int y0) {
		for (int ty = 0; ty < CustomCape.FACE_HEIGHT; ty++) {
			for (int tx = 0; tx < CustomCape.FACE_WIDTH; tx++) {
				int x = x0 + tx * CELL;
				int y = y0 + ty * CELL;
				int argb = CustomCape.getFacePixel(front, tx, ty);
				// Fully transparent (erased) pixels show as a neutral tone, not opaque black.
				int fill = (argb >>> 24) == 0 ? Theme.DEEPSLATE : (argb | 0xFF000000);
				Ui.box(graphics, x, y, CELL, CELL, fill, Theme.SEAM);
			}
		}
		int faceW = CustomCape.FACE_WIDTH * CELL, faceH = CustomCape.FACE_HEIGHT * CELL;
		if (Ui.inside(mouseX, mouseY, x0, y0, faceW, faceH)) {
			int tx = (mouseX - x0) / CELL;
			int ty = (mouseY - y0) / CELL;
			graphics.outline(x0 + tx * CELL, y0 + ty * CELL, CELL, CELL, Theme.CALCITE);
		}
	}

	private boolean paintAt(double mouseX, double mouseY) {
		if (paintFace(true, frontX, frontY, mouseX, mouseY)) return true;
		return paintFace(false, backX, backY, mouseX, mouseY);
	}

	private boolean paintFace(boolean front, int x0, int y0, double mouseX, double mouseY) {
		int faceW = CustomCape.FACE_WIDTH * CELL, faceH = CustomCape.FACE_HEIGHT * CELL;
		if (!Ui.inside(mouseX, mouseY, x0, y0, faceW, faceH)) return false;
		int tx = (int) ((mouseX - x0) / CELL);
		int ty = (int) ((mouseY - y0) / CELL);
		CustomCape.setFacePixel(front, tx, ty, activeColor == 0 ? 0 : (0xFF000000 | activeColor));
		CustomCape.upload();
		return true;
	}

	//? if >=26.1 {
	@Override
	public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
		if (event.button() == InputConstants.MOUSE_BUTTON_LEFT) {
			if (click(event.x(), event.y())) return true;
			if (paintAt(event.x(), event.y())) {
				painting = true;
				return true;
			}
		}
		return super.mouseClicked(event, doubleClick);
	}

	@Override
	public boolean mouseDragged(MouseButtonEvent event, double dragX, double dragY) {
		if (painting && paintAt(event.x(), event.y())) return true;
		return super.mouseDragged(event, dragX, dragY);
	}

	@Override
	public boolean mouseReleased(MouseButtonEvent event) {
		painting = false;
		return super.mouseReleased(event);
	}
	//?} else {
	/*@Override
	public boolean mouseClicked(double mouseX, double mouseY, int button) {
		if (button == InputConstants.MOUSE_BUTTON_LEFT) {
			if (click(mouseX, mouseY)) return true;
			if (paintAt(mouseX, mouseY)) {
				painting = true;
				return true;
			}
		}
		return super.mouseClicked(mouseX, mouseY, button);
	}

	@Override
	public boolean mouseDragged(double mouseX, double mouseY, int button, double dragX, double dragY) {
		if (painting && paintAt(mouseX, mouseY)) return true;
		return super.mouseDragged(mouseX, mouseY, button, dragX, dragY);
	}

	@Override
	public boolean mouseReleased(double mouseX, double mouseY, int button) {
		painting = false;
		return super.mouseReleased(mouseX, mouseY, button);
	}
	*///?}

	private boolean click(double mouseX, double mouseY) {
		for (Hit hit : List.copyOf(hits)) {
			if (Ui.inside(mouseX, mouseY, hit.x, hit.y, hit.w, hit.h)) {
				hit.action.run();
				return true;
			}
		}
		return false;
	}

	@Override
	public void onClose() {
		Mc.setScreen(minecraft, parent);
	}

	@Override
	public void removed() {
		CustomCape.save();
	}
}
