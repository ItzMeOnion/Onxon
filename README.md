# ONXON CLIENT (MVP)

Client-side Fabric mod for Minecraft Java Edition 1.21.11.

## Status: UNVERIFIED BUILD

This project was written without access to Maven Central or the Fabric Maven
repository, so the Gradle, Loom, Fabric Loader and Fabric API versions in
`gradle.properties` and the Fabric API calls marked `VERIFY` in the source have
not been compiled. Run the GitHub Actions workflow and check its log before
relying on the JAR.

## Current features
- Right Shift opens the ONXON CLIENT menu (rebindable in Controls).
- Feature switches for FPS, coordinates, clock (12/24-hour) and CPS. They save immediately.
- HUD editor (from the menu): drag each element to move it. Elements snap to the screen
  edges and centre, and you can change scale, background and text colour, or reset one
  element or all of them. Positions are stored as fractions of the screen, so they stay
  on screen when the window size changes.
- Reduced motion switch: turns off the button hover transition.
- Settings saved to `config/onxon-client.json`. A corrupt file falls back to defaults.

## Not yet built
Branded main menu, loading screen, multiplayer/singleplayer and pause menu redesigns,
the other features in the spec, profiles, first-run setup, notifications.

## Build with GitHub Actions
1. Create a new GitHub repository and upload every file, including the hidden `.github` folder.
2. Open the Actions tab and run the **Build** workflow (or push a commit).
3. Download the `onxon-client` artifact from the finished run.

## Install in Minecraft
1. Install Fabric Loader for 1.21.11 and Fabric API.
2. Put the JAR in your `mods` folder.
3. Start the game and press Right Shift.
