# Repository Guidelines

- This workspace is giving you access to multiple "SpiffyHUD" branches/workspaces, which is a Minecraft Java mod.
- SpiffyHUD is an addon for "FancyMenu", which is a mod to customize Minecraft's menus/screens. SpiffyHUD adds support for the in-game HUD.

## Sub-Workspaces

- This primary workspace here is the so-called "agent root", but it only exists as an access point to all sub-workspaces/secondary workspaces you also have access to.
- This workspace gives you access to the actual SpiffyHUD source workspaces for multiple branches/Minecraft versions.
- The folder name of these should always be something like `modname-0.0.0`, with the `0.0.0` replaced with the Minecraft version the workspace is targeting, and `modname` replaced with the actual mod name.
- You should avoid writing permanent data to this "root" workspace here. Temporary working data is okay, but clear it up at the end, since your actual work targets will always be the sub-workspaces, where you should actually make changes to/write to.

## Coding Guidelines

- Prefer giving every class that needs a logger its own static final LOGGER object, instead of using a global shared logger.
- The code base between all sub-workspaces should always look as similar/identical as possible, to easily find a specific piece of logic in multiple sub-workspaces.

## Workflow Guidelines

- When you are told to implement or fix something, without clarifying in which sub-workspace, it means you should implement/fix it in all sub-workspaces. For fixes, apply the fix to all sub-workspaces that need the fix.

## Networking & Packets

- SpiffyHUD has no packet system of its own. Its packets are in the `de.keksuccino.spiffyhud.networking.packets` package of the `common` module and use FancyMenu's custom packet system. If you need to add packets for a feature, use FancyMenu's packet system too.
- Make sure to analyze the `de.keksuccino.fancymenu.networking` package in FancyMenu's `common` module first, to understand how packets get implemented and registered. FancyMenu's sources are in the `fancymenu-<minecraft_version>` folders next to the SpiffyHUD workspaces. If there is no folder for the exact Minecraft version, use the closest one.
