<div align="center">
  <h1>Create: Steam 'n' Rails — Create Beta port</h1>
  <p>Steam 'n' Rails for Fabric, Minecraft 26.4.1, and Create Beta.</p>

[![discord-plural](https://cdn.jsdelivr.net/npm/@intergrav/devins-badges@3/assets/cozy/social/discord-plural_vector.svg)](https://discord.gg/r75NPJWD68) 
</div>

This repository ports [Create: Steam 'n' Rails](https://github.com/Layers-of-Railways/Railway) to [Create Beta](https://github.com/BlackBoxCreations/CreateBeta) for Minecraft 26.4.1. Steam 'n' Rails expands Create's train and steam systems with custom tracks, semaphores, conductors, bogeys, palettes, and other railway content.

## Installation

Use Java 25 with Minecraft 26.4.1, Fabric Loader 0.20.1 or later and [Fabric API 0.170.1+26.4.1](https://modrinth.com/mod/fabric-api/version/PBs6hru1) or later for this Minecraft version.

Remove older copies of Create Fly, Create Beta and Steam 'n' Rails. Install [Create Beta 6.0.10-3 for Fabric](https://www.curseforge.com/minecraft/mc-mods/create-beta/files/10472462) and the Railways JAR on both client and server. On first launch, Create Beta downloads Create's assets and caches them locally.

## Building

With JDK 25 selected, run `./gradlew clean build validateAccessWidener` or `gradlew.bat clean build validateAccessWidener` on Windows. The playable JAR is written to `build/libs`.

## Issue reports

When [reporting a problem](https://github.com/cat4blep/Create-Steam-n-Rails-Fly/issues), include the complete `latest.log` or crash report, mod versions, a short reproduction sequence, and whether it also occurs with only Steam 'n' Rails and its required dependencies installed. For rendering or atlas issues, also include the GPU, driver version, graphics backend (OpenGL/Vulkan), resource packs, mipmap level and anisotropic filtering setting.

## Contributing

Open an issue before starting a large change so its scope can be agreed on and duplicate work can be avoided. Pull requests should describe the affected Minecraft/Create Beta versions and include the checks used to verify the change.

Branches for this port must be named **exactly** `<modloader>-<version>`, with no additional words or suffixes. The current branch is `fabric-26.4`.

Translations for the upstream project are managed through [Crowdin](https://crowdin.com/project/create-steam-n-rails-official). Translation questions can be asked in the [translator's chat](https://discord.com/channels/706277846389227612/1049156352553000970) on the Steam 'n' Rails Discord.

## License

Steam 'n' Rails is licensed under the LGPL license. See [LICENSE](LICENSE) for details.

Certain sections of the code are derived from projects with compatible licenses, including Create (MIT), Quilt Standard Libraries (Apache-2.0), SecurityCraft (MIT), Neruina (MIT), and FramedBlocks (LGPL). Their copyright and license notices remain applicable to the corresponding code.

## Credits

- [Layers of Railways](https://github.com/Layers-of-Railways/Railway) and its contributors for Create: Steam 'n' Rails.
- [BlackBoxCreations/CreateBeta](https://github.com/BlackBoxCreations/CreateBeta) for the Minecraft 26.4.1 port of Create.
- [ZurrTum/Create-Fly](https://github.com/ZurrTum/Create-Fly) and its contributors for the Create Fly port used by Minecraft 26.3.
- [zoom-packers/Create-Steam-n-Rails-Fly](https://github.com/zoom-packers/Create-Steam-n-Rails-Fly/tree/zp5/26.3) for Minecraft 26.3 API changes adapted from the Zoompack port.
- [chaevsfe/Create-Steam-n-Rails-Fly](https://github.com/chaevsfe/Create-Steam-n-Rails-Fly) for fixes adapted into releases 1.2 and 1.6.
- The original Create team and all projects credited in the source and license notices.
