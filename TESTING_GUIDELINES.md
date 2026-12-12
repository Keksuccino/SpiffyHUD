# Testing Guidelines

## Staying off the screen

Tests must never get in the way of the user. No test, unit test or in-game test, may open a window, put an icon in the Dock,
take the window focus, move or lock the mouse cursor, play audible sound or open anything in the browser.

- **Unit tests** run headless: the root `build.gradle` gives every `Test` task `java.awt.headless=true` and `apple.awt.UIElement=true`.
  Without headless mode, macOS puts the test JVM in the Dock as soon as a test loads AWT (fonts, images). Never remove these properties,
  and never start SDL, Swing or anything else that opens a window from a unit test. `TestEnvironmentTest` checks both properties.
- **In-game tests** only run in off-screen test clients, see below. Never launch a normal client (`runClient`) for testing.
- To check a new kind of test, watch `lsappinfo list` while it runs. No process of the test may show up there with `type="Foreground"`,
  which is what gets a Dock icon, and `lsappinfo front` must never switch to it.

## Off-screen test clients

Test clients must never show their window on screen, take focus away from the user or touch the mouse cursor. SpiffyHUD has a dev-only
off-screen mode for that, so always launch test clients through `offscreen_client.sh`:

```bash
JAVA_HOME=$(/usr/libexec/java_home -v 25) sh offscreen_client.sh fabric
JAVA_HOME=$(/usr/libexec/java_home -v 25) sh offscreen_client.sh neoforge
```

- The script runs the loader's client task (`runClient`, or `Client` for Forge) with the `SPIFFYHUD_TEST_OFFSCREEN=true` environment variable.
  Extra arguments get passed on to Gradle.
- By default the client uses the `run_client` game directory. To test with a separate, clean game instance, set `SPIFFYHUD_TEST_RUN_DIR`
  to a folder name in the project root, for example `SPIFFYHUD_TEST_RUN_DIR=run_client_test`. The script passes it to the loader build
  scripts as the `spiffyhud_client_run_dir` Gradle property. Git ignores `run_client_*` folders.
- To test together with another mod (like Xaero's Minimap), put its release jar into the `mods` folder of a separate game directory
  (`SPIFFYHUD_TEST_RUN_DIR`). Fabric dev clients remap release jars from there at runtime and NeoForge dev clients load them as they are,
  so the build scripts stay untouched.
- Off-screen clients of the same game directory run one at a time, guarded by a lock in the game directory, because they would
  overwrite each other's config backups and game files. The script compiles the loader before waiting for the lock.
- For (Neo)Forge, it sets `earlyWindowControl = false` in `<game directory>/config/fml.toml` for the run.
  The early loading window opens before any mod code runs, so the FML config is the only way to keep it closed.
- It sets `soundCategory_master:0.0` in `<game directory>/options.txt` for the run, so test clients stay silent.
- It also sets `onboardAccessibility:false` there, so a new game instance opens the title screen instead of the accessibility
  onboarding screen, which would wait for input.
- It sets `B:show_welcome_screen = 'false';` in `<game directory>/config/fancymenu/options.txt` for the run, so FancyMenu never opens
  its "Welcome to FancyMenu!" window, see below.
- All of these files get restored when the script exits.
- The game log contains `Off-screen test client mode is active!` when the mode works.
- **Important:** Test clients must never open anything in the browser of the user. Closing FancyMenu's "Welcome to FancyMenu!" window
  in any way opens the FancyMenu docs there, so off-screen clients never open that window. Never open or close it from test code.
  FancyMenu builds without their own off-screen mode (`de.keksuccino.fancymenu.util.window.OffscreenTestClient`) open every link
  of their UI in the browser, so test code must never click anything that opens a link. The script also sets
  `FANCYMENU_TEST_OFFSCREEN=true`, so FancyMenu builds with that mode only log their links.

### How it works

- `util/window/OffscreenTestClient` reads the environment variable. The mode only works in a development environment.
- `MixinRenderSystem` makes SDL run the game as macOS background app, so it gets no Dock icon and can't get activated.
- Minecraft creates its window hidden and shows it in `Window#show()` once the game is set up. `MixinWindow` skips the `SDL_ShowWindow`
  call there, and keeps the window windowed, because SDL shows fullscreen windows.
- On NeoForge, `MixinEarlyWindowHandoff` (neoforge module) keeps the game window hidden too. NeoForge shows it earlier, in
  `EarlyWindowHandoff#completeWindowHandoff`, after the early loading screen handed over to Minecraft (also when there is no early loading screen).
  `Window#show()` still runs on NeoForge afterwards, so both hooks are needed.
- `MixinInputConstants` skips the game's mouse grab and release. SDL would move the real cursor even for the hidden window,
  for example when a test enters or leaves a world.
- Minecraft hides the real cursor through SDL while the last input was a keyboard one, and shows it again on mouse input.
  FancyMenu's off-screen mode (see above) skips both, so simulated key presses never hide the cursor of the user.

### Writing in-game tests

- The game still renders into its render targets, so screenshots (`Screenshot.grab()`, `Screenshot.takeScreenshot()`) work as usual.
- The hidden window gets no input from the OS. Simulate input through the game's real input handlers instead,
  for example `KeyboardHandler#keyPress` with the key of the `KeyMapping` you want to trigger. Mouse positions are in window coordinates
  (GUI coordinates times `getScreenWidth()` divided by `getGuiScaledWidth()`).
- Mouse moves and drags only reach the screen while `Minecraft#isWindowActive()` is true (`MouseHandler#onMove` and
  `#handleAccumulatedMovement` check it). It reads `Window#isFocused()`, which starts as `true` and only changes through focus events
  of the window, so simulated moves and drags work as they are. If a test sees them ignored, check `isWindowActive()` first.
  Mouse buttons and scrolling don't depend on it.
- The game still keeps track of the mouse being grabbed or released, only the real cursor stays untouched.
  Never call window or cursor functions of SDL from test code (showing, raising or focusing the window, moving the cursor).
- There is no window to close, so test code has to call `Minecraft#stop()` when it's done. If a run hangs, stop its Gradle process.
