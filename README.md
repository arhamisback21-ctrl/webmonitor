# WebMonitor

Fabric mod for Minecraft Java 1.21.11. Install WebMonitor, Fabric API 0.141.3+1.21.11 and [MCEF Modern](https://modrinth.com/mod/mcef-modern) 0.3.3+mc1.21.11.jcef146.0.10 on the client. Use Java 21 and Fabric Loader 0.18.1 or newer. Remove older WebMonitor JARs.

## Use

1. Craft an LED Monitor using three iron ingots across the top, iron ingots on both sides of a glass pane in the middle, and redstone dust in the bottom middle.
2. Place it on the ground, enter width and height from 1 to 100, then click Place Screen. The selected area must be empty and loaded by the server. If there is not enough space, the monitor stays 1×1.
3. Right-click the monitor to enter a website address. Right-click an edge or the back to change the address later.
4. Aim at the webpage, click a text field, and type. Mouse clicks and the wheel go to the page.
5. Press Escape to release keyboard capture and move normally. Look away and back, or right-click the page, to resume typing. After releasing capture, hold Shift and left-click to break the monitor.

Breaking the monitor closes its browser. Sessions are local to the client and are cleared when leaving the world. Multiplayer servers need WebMonitor and Fabric API installed.

## Build

Run `gradlew.bat build` on Windows with JDK 21. The mod JAR is in `build/libs/`. MCEF Modern manages its own native Chromium runtime and may download it on first use.

Website playback depends on the embedded browser and the website. Video and direct typing need in-game verification on your machine.
