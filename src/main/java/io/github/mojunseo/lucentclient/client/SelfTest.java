package io.github.mojunseo.lucentclient.client;

import io.github.mojunseo.lucentclient.LucentClient;
import io.github.mojunseo.lucentclient.client.compat.Mc;
import io.github.mojunseo.lucentclient.client.cosmetic.CosmeticType;
import io.github.mojunseo.lucentclient.client.cosmetic.CosmeticsManager;
import io.github.mojunseo.lucentclient.client.cosmetic.PlayerCosmetics;
import io.github.mojunseo.lucentclient.client.gui.HudEditScreen;
import io.github.mojunseo.lucentclient.client.gui.LucentMenuScreen;
import io.github.mojunseo.lucentclient.client.module.Module;
import io.github.mojunseo.lucentclient.client.module.ModuleManager;
import net.minecraft.client.CameraType;
import net.minecraft.client.Minecraft;
import net.minecraft.client.Screenshot;
import net.minecraft.client.gui.screens.TitleScreen;
import net.minecraft.world.Difficulty;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.LevelSettings;
import net.minecraft.world.level.WorldDataConfiguration;
import net.minecraft.world.level.levelgen.WorldOptions;
import net.minecraft.world.level.levelgen.presets.WorldPresets;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Stream;

/**
 * Development self-test, enabled with -Dlucentclient.selfTest=<name>: creates a fresh world, turns
 * every module and a cosmetic of each kind on, takes screenshots of the HUD, the cosmetics from the
 * front and back, and every menu screen, then closes the game. Screenshots go to
 * run/screenshots/selftest-<name>-<step>.png.
 */
final class SelfTest {
	private static final String NAME = System.getProperty("lucentclient.selfTest");
	private static final String WORLD = "lucent-selftest";

	private record Step(int at, String shot, Runnable action) {
	}

	/** "true" for the everyday benchmark, "worst" for the worst-case one. */
	private static final String BENCHMARK = System.getProperty("lucentclient.benchmark");

	/** Frame times in nanoseconds while a worst-case phase is being measured, or null. */
	private static long[] frameTimes;
	private static int frameCount;
	private static long lastFrame;
	/** Run every tick in the world after the steps, e.g. to keep the camera turning. */
	private static Runnable everyTick = () -> {};

	private static boolean worldRequested;
	private static int ticksInWorld = -1;
	private static int next;
	private static List<Step> steps;

	private SelfTest() {
	}

	static boolean enabled() {
		return NAME != null && !NAME.isBlank();
	}

	static void tick(Minecraft minecraft) {
		if (!worldRequested) {
			if (Mc.screen(minecraft) instanceof TitleScreen) {
				worldRequested = true;
				createWorld(minecraft);
			}
			return;
		}
		if (minecraft.player == null || minecraft.level == null) return;
		if (ticksInWorld < 0) setUp(minecraft);
		ticksInWorld++;
		everyTick.run();
		while (next < steps.size() && steps.get(next).at() <= ticksInWorld) {
			Step step = steps.get(next++);
			step.action().run();
			if (step.shot() != null) shot(minecraft, step.shot());
		}
	}

	private static void createWorld(Minecraft minecraft) {
		minecraft.options.pauseOnLostFocus = false;
		Path saves = minecraft.getLevelSource().getBaseDir();
		Path old = saves.resolve(WORLD);
		if (Files.exists(old)) {
			try (Stream<Path> files = Files.walk(old)) {
				files.sorted(Comparator.reverseOrder()).forEach(path -> path.toFile().delete());
			} catch (IOException e) {
				LucentClient.LOGGER.error("[selftest] could not delete the old world", e);
			}
		}
		//? if >=26.1 {
		LevelSettings settings = new LevelSettings(WORLD, GameType.CREATIVE, new LevelSettings.DifficultySettings(Difficulty.PEACEFUL, false, false),
				false, WorldDataConfiguration.DEFAULT);
		//?} else {
		/*LevelSettings settings = new LevelSettings(WORLD, GameType.CREATIVE, false, Difficulty.PEACEFUL, false,
				new net.minecraft.world.level.GameRules(net.minecraft.world.flag.FeatureFlags.DEFAULT_FLAGS), WorldDataConfiguration.DEFAULT);
		*///?}
		minecraft.createWorldOpenFlows().createFreshLevel(WORLD, settings, new WorldOptions("lucent".hashCode(), false, false),
				WorldPresets::createNormalWorldDimensions, Mc.screen(minecraft));
	}

