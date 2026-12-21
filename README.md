<p align="center">
  <img src="fastlane/metadata/android/icon.png" alt="O Weather icon" width="120">
</p>

<h1 align="center">O Weather</h1>

<p align="center">A clean, minimalistic weather app.</p>

## Table of Contents

- [Description](#description)
- [Screenshots](#screenshots)
- [Key Features](#key-features)
- [Technologies](#technologies)
- [Project Structure](#project-structure)
- [Prerequisites](#prerequisites)
- [Installation and Build](#installation-and-build)
- [Usage](#usage)
- [Configuration](#configuration)
- [Privacy](#privacy)
- [Contributing](#contributing)
- [License](#license)
- [Acknowledgments](#acknowledgments)

## Description

**O Weather** is a minimalistic Android weather app in the same black style as [olauncher](https://github.com/7julian8/olauncher). No account, no ads, no API key.

## Screenshots

<p align="center">
  <img src="fastlane/metadata/android/main.png" alt="Weather screen" width="30%">
  <img src="fastlane/metadata/android/cities.png" alt="Cities screen" width="30%">
  <img src="fastlane/metadata/android/settings.png" alt="Settings screen" width="30%">
</p>

## Key Features

- **Your location:** shows the city you are in each time you open the app.
- **Detailed weather:** current conditions, 48 hours, 16 days, air quality and pollen where available.
- **Cities:** search for places and save them.
- **Widgets:** a small and a wide home screen widget.
- **Alerts:** a notification when the weather changes suddenly.
- **Feel:** gentle animations and vibrations, both optional.

## Technologies

- **Language:** Java, without third-party libraries
- **Platform:** Android 8.0 (API 26) or newer, targeting API 34
- **Data:** [Open-Meteo](https://open-meteo.com)

## Project Structure

```text
├── AndroidManifest.xml
├── build.sh
├── res/
│   ├── drawable/
│   ├── layout/
│   ├── mipmap-anydpi-v26/
│   └── xml/
└── src/app/oweather/
    ├── Main.java     # screens
    ├── W.java        # data, icons, widgets, alerts
    ├── Job.java      # background refresh
    ├── Small.java    # small widget
    └── Wide.java     # wide widget
```

## Prerequisites

- Linux (the script was used on Ubuntu 24.04)
- JDK 17
- `aapt`, `dalvik-exchange`, `zipalign`, `apksigner`
- `android.jar` for API 34 in the project folder

## Installation and Build

To install the app, download the APK from [Releases](https://github.com/7julian8/oweather/releases).

To build it yourself:

```bash
git clone https://github.com/7julian8/oweather.git
cd oweather
sudo apt install openjdk-17-jdk-headless aapt dalvik-exchange zipalign apksigner
curl -L -o android.jar https://raw.githubusercontent.com/Sable/android-platforms/master/android-34/android.jar
bash build.sh
```

The script creates `OWeather.apk`. If there is no `key.jks`, it creates a new signing key.

## Store listing metadata

The `fastlane/metadata/android/en-US/` directory contains the app's English (US) store listing text and release notes. Fastlane is a tool and metadata format used to manage app-store releases; F-Droid can use this metadata for its app listing. These files describe the app but do not by themselves submit it to F-Droid or configure an F-Droid build.

## Usage

1. Open the app and finish setup.
2. Allow location, and notifications if you want alerts.
3. Use **Cities** to search and save places. Hold a saved city to remove it.
4. Tap a day for its details.
5. To add a widget, hold your home screen and choose **Widgets**.

## Configuration

In **Settings** you can switch Fahrenheit, vibrations, animations and weather alerts. Wind is shown in km/h. The app is dark only.

## Privacy

There are no accounts, ads or analytics. Your coordinates are sent to Open-Meteo to get the forecast, and to your device's geocoding service to find the city name. City searches are sent to Open-Meteo.

Background updates use the last location found while the app was open.

## Contributing

1. Fork the repository.
2. Create a branch (`git checkout -b feature/my-feature`).
3. Commit your changes.
4. Push the branch and open a pull request.

## License

Licensed under Apache-2.0. See [LICENSE](LICENSE).

## Acknowledgments

- Weather data by [Open-Meteo](https://open-meteo.com) (CC BY 4.0), free for non-commercial use.
- Air quality and pollen data from CAMS.
