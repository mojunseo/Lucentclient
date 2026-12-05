package io.github.mojunseo.lucentclient.client.gui;

import io.github.mojunseo.lucentclient.client.compat.Mc;
import com.mojang.blaze3d.platform.InputConstants;
import io.github.mojunseo.lucentclient.client.gui.ui.Theme;
import io.github.mojunseo.lucentclient.client.gui.ui.Ui;
import io.github.mojunseo.lucentclient.client.module.ModuleManager;
import io.github.mojunseo.lucentclient.client.module.Waypoint;
import io.github.mojunseo.lucentclient.client.module.WaypointModule;
//? if >=26.1 {
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.input.MouseButtonEvent;
//?} else {
/*import io.github.mojunseo.lucentclient.client.compat.GuiGraphicsExtractor;
*///?}
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;
//? if >=26.1 {
import org.jspecify.annotations.Nullable;
//?} else {
/*import org.jetbrains.annotations.Nullable;
*///?}

import java.util.ArrayList;
import java.util.List;

/**
 * A focused screen for managing waypoints — add one at the player's position, cycle its color,
 * hide/show it, or delete it — opened with its own keybind instead of living only inside the
 * main module's settings page. Drawn by hand like {@link LucentMenuScreen}: clickable areas are
 * collected while drawing and checked on click.
 */
public class WaypointsScreen extends Screen {
	private static final int ROW_HEIGHT = 22;
	private static final int PAD = 14;
	private static final int SWATCH = 8;

	private record Hit(int x, int y, int w, int h, Runnable action) {
	}

	private final @Nullable Screen parent;
	private final List<Hit> hits = new ArrayList<>();
	private float scroll;
	private float scrollTarget;
	private float maxScroll;
	private int scrollX, scrollY, scrollW, scrollH;

	public WaypointsScreen(@Nullable Screen parent) {
		super(Component.translatable("screen.lucentclient.waypoints"));
		this.parent = parent;
	}

	private void hit(int x, int y, int w, int h, Runnable action) {
		hits.add(new Hit(x, y, w, h, action));
	}

	/** Adds a hit area inside the scrolled list, clipped to the visible part. */
	private void scrolledHit(int x, int y, int w, int h, Runnable action) {
		int top = Math.max(y, scrollY);
		int bottom = Math.min(y + h, scrollY + scrollH);
		if (bottom > top) hit(x, top, w, bottom - top, action);
	}

	private boolean hovered(int mouseX, int mouseY, int x, int y, int w, int h) {
		return Ui.inside(mouseX, mouseY, x, y, w, h) && Ui.inside(mouseX, mouseY, scrollX, scrollY, scrollW, scrollH);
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
		scroll += (scrollTarget - scroll) * 0.35F;

		int pw = Math.min(width - 24, 360);
		int ph = Math.min(height - 24, 280);
		int px = (width - pw) / 2;
		int py = (height - ph) / 2;

		graphics.fill(0, 0, width, height, Theme.BACKDROP);
		Ui.box(graphics, px - 1, py - 1, pw + 2, ph + 2, Theme.SLATE, Theme.SEAM);

		int cx = px + PAD;
		int cw = pw - PAD * 2;
		Ui.text(graphics, font, title.getString(), cx, py + PAD, Theme.CALCITE, 2);

		int top = py + 44;
		graphics.fill(cx, top - 1, cx + cw, top, Theme.SEAM);

		WaypointModule module = ModuleManager.WAYPOINTS;
		int y0 = beginScroll(graphics, cx - 6, top, cw + 12, py + ph - PAD - top);
		int y = extractAddRow(graphics, mouseX, mouseY, module, cx, y0, cw);
		List<Waypoint> waypoints = module.waypoints();
		for (int i = 0; i < waypoints.size(); i++) {
			extractWaypointRow(graphics, mouseX, mouseY, module, i, cx, y + i * ROW_HEIGHT, cw);
		}
		endScroll(graphics, (y - y0) + waypoints.size() * ROW_HEIGHT);
	}

	private int beginScroll(GuiGraphicsExtractor graphics, int x, int y, int w, int h) {
		scrollX = x;
		scrollY = y;
		scrollW = w;
		scrollH = h;
		graphics.enableScissor(x, y, x + w, y + h);
		return y - Math.round(scroll);
	}