	private static void setUp(Minecraft minecraft) {
		ticksInWorld = 0;
		if (BENCHMARK != null && BENCHMARK.startsWith("worst")) {
			setUpWorstCase(minecraft);
			return;
		}
		if (BENCHMARK != null) {
			setUpBenchmark(minecraft);
			return;
		}
		// Keep running when the test window isn't focused, instead of opening the pause menu.
		minecraft.options.pauseOnLostFocus = false;
		for (Module module : ModuleManager.modules()) {
			if (module != ModuleManager.FULLBRIGHT && module != ModuleManager.WEATHER && module != ModuleManager.LIGHTWEIGHT) {
				module.setEnabled(true);
			}
		}
		CosmeticsManager.setLocal(PlayerCosmetics.NONE
				.with(CosmeticType.CAPE, "galaxy").with(CosmeticType.WINGS, "phoenix")
				.with(CosmeticType.HAT, "crown").with(CosmeticType.HALO, "gold"));
		LucentMenuScreen menu = new LucentMenuScreen();
		steps = List.of(
				new Step(100, "hud", () -> minecraft.options.setCameraType(CameraType.FIRST_PERSON)),
				new Step(110, null, () -> minecraft.options.setCameraType(CameraType.THIRD_PERSON_FRONT)),
				new Step(140, "cosmetics-front", () -> {}),
				new Step(150, null, () -> minecraft.options.setCameraType(CameraType.THIRD_PERSON_BACK)),
				new Step(180, "cosmetics-back", () -> {}),
				new Step(190, null, () -> {
					minecraft.options.setCameraType(CameraType.FIRST_PERSON);
					Mc.setScreen(minecraft, menu);
				}),
				new Step(220, "menu-modules", () -> {}),
				new Step(230, null, () -> menu.showSettings(ModuleManager.KEYSTROKES)),
				new Step(250, "menu-settings", () -> {}),
				new Step(260, null, menu::showCosmetics),
				new Step(290, "menu-cosmetics", () -> {}),
				new Step(300, null, () -> Mc.setScreen(minecraft, new HudEditScreen(menu))),
				new Step(320, "hud-edit", () -> {}),
				new Step(330, null, () -> {
					LucentClient.LOGGER.info("[selftest] finished");
					Mc.setScreen(minecraft, null);
					minecraft.stop();
				}));
	}

	/**
	 * FPS benchmark (-Dlucentclient.benchmark=true): the HUD and cosmetics on, standing still and looking
	 * at the horizon with no FPS cap. Measures 15 seconds with the player's own video settings at a
	 * 12-chunk render distance, then 15 seconds with Lightweight Mode, and logs average and lowest FPS.
	 */
	private static void setUpBenchmark(Minecraft minecraft) {
		for (Module module : ModuleManager.modules()) {
			module.setEnabled(module.category() == io.github.mojunseo.lucentclient.client.module.Category.HUD);
		}
		CosmeticsManager.setLocal(PlayerCosmetics.NONE.with(CosmeticType.CAPE, "galaxy").with(CosmeticType.WINGS, "phoenix"));
		minecraft.options.setCameraType(CameraType.FIRST_PERSON);
		minecraft.options.framerateLimit().set(net.minecraft.client.Options.UNLIMITED_FRAMERATE_CUTOFF);
		minecraft.options.enableVsync().set(false);
		minecraft.options.renderDistance().set(12);
		minecraft.options.inactivityFpsLimit().set(net.minecraft.client.InactivityFpsLimit.MINIMIZED);
		java.util.List<Integer> samples = new java.util.ArrayList<>();
		Runnable look = () -> {
			minecraft.player.setYRot(0.0F);
			minecraft.player.setXRot(0.0F);
		};
		Runnable sample = () -> samples.add(minecraft.getFps());
		java.util.function.Consumer<String> report = phase -> {
			// getFps() changes once a second; one sample per second.
			java.util.List<Integer> perSecond = new java.util.ArrayList<>();
			for (int i = 0; i < samples.size(); i += 20) perSecond.add(samples.get(i));
			double average = perSecond.stream().mapToInt(Integer::intValue).average().orElse(0);
			int lowest = perSecond.stream().mapToInt(Integer::intValue).min().orElse(0);
			LucentClient.LOGGER.info("[benchmark] {}: average {} FPS, lowest {} FPS ({} s)", phase, Math.round(average), lowest, perSecond.size());
			samples.clear();
		};
		List<Step> list = new java.util.ArrayList<>();
		list.add(new Step(1, null, look));
		// Let chunks load before measuring.
		for (int t = 400; t < 700; t++) list.add(new Step(t, null, sample));
		list.add(new Step(700, null, () -> {
			report.accept("player settings, 12 chunks");
			ModuleManager.LIGHTWEIGHT.setEnabled(true);
		}));
		for (int t = 900; t < 1200; t++) list.add(new Step(t, null, sample));
		list.add(new Step(1200, null, () -> {
			report.accept("lightweight mode");
			ModuleManager.LIGHTWEIGHT.setEnabled(false);
			LucentClient.LOGGER.info("[selftest] finished");
			minecraft.stop();
		}));
		steps = list;
	}

