package io.github.mojunseo.lucentclient.client.gui;

import io.github.mojunseo.lucentclient.client.compat.Mc;
import com.mojang.blaze3d.platform.InputConstants;
import io.github.mojunseo.lucentclient.LucentClient;
import io.github.mojunseo.lucentclient.client.cosmetic.Cosmetic;
import io.github.mojunseo.lucentclient.client.cosmetic.CosmeticType;
import io.github.mojunseo.lucentclient.client.cosmetic.Cosmetics;
import io.github.mojunseo.lucentclient.client.cosmetic.CosmeticsManager;
import io.github.mojunseo.lucentclient.client.gui.ui.Animations;
import io.github.mojunseo.lucentclient.client.gui.ui.PlayerPreview;
import io.github.mojunseo.lucentclient.client.gui.ui.Theme;
import io.github.mojunseo.lucentclient.client.gui.ui.Ui;
import io.github.mojunseo.lucentclient.client.module.Category;
import io.github.mojunseo.lucentclient.client.module.HudModule;
import io.github.mojunseo.lucentclient.client.module.Module;
import io.github.mojunseo.lucentclient.client.module.ModuleManager;
import io.github.mojunseo.lucentclient.client.module.Waypoint;
import io.github.mojunseo.lucentclient.client.module.WaypointModule;
import io.github.mojunseo.lucentclient.client.module.setting.BooleanSetting;
import io.github.mojunseo.lucentclient.client.module.setting.ChoiceSetting;
import io.github.mojunseo.lucentclient.client.module.setting.ColorSetting;
import io.github.mojunseo.lucentclient.client.module.setting.NumberSetting;
import io.github.mojunseo.lucentclient.client.module.setting.Setting;
import net.fabricmc.loader.api.FabricLoader;
//? if >=26.1 {
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.input.MouseButtonEvent;
//?} else {
/*import io.github.mojunseo.lucentclient.client.compat.GuiGraphicsExtractor;
*///?}
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;
//? if >=26.1 {
import net.minecraft.util.Util;
//?} else {
/*import net.minecraft.Util;
*///?}
//? if >=26.1 {
import org.jspecify.annotations.Nullable;
//?} else {
/*import org.jetbrains.annotations.Nullable;
*///?}

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * The Lucent Client menu. Modules and cosmetics are plain rows, each with a redstone lamp that is
 * lit when the row is on. Everything is drawn by hand; clickable areas are collected while drawing
 * and checked on click.
 */
public class LucentMenuScreen extends Screen implements HudPreviewScreen {
	private static final int SIDEBAR_WIDTH = 96;
	private static final int ROW_HEIGHT = 22;
	private static final int CATEGORY_HEIGHT = 18;
	private static final int PAD = 14;
	private static final long FADE_MS = 120;
	/** On open, lit lamps switch on one after another, this far apart. */
	private static final long LAMP_STAGGER_MS = 45;

	private enum Tab {
		MODULES,
		COSMETICS
	}

	private record Hit(int x, int y, int w, int h, Runnable action) {
	}

	private final Animations animations = new Animations();
	private final List<Hit> hits = new ArrayList<>();
	private final long openedAt = Util.getMillis();
	private final String version = FabricLoader.getInstance().getModContainer(LucentClient.MOD_ID)
			.map(mod -> mod.getMetadata().getVersion().getFriendlyString()).orElse("");

	private Tab tab = Tab.MODULES;
	/** The module whose settings are open, or null for the module list. */
	private @Nullable Module settingsModule;
	private @Nullable NumberSetting draggingSlider;
	private int sliderX, sliderW;
	/** Mouse x of the click being handled, for controls that care where they were clicked. */
	private double clickX;
	private CosmeticType cosmeticType = CosmeticType.CAPE;
	private float scroll;
	private float scrollTarget;
	private float maxScroll;
	private int scrollX, scrollY, scrollW, scrollH;

