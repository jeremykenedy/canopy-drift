<p align="center">
    <picture>
        <source media="(prefers-color-scheme: dark)" srcset="art/banner-dark.svg">
        <source media="(prefers-color-scheme: light)" srcset="art/banner-light.svg">
        <img src="art/banner-light.svg" alt="Canopy Drift animated screensaver with no ads, analytics, or tracking" width="800">
    </picture>
</p>

<p align="center">A moving 3D forest with seasonal leaves, wind and optional riverside scenery for Fire TV and Android TV.</p>

<p align="center"><strong><a href="https://github.com/jeremykenedy/fire-tv-toolkit#desktop-app">Install with Fire TV Toolkit</a></strong><br>Download Toolkit for macOS, Windows or Linux, connect your TV and open <a href="https://github.com/jeremykenedy/fire-tv-toolkit/blob/main/docs/DESKTOP.md#install-all-screensavers">Screensavers</a>.</p>

<p align="center">
<a href="https://github.com/jeremykenedy/canopy-drift/releases"><img src="https://img.shields.io/github/downloads/jeremykenedy/canopy-drift/total" alt="Release downloads"></a>
<a href="https://github.com/jeremykenedy/canopy-drift/releases"><img src="https://img.shields.io/github/v/release/jeremykenedy/canopy-drift?label=latest%20release" alt="Latest release"></a>
<a href="LICENSE"><img src="https://img.shields.io/badge/license-Apache--2.0-blue.svg" alt="Apache 2.0 license"></a>
<a href="https://github.com/jeremykenedy"><img src="https://img.shields.io/github/followers/jeremykenedy?label=Follow&style=social" alt="Follow jeremykenedy"></a>
<a href="https://github.com/jeremykenedy/canopy-drift"><img src="https://img.shields.io/badge/Star-this%20repo-yellow?logo=github&style=social" alt="Star this repository"></a>
<a href="https://github.com/jeremykenedy/canopy-drift/stargazers"><img src="https://img.shields.io/github/stars/jeremykenedy/canopy-drift?style=social" alt="Repository stars"></a>
<a href="https://github.com/sponsors/jeremykenedy"><img src="https://img.shields.io/badge/Sponsor-jeremykenedy-ea4aaa?logo=githubsponsors" alt="Sponsor jeremykenedy"></a>
</p>

## Table of Contents

- [Privacy](#privacy)
- [Features](#features)
- [Requirements](#requirements)
- [Installation](#installation)
- [Configuration](#configuration)
- [Fire TV Toolkit](#fire-tv-toolkit)
- [Screenshots](#screenshots)
- [Building and testing](#building-and-testing)
- [Documentation](#documentation)
- [Releases](#releases)
- [Attribution](#attribution)
- [License](#license)

## Privacy

Canopy Drift has no ads, analytics, tracking, telemetry, crash reporting, or runtime network access. Its APK does not request internet permission. The optional installer contacts GitHub only when you run it to download the release APK and checksum.

## Features

| Feature | What it does | Guide |
| --- | --- | --- |
| Forest scene | Branched trees, textured bark and soil, roots, ferns and moving canopy foliage. | [Architecture](docs/ARCHITECTURE.md) |
| Falling leaves | Select species, season, density, wind, direction and size. | [Configuration](docs/CONFIGURATION.md) |
| Surroundings | Forest, riverside and clearing choices with day, dusk or night lighting. | [Configuration](docs/CONFIGURATION.md) |
| Appearance and motion | Set haze, brightness, camera movement, water ripples and the requested frame rate. | [Configuration](docs/CONFIGURATION.md) |
| Optional clock | Show local time over the moving scene. | [Configuration](docs/CONFIGURATION.md) |
| TV integration | DreamService, native preview and a local settings provider. | [Installation](docs/INSTALLATION.md) |

## Requirements

Android 6.0 (API 23) or later with OpenGL ES 2.0. The app is built for Android TV-class devices. Fire TV, Android TV, and Google TV activation depends on each vendor's system screensaver support. Tested device results are documented in [verification](docs/VERIFICATION.md).

## Installation

Connect to the TV with ADB, then run `python3 install.py --serial TV_IP:5555`. The installer verifies the release APK against its published SHA-256 before installing or updating. Select Canopy Drift in the device's screensaver or ambient display settings afterward. See [installation](docs/INSTALLATION.md) for local builds and removal.

## Configuration

Open Canopy Drift from the TV launcher to change species, season, leaf density, wind, scene, lighting, and random choices. See [configuration](docs/CONFIGURATION.md) for the settings-provider contract.

## Fire TV Toolkit

[Fire TV Toolkit](https://github.com/jeremykenedy/fire-tv-toolkit) provides a guided CLI to install and update optional screensavers, choose the active screensaver, and manage supported screensaver timers and settings. Clone it and run its setup:

```bash
git clone https://github.com/jeremykenedy/fire-tv-toolkit.git
cd fire-tv-toolkit
node setup.js
```

After the Canopy Drift catalog entry is available, install or update it with `firetv-screensavers --install=canopy-drift --yes`, select it with `screensaver --set=canopy-drift`, and remove it with `firetv-screensavers --uninstall=canopy-drift --yes --force`. The standalone installer above can install Canopy Drift before catalog integration is available.

## Screenshots

[See the scene and settings](docs/SCREENSHOTS.md), captured from the Android TV build.

![Canopy Drift running in native Android TV Preview](art/screenshots/scene-1.2.0-api34.png)

## Building and testing

Requires JDK 17+, Android SDK platform 36, build-tools 36.0.0, Python 3, and ADB for device installation. Run `bash build.sh` to build a signed local APK. Run `bash test.sh`, `bash scripts/check-style.sh`, `python3 scripts/check-docs.py`, and `python3 scripts/check-privacy.py` for checks. Details are in [building](docs/BUILDING.md) and [testing](docs/TESTING.md).

## Documentation

[Current native screenshots](docs/SCREENSHOTS.md) | [1.2.0 release notes](docs/releases/v1.2.0.md)

- [Architecture](docs/ARCHITECTURE.md)
- [Building](docs/BUILDING.md)
- [Configuration](docs/CONFIGURATION.md)
- [Installation and removal](docs/INSTALLATION.md)
- [Release process](docs/RELEASING.md)
- [Testing](docs/TESTING.md)
- [Troubleshooting](docs/TROUBLESHOOTING.md)
- [Device verification](docs/VERIFICATION.md)

Show some love by starring this repository on GitHub. The link opens the repository so signed-in visitors can select Star.

## Attribution

Canopy Drift adapts parts of the settings activity, app structure, settings provider, and standalone installer from [Firefly Grove](https://github.com/jeremykenedy/firefly-grove), under Apache-2.0. The canopy and leaf renderer and artwork are original to this project. See [NOTICE](NOTICE).

## Releases

- [Canopy Drift 1.0.0 release notes](docs/releases/v1.0.0.md)

## License

Canopy Drift is licensed under the [Apache License, Version 2.0](LICENSE). See [NOTICE](NOTICE) for project notices.