	/** Called once per rendered frame (from the HUD callback); records frame times while measuring. */
	static void frame() {
		long now = System.nanoTime();
		if (frameTimes != null && lastFrame != 0 && frameCount < frameTimes.length) frameTimes[frameCount++] = now - lastFrame;
		lastFrame = now;
	}

	private static void startMeasuring() {
		frameTimes = new long[2_000_000];
		frameCount = 0;
		lastFrame = 0;
	}

	/** Logs average FPS, the 1% and 0.1% lows (FPS at the 99th and 99.9th percentile frame time) and the longest frame. */
	private static void reportFrames(Minecraft minecraft, String phase) {
		long[] times = java.util.Arrays.copyOf(frameTimes, frameCount);
		frameTimes = null;
		if (times.length == 0) {
			LucentClient.LOGGER.info("[benchmark] {}: no frames", phase);
			return;
		}
		java.util.Arrays.sort(times);
		long total = 0;
		for (long t : times) total += t;
		double average = times.length / (total / 1e9);
		double low1 = 1e9 / times[Math.min(times.length - 1, (int) (times.length * 0.99))];
		double low01 = 1e9 / times[Math.min(times.length - 1, (int) (times.length * 0.999))];
		double longestMs = times[times.length - 1] / 1e6;
		LucentClient.LOGGER.info("[benchmark] {}: average {} FPS, 1% low {} FPS, 0.1% low {} FPS, longest frame {} ms ({} frames, {}x{}, {} entities)",
				phase, Math.round(average), Math.round(low1), Math.round(low01), String.format(java.util.Locale.ROOT, "%.1f", longestMs),
				times.length, minecraft.getWindow().getWidth(), minecraft.getWindow().getHeight(),
				minecraft.level == null ? 0 : minecraft.level.getEntityCount());
	}

	private static void command(Minecraft minecraft, String command) {
		var server = minecraft.getSingleplayerServer();
		if (server == null) return;
		// Relative coordinates (~) are around the player.
		String atPlayer = "execute as @p at @p run " + command;
		server.execute(() -> server.getCommands().performPrefixedCommand(server.createCommandSourceStack(), atPlayer));
	}