	private float previewYaw = 200.0F;
	private boolean draggingPreview;
	private int previewX, previewY, previewW, previewH;
	private long lastFrame = Util.getMillis();
	private long now;
	private float alpha = 1.0F;

	public LucentMenuScreen() {
		super(Component.translatable("screen.lucentclient.menu"));
	}

	private int color(int argb) {
		return Ui.withAlpha(argb, alpha);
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

	/** Lamp brightness for a row, including the staggered switch-on when the menu opens. */
	private float lamp(String key, boolean on, int order) {
		boolean lit = on && now - openedAt > 80 + order * LAMP_STAGGER_MS;
		return animations.get("lamp_" + key, lit);
	}

	private void setTab(Tab tab) {
		settingsModule = null;
		if (this.tab == tab) return;
		this.tab = tab;
		scroll = scrollTarget = 0;
	}

	/** Opens the cosmetics tab (used by the development self-test). */
	public void showCosmetics() {
		setTab(Tab.COSMETICS);
	}

	/** Opens a module's settings (used by the development self-test). */
	public void showSettings(Module module) {
		setTab(Tab.MODULES);
		openSettings(module);
	}

	private void openSettings(@Nullable Module module) {
		settingsModule = module;
		scroll = scrollTarget = 0;
	}

	//? if >=26.1 {
	@Override
	public void extractRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {
		super.extractRenderState(graphics, mouseX, mouseY, partialTick);
		extractContent(graphics, mouseX, mouseY);
	}
	//?} else {
	/*// There is no extractRenderState split before 26.1: super.render() gives the default
	// background and widgets, matching the lack of an extractBackground override here.
	@Override
	public void render(net.minecraft.client.gui.GuiGraphics guiGraphics, int mouseX, int mouseY, float partialTick) {
		super.render(guiGraphics, mouseX, mouseY, partialTick);
		extractContent(new GuiGraphicsExtractor(guiGraphics), mouseX, mouseY);
	}
	*///?}

	private void extractContent(GuiGraphicsExtractor graphics, int mouseX, int mouseY) {
		animations.frame();
		hits.clear();
		now = Util.getMillis();
		alpha = Mth.clamp((now - openedAt) / (float) FADE_MS, 0.0F, 1.0F);
		scroll += (scrollTarget - scroll) * 0.35F;
		if (!draggingPreview) previewYaw += (now - lastFrame) * 0.03F;
		lastFrame = now;

		int pw = Math.min(width - 24, 460);
		int ph = Math.min(height - 24, 280);
		int px = (width - pw) / 2;
		int py = (height - ph) / 2;

		graphics.fill(0, 0, width, height, color(Theme.BACKDROP));
		Ui.box(graphics, px - 1, py - 1, pw + 2, ph + 2, color(Theme.SLATE), color(Theme.SEAM));
		graphics.fill(px, py, px + SIDEBAR_WIDTH, py + ph, color(Theme.DEEPSLATE));

		extractSidebar(graphics, mouseX, mouseY, px, py, ph);

		int cx = px + SIDEBAR_WIDTH + PAD;
		int cw = pw - SIDEBAR_WIDTH - PAD * 2;
		switch (tab) {
			case MODULES -> {
				if (settingsModule != null) {
					extractSettings(graphics, mouseX, mouseY, settingsModule, cx, py, cw, ph);
				} else {
					extractModules(graphics, mouseX, mouseY, cx, py, cw, ph);
				}
			}
			case COSMETICS -> extractCosmetics(graphics, mouseX, mouseY, cx, py, cw, ph);
		}
	}

	private void extractSidebar(GuiGraphicsExtractor graphics, int mouseX, int mouseY, int px, int py, int ph) {
		Ui.text(graphics, font, "Lucent", px + PAD, py + PAD, color(Theme.CALCITE), 2);

		int y = py + 52;
		y = sidebarItem(graphics, mouseX, mouseY, px, y, Component.translatable("screen.lucentclient.tab.modules"),
				tab == Tab.MODULES, () -> setTab(Tab.MODULES));
		y = sidebarItem(graphics, mouseX, mouseY, px, y, Component.translatable("screen.lucentclient.tab.cosmetics"),
				tab == Tab.COSMETICS, () -> setTab(Tab.COSMETICS));
		sidebarItem(graphics, mouseX, mouseY, px, y, Component.translatable("screen.lucentclient.hud_edit"),
				false, () -> Mc.setScreen(minecraft, new HudEditScreen(this)));

		graphics.text(font, version, px + PAD, py + ph - PAD - 8, color(Theme.SEAM), false);
	}

	private int sidebarItem(GuiGraphicsExtractor graphics, int mouseX, int mouseY, int px, int y, Component label,
			boolean active, Runnable action) {
		int h = 18;
		boolean hovered = Ui.inside(mouseX, mouseY, px, y, SIDEBAR_WIDTH, h);
		if (active) {
			graphics.fill(px, y, px + SIDEBAR_WIDTH, y + h, color(Theme.SLATE));
		} else if (hovered) {
			graphics.fill(px, y, px + SIDEBAR_WIDTH, y + h, color(0xFF26272D));
		}
		int textColor = active ? Theme.CALCITE : hovered ? Ui.lerpColor(Theme.TUFF, Theme.CALCITE, 0.5F) : Theme.TUFF;
		graphics.text(font, label, px + PAD, y + 5, color(textColor), false);
		hit(px, y, SIDEBAR_WIDTH, h, action);
		return y + h;
	}

	private void extractTitle(GuiGraphicsExtractor graphics, int cx, int py, Component title, @Nullable Component note) {
		Ui.text(graphics, font, title.getString(), cx, py + PAD, color(Theme.CALCITE), 2);
		if (note != null) {
			graphics.text(font, note, cx, py + PAD + 22, color(Theme.TUFF), false);
		}
	}

	/** Starts the scrollable list; returns the y to draw at, already offset by the scroll. */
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
			graphics.fill(scrollX + scrollW + 3, barY, scrollX + scrollW + 5, barY + barH, color(Theme.SEAM));
		}
	}

	// --- Modules ------------------------------------------------------------------------------

	private void extractModules(GuiGraphicsExtractor graphics, int mouseX, int mouseY, int cx, int py, int cw, int ph) {
		List<Module> modules = ModuleManager.modules();
		long enabled = modules.stream().filter(Module::isEnabled).count();
		extractTitle(graphics, cx, py, Component.translatable("screen.lucentclient.tab.modules"),
				Component.translatable("screen.lucentclient.modules.enabled", enabled));

		int nameColumn = 0;
		for (Module module : modules) nameColumn = Math.max(nameColumn, font.width(module.name()));
		nameColumn += 16;

		int top = py + 56;
		graphics.fill(cx, top - 1, cx + cw, top, color(Theme.SEAM));
		int y0 = beginScroll(graphics, cx - 6, top, cw + 12, py + ph - PAD - top);
		int y = y0;
		int order = 0;
		for (Category category : Category.values()) {
			List<Module> inCategory = modules.stream().filter(module -> module.category() == category).toList();
			if (inCategory.isEmpty()) continue;
			// Category name, then its modules.
			graphics.text(font, category.displayName(), cx, y + (CATEGORY_HEIGHT - 8) / 2 + 2, color(Theme.TUFF), false);
			y += CATEGORY_HEIGHT;
			for (Module module : inCategory) {
				extractModuleRow(graphics, mouseX, mouseY, module, cx, y, cw, nameColumn, order++);
				y += ROW_HEIGHT;
			}
		}
		endScroll(graphics, y - y0);
	}

	private void extractModuleRow(GuiGraphicsExtractor graphics, int mouseX, int mouseY, Module module, int cx, int y, int cw, int nameColumn, int order) {
		boolean hovered = hovered(mouseX, mouseY, cx - 6, y, cw + 12, ROW_HEIGHT);
		if (hovered) graphics.fill(cx - 6, y, cx + cw + 6, y + ROW_HEIGHT, color(Theme.SEAM));

		int textY = y + (ROW_HEIGHT - 8) / 2;
		graphics.text(font, module.name(), cx, textY, color(Theme.CALCITE), false);
		String description = Component.translatable("module.lucentclient." + module.id() + ".desc").getString();
		int descriptionWidth = cw - nameColumn - Ui.LAMP_SIZE - 24;
		graphics.text(font, Ui.ellipsize(font, description, descriptionWidth), cx + nameColumn, textY, color(Theme.TUFF), false);
		// "›" marks that the row opens the module's settings.
		graphics.text(font, "›", cx + cw - Ui.LAMP_SIZE - 12, textY, color(hovered ? Theme.CALCITE : Theme.SEAM), false);
		int lampX = cx + cw - Ui.LAMP_SIZE;
		Ui.lamp(graphics, lampX, y + (ROW_HEIGHT - Ui.LAMP_SIZE) / 2, lamp(module.id(), module.isEnabled(), order), alpha);

		scrolledHit(lampX - 5, y, Ui.LAMP_SIZE + 11, ROW_HEIGHT, () -> {
			module.setEnabled(!module.isEnabled());
			ModuleManager.save();
		});
		scrolledHit(cx - 6, y, cw + 12, ROW_HEIGHT, () -> openSettings(module));
	}


	// --- Module settings ----------------------------------------------------------------------

	private static final int SLIDER_WIDTH = 110;
	private static final int PREVIEW_HEIGHT = 58;

	private void extractSettings(GuiGraphicsExtractor graphics, int mouseX, int mouseY, Module module, int cx, int py, int cw, int ph) {
		Ui.text(graphics, font, module.name().getString(), cx, py + PAD, color(Theme.CALCITE), 2);
		Component back = Component.translatable("screen.lucentclient.settings.back");
		int backY = py + PAD + 22;
		boolean backHovered = Ui.inside(mouseX, mouseY, cx - 2, backY - 3, font.width(back) + 4, 14);
		graphics.text(font, back, cx, backY, color(backHovered ? Theme.CALCITE : Theme.TUFF), false);
		hit(cx - 2, backY - 3, font.width(back) + 4, 14, () -> openSettings(null));

		// The module's own lamp, top right.
		int lampX = cx + cw - Ui.LAMP_SIZE;
		Ui.lamp(graphics, lampX, py + PAD + 3, lamp(module.id(), module.isEnabled(), 0), alpha);
		hit(lampX - 4, py + PAD - 1, Ui.LAMP_SIZE + 8, Ui.LAMP_SIZE + 8, () -> {
			module.setEnabled(!module.isEnabled());
			ModuleManager.save();
		});

		int top = py + 56;
		graphics.fill(cx, top - 1, cx + cw, top, color(Theme.SEAM));
		if (module instanceof HudModule hud) {
			// Live preview of the HUD element with the current settings.
			graphics.fill(cx, top, cx + cw, top + PREVIEW_HEIGHT, color(Theme.DEEPSLATE));
			graphics.enableScissor(cx, top, cx + cw, top + PREVIEW_HEIGHT);
			if (alpha >= 1.0F) {
				hud.extractAt(minecraft, graphics, cx + (cw - hud.scaledWidth(minecraft)) / 2,
						top + (PREVIEW_HEIGHT - hud.scaledHeight(minecraft)) / 2);
			}
			graphics.disableScissor();
			top += PREVIEW_HEIGHT + 4;
		}

		List<Setting<?>> settings = module.settings();
		int y0 = beginScroll(graphics, cx - 6, top, cw + 12, py + ph - PAD - top);
		int listTop = y0;
		if (module instanceof WaypointModule waypointModule) {
			listTop = extractWaypointRows(graphics, mouseX, mouseY, waypointModule, cx, y0, cw);
		}
		for (int i = 0; i < settings.size(); i++) {
			extractSettingRow(graphics, mouseX, mouseY, settings.get(i), cx, listTop + i * ROW_HEIGHT, cw, i);
		}
		// Reset, after the last setting.
		int resetY = listTop + settings.size() * ROW_HEIGHT + 6;
		Component reset = Component.translatable("screen.lucentclient.settings.reset");
		boolean resetHovered = hovered(mouseX, mouseY, cx - 2, resetY, font.width(reset) + 4, 14);
		graphics.text(font, reset, cx, resetY + 3, color(resetHovered ? Theme.CALCITE : Theme.TUFF), false);
		scrolledHit(cx - 2, resetY, font.width(reset) + 4, 14, () -> {
			for (Setting<?> setting : module.settings()) setting.reset();
			ModuleManager.save();
		});
		endScroll(graphics, (listTop - y0) + settings.size() * ROW_HEIGHT + 26);
	}

	// --- Waypoints ------------------------------------------------------------------------------

	/** The "add waypoint here" row, then one row per waypoint. Returns the y just past them. */
	private int extractWaypointRows(GuiGraphicsExtractor graphics, int mouseX, int mouseY, WaypointModule module, int cx, int y, int cw) {
		Component add = Component.translatable("screen.lucentclient.waypoints.add");
		boolean addHovered = hovered(mouseX, mouseY, cx - 6, y, cw + 12, ROW_HEIGHT);
		if (addHovered) graphics.fill(cx - 6, y, cx + cw + 6, y + ROW_HEIGHT, color(Theme.SEAM));
		graphics.text(font, add, cx, y + (ROW_HEIGHT - 8) / 2, color(addHovered ? Theme.CALCITE : Theme.TUFF), false);
		scrolledHit(cx - 6, y, cw + 12, ROW_HEIGHT, () -> {
			module.addAtPlayer(minecraft);
			ModuleManager.save();
		});
		y += ROW_HEIGHT;

		List<Waypoint> waypoints = module.waypoints();
		int swatch = 8;
		for (int i = 0; i < waypoints.size(); i++) {
			Waypoint waypoint = waypoints.get(i);
			int rowY = y + i * ROW_HEIGHT;
			boolean hovered = hovered(mouseX, mouseY, cx - 6, rowY, cw + 12, ROW_HEIGHT);
			if (hovered) graphics.fill(cx - 6, rowY, cx + cw + 6, rowY + ROW_HEIGHT, color(Theme.SEAM));

			int swatchY = rowY + (ROW_HEIGHT - swatch) / 2;
			graphics.fill(cx, swatchY, cx + swatch, swatchY + swatch, color(waypoint.color()));
			int index = i;
			scrolledHit(cx - 2, rowY, swatch + 4, ROW_HEIGHT, () -> {
				module.cycleColor(index);
				ModuleManager.save();
			});

			int textY = rowY + (ROW_HEIGHT - 8) / 2;
			int nameWidth = cw - swatch - 10 - 16;
			graphics.text(font, Ui.ellipsize(font, waypoint.name(), nameWidth), cx + swatch + 6, textY, color(Theme.CALCITE), false);

			Component delete = Component.literal("×");
			int deleteX = cx + cw - 10;
			boolean deleteHovered = hovered(mouseX, mouseY, deleteX - 4, rowY, 14, ROW_HEIGHT);
			graphics.text(font, delete, deleteX, textY, color(deleteHovered ? Theme.CALCITE : Theme.TUFF), false);
			scrolledHit(deleteX - 4, rowY, 14, ROW_HEIGHT, () -> {
				module.remove(index);
				ModuleManager.save();
			});
		}
		return y + waypoints.size() * ROW_HEIGHT;
	}

	private void extractSettingRow(GuiGraphicsExtractor graphics, int mouseX, int mouseY, Setting<?> setting, int cx, int y, int cw, int order) {
		boolean hovered = hovered(mouseX, mouseY, cx - 6, y, cw + 12, ROW_HEIGHT);
		if (hovered) graphics.fill(cx - 6, y, cx + cw + 6, y + ROW_HEIGHT, color(Theme.SEAM));
		int textY = y + (ROW_HEIGHT - 8) / 2;
		graphics.text(font, setting.name(), cx, textY, color(Theme.CALCITE), false);
		int right = cx + cw;

		switch (setting) {
			case BooleanSetting toggle -> {
				Ui.lamp(graphics, right - Ui.LAMP_SIZE, y + (ROW_HEIGHT - Ui.LAMP_SIZE) / 2,
						lamp(settingsModule.id() + "_" + toggle.id(), toggle.enabled(), order), alpha);
				scrolledHit(cx - 6, y, cw + 12, ROW_HEIGHT, toggle::toggle);
			}
			case NumberSetting number -> {
				String value = number.display();
				int valueW = 34;
				graphics.text(font, value, right - font.width(value), textY, color(Theme.TUFF), false);
				int trackX = right - valueW - SLIDER_WIDTH;
				int trackY = y + ROW_HEIGHT / 2;
				int knobX = trackX + (int) Math.round(number.fraction() * (SLIDER_WIDTH - 4));
				graphics.fill(trackX, trackY - 1, trackX + SLIDER_WIDTH, trackY + 1, color(Theme.DEEPSLATE));
				graphics.fill(trackX, trackY - 1, knobX + 2, trackY + 1, color(Theme.TUFF));
				graphics.fill(knobX, trackY - 5, knobX + 4, trackY + 5, color(Theme.CALCITE));
				scrolledHit(trackX - 4, y, SLIDER_WIDTH + 8, ROW_HEIGHT, () -> {
					draggingSlider = number;
					sliderX = trackX;
					sliderW = SLIDER_WIDTH;
					number.setFraction((clickX - trackX) / SLIDER_WIDTH);
				});
			}
			case ChoiceSetting choice -> {
				String value = choice.display().getString();
				int valueX = right - font.width(value) - 10;
				graphics.text(font, "‹", valueX - 10, textY, color(Theme.TUFF), false);
				graphics.text(font, value, valueX, textY, color(Theme.CALCITE), false);
				graphics.text(font, "›", right - 4, textY, color(Theme.TUFF), false);
				scrolledHit(valueX - 14, y, 14, ROW_HEIGHT, () -> choice.cycle(-1));
				scrolledHit(cx - 6, y, cw + 12, ROW_HEIGHT, () -> choice.cycle(1));
			}
			case ColorSetting colorSetting -> {
				int swatch = 7;
				int step = swatch + 2;
				int x0 = right - ColorSetting.DYES.length * step + 2;
				int sy = y + (ROW_HEIGHT - swatch) / 2;
				for (int i = 0; i < ColorSetting.DYES.length; i++) {
					int dye = ColorSetting.DYES[i];
					int sx = x0 + i * step;
					if (dye == colorSetting.argb()) graphics.outline(sx - 1, sy - 1, swatch + 2, swatch + 2, color(Theme.CALCITE));
					graphics.fill(sx, sy, sx + swatch, sy + swatch, color(dye));
					scrolledHit(sx - 1, y, step, ROW_HEIGHT, () -> colorSetting.set(dye));
				}
			}
			default -> {
			}
		}
	}

	// --- Cosmetics ----------------------------------------------------------------------------

	private void extractCosmetics(GuiGraphicsExtractor graphics, int mouseX, int mouseY, int cx, int py, int cw, int ph) {
		extractTitle(graphics, cx, py, Component.translatable("screen.lucentclient.tab.cosmetics"), null);

		// The preview stage takes the right part of the panel, edge to edge.
		int listW = Math.min(150, cw / 2);
		previewX = cx + listW + PAD;
		previewY = py;
		previewW = cx + cw + PAD - previewX;
		previewH = ph;
		graphics.fill(previewX, previewY, previewX + previewW, previewY + previewH, color(Theme.DEEPSLATE));

		// Slot switcher: plain words, the current one underlined.
		int tabY = py + 40;
		int tabX = cx;
		for (CosmeticType type : CosmeticType.values()) {
			Component label = type.displayName();
			int w = font.width(label);
			boolean active = type == cosmeticType;
			boolean hovered = Ui.inside(mouseX, mouseY, tabX - 2, tabY - 3, w + 4, 14);
			int textColor = active ? Theme.CALCITE : hovered ? Ui.lerpColor(Theme.TUFF, Theme.CALCITE, 0.5F) : Theme.TUFF;
			graphics.text(font, label, tabX, tabY, color(textColor), false);
			if (active) graphics.fill(tabX, tabY + 10, tabX + w, tabY + 11, color(Theme.CALCITE));
			hit(tabX - 2, tabY - 3, w + 4, 14, () -> {
				if (cosmeticType != type) {
					cosmeticType = type;
					scroll = scrollTarget = 0;
				}
			});
			tabX += w + 10;
		}

		List<@Nullable Cosmetic> options = new ArrayList<>();
		options.add(null);
		options.addAll(Cosmetics.ofType(cosmeticType));
		int top = py + 58;
		graphics.fill(cx, top - 1, cx + listW, top, color(Theme.SEAM));
		int y0 = beginScroll(graphics, cx - 6, top, listW + 6, py + ph - PAD - top);
		String equipped = CosmeticsManager.local().id(cosmeticType);
		for (int i = 0; i < options.size(); i++) {
			Cosmetic cosmetic = options.get(i);
			String id = cosmetic == null ? null : cosmetic.id();
			int y = y0 + i * ROW_HEIGHT;
			if (hovered(mouseX, mouseY, cx - 6, y, listW + 6, ROW_HEIGHT)) {
				graphics.fill(cx - 6, y, cx + listW, y + ROW_HEIGHT, color(Theme.SEAM));
			}
			boolean editable = cosmeticType == CosmeticType.CAPE && "custom".equals(id);
			int lampX = cx + listW - Ui.LAMP_SIZE - 4;
			int editX = editable ? lampX - 14 : lampX;
			Component name = cosmetic == null ? Component.translatable("cosmetic.lucentclient.none") : cosmetic.displayName();
			graphics.text(font, Ui.ellipsize(font, name.getString(), editX - cx - 4), cx, y + (ROW_HEIGHT - 8) / 2,
					color(Theme.CALCITE), false);
			if (editable) {
				boolean editHovered = hovered(mouseX, mouseY, editX - 2, y, 14, ROW_HEIGHT);
				graphics.text(font, "✎", editX, y + (ROW_HEIGHT - 8) / 2,
						color(editHovered ? Theme.CALCITE : Theme.TUFF), false);
				scrolledHit(editX - 2, y, 14, ROW_HEIGHT, () -> Mc.setScreen(minecraft, new CapeEditorScreen(this)));
			}
			float lit = lamp(cosmeticType.id() + "_" + id, Objects.equals(equipped, id), i);
			Ui.lamp(graphics, lampX, y + (ROW_HEIGHT - Ui.LAMP_SIZE) / 2, lit, alpha);
			scrolledHit(cx - 6, y, listW + 6, ROW_HEIGHT,
					() -> CosmeticsManager.setLocal(CosmeticsManager.local().with(cosmeticType, id)));
		}
		endScroll(graphics, options.size() * ROW_HEIGHT);

		extractPreview(graphics);
	}

	private void extractPreview(GuiGraphicsExtractor graphics) {
		int centerX = previewX + previewW / 2;
		LocalPlayer player = minecraft.player;
		if (player == null) {
			graphics.centeredText(font, Component.translatable("screen.lucentclient.cosmetics.no_preview"),
					centerX, previewY + previewH / 2, color(Theme.TUFF));
			return;
		}
		int ground = previewY + previewH - 34;
		int size = Math.min(previewW, previewH) * 2 / 5;
		// A floor for the player to stand on.
		graphics.fill(previewX + 18, ground, previewX + previewW - 18, ground + 1, color(Theme.SEAM));
		if (alpha >= 1.0F) {
			PlayerPreview.extract(graphics, player, previewX, previewY + 8, previewX + previewW, ground + 4, size, previewYaw);
		}
		graphics.centeredText(font, Component.translatable("screen.lucentclient.cosmetics.drag_hint"),
				centerX, previewY + previewH - 20, color(Theme.TUFF));
	}

	// --- Input --------------------------------------------------------------------------------

	//? if >=26.1 {
	@Override
	public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
		if (event.button() != InputConstants.MOUSE_BUTTON_LEFT) return super.mouseClicked(event, doubleClick);
		if (click(event.x(), event.y())) return true;
		return super.mouseClicked(event, doubleClick);
	}

	@Override
	public boolean mouseDragged(MouseButtonEvent event, double dragX, double dragY) {
		if (drag(event.x(), dragX, dragY)) return true;
		return super.mouseDragged(event, dragX, dragY);
	}

	@Override
	public boolean mouseReleased(MouseButtonEvent event) {
		release();
		return super.mouseReleased(event);
	}
	//?} else {
	/*@Override
	public boolean mouseClicked(double mouseX, double mouseY, int button) {
		if (button != InputConstants.MOUSE_BUTTON_LEFT) return super.mouseClicked(mouseX, mouseY, button);
		if (click(mouseX, mouseY)) return true;
		return super.mouseClicked(mouseX, mouseY, button);
	}

	@Override
	public boolean mouseDragged(double mouseX, double mouseY, int button, double dragX, double dragY) {
		if (drag(mouseX, dragX, dragY)) return true;
		return super.mouseDragged(mouseX, mouseY, button, dragX, dragY);
	}

	@Override
	public boolean mouseReleased(double mouseX, double mouseY, int button) {
		release();
		return super.mouseReleased(mouseX, mouseY, button);
	}
	*///?}

	private boolean click(double mouseX, double mouseY) {
		clickX = mouseX;
		for (Hit hit : List.copyOf(hits)) {
			if (Ui.inside(mouseX, mouseY, hit.x, hit.y, hit.w, hit.h)) {
				hit.action.run();
				return true;
			}
		}
		if (tab == Tab.COSMETICS && Ui.inside(mouseX, mouseY, previewX, previewY, previewW, previewH)) {
			draggingPreview = true;
			return true;
		}
		return false;
	}

	private boolean drag(double mouseX, double dragX, double dragY) {
		if (draggingSlider != null) {
			draggingSlider.setFraction((mouseX - sliderX) / sliderW);
			return true;
		}
		if (draggingPreview) {
			previewYaw += (float) dragX * 2.0F;
			return true;
		}
		return false;
	}

	private void release() {
		draggingPreview = false;
		if (draggingSlider != null) {
			draggingSlider = null;
			ModuleManager.save();
		}
	}

	@Override
	public boolean mouseScrolled(double x, double y, double scrollX, double scrollY) {
		scrollTarget = Mth.clamp(scrollTarget - (float) scrollY * 20.0F, 0, maxScroll);
		return true;
	}

	@Override
	public void onClose() {
		// Esc steps back out of a module's settings before closing the menu.
		if (settingsModule != null) {
			openSettings(null);
		} else {
			super.onClose();
		}
	}

	@Override
	public void removed() {
		ModuleManager.save();
	}
}
