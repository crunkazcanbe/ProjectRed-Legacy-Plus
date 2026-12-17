# ProjectRed Legacy+ (Unofficial 1.12.2 add-on) — PREVIEW

Unofficial Minecraft 1.12.2 (Forge / Cleanroom) add-on that backports the Fabrication system of the modern **[ProjectRed](https://github.com/MrTJP/ProjectRed)** (1.21) by **MrTJP**, **ChickenBones** and **covers1624** to ProjectRed 4.9.4. It adds only new `prlegacy:` content and never changes your existing ProjectRed blocks or worlds. Not affiliated with the original authors, so please report port bugs here.

> **PREVIEW / beta.** It was play-tested in single player, but there will be bugs.
> Please **[report them here](../../issues/new?template=bug_report.md)**!

![IC Workbench editor with a live-simulating 4-bit counter](docs/images/01_ic_workbench_editor_counter4.png)

## Features
- **IC Workbench**: a 2D top-down editor with 20 gates and 4 IO gates (redstone, bundled colour, bundled bus, analog), red alloy / insulated / bundled wires, rotate and reflect
- **Compiler** with a problem list and live **simulation** in the editor
- **Plotting Table**, **Lithography Table** and **Packaging Table** (time based, no ProjectRed power needed)
- **Fabricated Gate**: a floor-mounted block running the compiled circuit with redstone, analog and bundled IO
- Known gaps: compile stack/tree debug tabs, machine power, Smart Lamp, transparent latch cell

## Screenshots
![Gate palette](docs/images/03_ic_editor_gate_palette.png)
![Lithography Table](docs/images/04_lithography_table_gui.png)
![Fabricated Gate driving a ProjectRed display](docs/images/10_fabricated_gate_counter_driving_pr_display.png)

## Requirements
- Minecraft **1.12.2** with **Forge 14.23.5.2860+** or **[Cleanroom](https://github.com/CleanroomMC/Cleanroom)**
- **ProjectRed 4.9.4**, **CodeChickenLib** and **ForgeMultipart**; on Cleanroom also **Fugue**.

## Download
Get the jar from **[Releases](../../releases)**.

## Please report bugs!
**[Open an issue](../../issues/new?template=bug_report.md)** with `logs/latest.log`, any crash report and your mod list.

## Credits & licenses
- **ProjectRed** by MrTJP, ChickenBones and covers1624, MIT (the whole repository, assets included). The ported code and textures keep that licence (`LICENSE`).
- The bundled **fabrication-engine** library by MrTJP is included unmodified, the same way ProjectRed itself bundles it.
- This is an unofficial port/add-on, not made or endorsed by the original authors.
- Made with AI (Claude Opus 5.5), directed by Josie. Built with Claude Code and Blockbench.