	private void endScroll(GuiGraphicsExtractor graphics, int contentHeight) {
		graphics.disableScissor();
		maxScroll = Math.max(0, contentHeight - scrollH);
		scrollTarget = Mth.clamp(scrollTarget, 0, maxScroll);
		if (maxScroll > 0) {
			int barH = Math.max(12, scrollH * scrollH / contentHeight);
			int barY = scrollY + Math.round((scrollH - barH) * (scroll / maxScroll));
			graphics.fill(scrollX + scrollW + 3, barY, scrollX + scrollW + 5, barY + barH, Theme.SEAM);
		}
	}

	/** The "add waypoint here" row. Returns the y just past it. */
	private int extractAddRow(GuiGraphicsExtractor graphics, int mouseX, int mouseY, WaypointModule module, int cx, int y, int cw) {
		Component add = Component.translatable("screen.lucentclient.waypoints.add");
		boolean hovered = hovered(mouseX, mouseY, cx - 6, y, cw + 12, ROW_HEIGHT);
		if (hovered) graphics.fill(cx - 6, y, cx + cw + 6, y + ROW_HEIGHT, Theme.SEAM);
		graphics.text(font, add, cx, y + (ROW_HEIGHT - 8) / 2, hovered ? Theme.CALCITE : Theme.TUFF, false);
		scrolledHit(cx - 6, y, cw + 12, ROW_HEIGHT, () -> {
			module.addAtPlayer(minecraft);
			ModuleManager.save();
		});
		return y + ROW_HEIGHT;
	}

	/** One row: color swatch (click cycles color), name, a visibility lamp, and a delete "×". */
	private void extractWaypointRow(GuiGraphicsExtractor graphics, int mouseX, int mouseY, WaypointModule module, int index, int cx, int y, int cw) {
		Waypoint waypoint = module.waypoints().get(index);
		boolean hovered = hovered(mouseX, mouseY, cx - 6, y, cw + 12, ROW_HEIGHT);
		if (hovered) graphics.fill(cx - 6, y, cx + cw + 6, y + ROW_HEIGHT, Theme.SEAM);

		int swatchY = y + (ROW_HEIGHT - SWATCH) / 2;
		graphics.fill(cx, swatchY, cx + SWATCH, swatchY + SWATCH, waypoint.color());
		scrolledHit(cx - 2, y, SWATCH + 4, ROW_HEIGHT, () -> {
			module.cycleColor(index);
			ModuleManager.save();
		});

		int visibleX = cx + cw - Ui.LAMP_SIZE;
		int deleteX = visibleX - 18;
		int textY = y + (ROW_HEIGHT - 8) / 2;
		int nameWidth = deleteX - (cx + SWATCH + 6) - 6;
		graphics.text(font, Ui.ellipsize(font, waypoint.name(), nameWidth), cx + SWATCH + 6, textY, Theme.CALCITE, false);

		Component delete = Component.literal("×");
		boolean deleteHovered = hovered(mouseX, mouseY, deleteX - 4, y, 14, ROW_HEIGHT);
		graphics.text(font, delete, deleteX, textY, deleteHovered ? Theme.CALCITE : Theme.TUFF, false);
		scrolledHit(deleteX - 4, y, 14, ROW_HEIGHT, () -> {
			module.remove(index);
			ModuleManager.save();
		});

		Ui.lamp(graphics, visibleX, y + (ROW_HEIGHT - Ui.LAMP_SIZE) / 2, waypoint.visible() ? 1.0F : 0.0F, 1.0F);
		scrolledHit(visibleX - 4, y, Ui.LAMP_SIZE + 4, ROW_HEIGHT, () -> {
			module.toggleVisible(index);
			ModuleManager.save();
		});
	}

	//? if >=26.1 {
	@Override
	public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
		if (event.button() == InputConstants.MOUSE_BUTTON_LEFT && click(event.x(), event.y())) return true;
		return super.mouseClicked(event, doubleClick);
	}
	//?} else {
	/*@Override
	public boolean mouseClicked(double mouseX, double mouseY, int button) {
		if (button == InputConstants.MOUSE_BUTTON_LEFT && click(mouseX, mouseY)) return true;
		return super.mouseClicked(mouseX, mouseY, button);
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
	public boolean mouseScrolled(double x, double y, double scrollX, double scrollY) {
		scrollTarget = Mth.clamp(scrollTarget - (float) scrollY * 20.0F, 0, maxScroll);
		return true;
	}

	@Override
	public void onClose() {
		Mc.setScreen(minecraft, parent);
	}

	@Override
	public void removed() {
		ModuleManager.save();
	}
}