	/**
	 * Worst-case benchmark (-Dlucentclient.benchmark=worst): fullscreen, Fabulous graphics,
	 * 32-chunk render and simulation distance, every Lucent HUD module and four cosmetics, a thunderstorm
	 * at dusk, about 400 mobs, 400 chests and constant particles around the player, and the camera
	 * turning all the time so new chunks and entities keep coming into view. Measures 20 seconds like
	 * that, then 20 seconds with Lightweight Mode on, frame by frame.
	 */
	private static void setUpWorstCase(Minecraft minecraft) {
		// "worst-bare": the same scene with every Lucent module and cosmetic off, to see what Lucent itself costs.
		boolean bare = BENCHMARK.equals("worst-bare");
		boolean hudOnly = BENCHMARK.equals("worst-hud");
		for (Module module : ModuleManager.modules()) {
			module.setEnabled(!bare && module != ModuleManager.FULLBRIGHT && module != ModuleManager.WEATHER
					&& module != ModuleManager.LIGHTWEIGHT && module != ModuleManager.ENTITY_CULLING && module != ModuleManager.PARTICLES);
		}
		CosmeticsManager.setLocal(bare || hudOnly ? PlayerCosmetics.NONE : PlayerCosmetics.NONE
				.with(CosmeticType.CAPE, "galaxy").with(CosmeticType.WINGS, "phoenix")
				.with(CosmeticType.HAT, "crown").with(CosmeticType.HALO, "gold"));
		// Fullscreen: a tiling window manager would otherwise pick the window size.
		minecraft.options.fullscreen().set(true);
		//? if >=26.1 {
		net.minecraft.client.GraphicsPreset.FABULOUS.apply(minecraft);
		minecraft.options.graphicsPreset().set(net.minecraft.client.GraphicsPreset.FABULOUS);
		//?} else {
		/*minecraft.options.graphicsMode().set(net.minecraft.client.GraphicsStatus.FABULOUS);
		*///?}
		minecraft.options.renderDistance().set(32);
		minecraft.options.simulationDistance().set(32);
		minecraft.options.framerateLimit().set(net.minecraft.client.Options.UNLIMITED_FRAMERATE_CUTOFF);
		minecraft.options.enableVsync().set(false);
		minecraft.options.inactivityFpsLimit().set(net.minecraft.client.InactivityFpsLimit.MINIMIZED);
		minecraft.options.setCameraType(CameraType.THIRD_PERSON_BACK);
		minecraft.player.getAbilities().flying = true;

		command(minecraft, "weather thunder");
		command(minecraft, "time set 12500");
		// Lift the player a little above the ground so the crowd is in view.
		command(minecraft, "tp @s ~ ~6 ~");
		String[] mobs = {"villager", "cow", "sheep", "pig", "chicken", "horse", "llama", "iron_golem"};
		List<Step> list = new java.util.ArrayList<>();
		list.add(new Step(5, null, () -> {
			for (int i = 0; i < 400; i++) {
				int x = (i % 20) * 2 - 20, z = (i / 20) * 2 - 20;
				command(minecraft, "summon minecraft:" + mobs[i % mobs.length] + " ~" + x + " ~-6 ~" + z + " {NoAI:1b,Silent:1b}");
			}
			command(minecraft, "fill ~-10 ~-7 ~22 ~9 ~-7 ~41 minecraft:chest");
		}));
		// Particles every second around the crowd.
		for (int t = 20; t < 2400; t += 20) {
			list.add(new Step(t, null, () -> {
				command(minecraft, "particle minecraft:flame ~ ~-4 ~ 12 2 12 0.02 600 force");
				command(minecraft, "particle minecraft:happy_villager ~ ~-4 ~ 12 2 12 0 300 force");
			}));
		}
		float[] yaw = {0.0F};
		everyTick = () -> {
			// One full turn every 6 seconds, looking a little down at the crowd.
			yaw[0] += 3.0F;
			minecraft.player.setYRot(yaw[0]);
			minecraft.player.setXRot(20.0F);
		};
		// 32 chunks take a while to load and build; wait 50 s first.
		list.add(new Step(990, "worst-case", () -> {}));
		list.add(new Step(1000, null, SelfTest::startMeasuring));
		list.add(new Step(1400, null, () -> {
			reportFrames(minecraft, "worst case, Fabulous, 32 chunks");
			ModuleManager.LIGHTWEIGHT.setEnabled(true);
		}));
		list.add(new Step(1600, null, SelfTest::startMeasuring));
		list.add(new Step(2000, null, () -> {
			reportFrames(minecraft, "worst case, Lightweight Mode");
			minecraft.options.fullscreen().set(false);
			ModuleManager.LIGHTWEIGHT.setEnabled(false);
			everyTick = () -> {};
			LucentClient.LOGGER.info("[selftest] finished");
			minecraft.stop();
		}));
		list.sort(java.util.Comparator.comparingInt(Step::at));
		steps = list;
	}

	private static void shot(Minecraft minecraft, String step) {
		String file = "selftest-" + NAME + "-" + step + ".png";
		//? if >=26.1 {
		Screenshot.grab(minecraft.gameDirectory, file, Mc.mainRenderTarget(minecraft), 1,
				message -> LucentClient.LOGGER.info("[selftest] saved {}", file));
		//?} else {
		/*Screenshot.grab(minecraft.gameDirectory, file, Mc.mainRenderTarget(minecraft),
				message -> LucentClient.LOGGER.info("[selftest] saved {}", file));
		*///?}
	}
}
