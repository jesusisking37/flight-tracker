# Flight Tracker

A live flight tracker for desktop and Android. See aircraft move on a map in real time, search for a flight, and tap a plane for its details. Built in Kotlin with data from the **OpenSky Network** and **airplanes.live**.

## Features

- Live aircraft positions, refreshed automatically
- Search by callsign, transponder code, registration, aircraft model or operator
- Tap a plane to see its model, registration, operator, altitude, speed, heading and vertical speed
- Street or satellite map, with nearby aircraft grouped into clusters when zoomed out
- Customizable: theme, accent color, aircraft icon and size, and what the flight card shows and in what order
- Optional free OpenSky account for about 10x more daily updates

## Download

Get the latest build from the **[Releases](https://github.com/jesusisking37/flight-tracker/releases)** page.

| Platform | File | How to run |
|---|---|---|
| Windows 10/11 | `.exe` or `.msi` | run the installer |
| Windows 10/11 | `.zip` | extract, then run `FlightTrackerDesktop\FlightTrackerDesktop.exe` (no install) |
| macOS (Apple Silicon) | `.dmg` | open it and drag the app to Applications |
| Linux | `.AppImage` | `chmod +x FlightTracker*.AppImage && ./FlightTracker*.AppImage` |
| Linux | `.deb` | `sudo apt install ./FlightTracker*.deb` |
| Any | `.jar` | `java -jar FlightTracker-*.jar` (needs Java 17+) |

### First launch

The apps aren't signed with a paid developer certificate, so your system will show a warning once:

- **macOS:** open **System Settings → Privacy & Security** and click **Open Anyway**.
- **Windows:** if SmartScreen appears, click **More info → Run anyway**.

Windows 7 is not supported: the app needs Java 17+ and the Skia renderer.

## Controls

| Action | Input |
|---|---|
| Move the map | drag, or arrow keys / `WASD` |
| Zoom | scroll wheel, double-click, or `+` / `-` |
| Return to your start view | `Home` |
| Select an aircraft | click it |
| Zoom into a cluster | click it |

Your settings are saved in `~/.flight_tracker_desktop.properties`.

## Project layout

```
core/       shared logic with no UI: API clients, settings, map maths,
            clustering, search, polling (unit-tested)
desktop/    the desktop app (Compose for Desktop)
app/        the Android app (uses core/)
```

Inside `desktop/`, the code is split by job: `map/` (drawing, tiles, mouse and keyboard),
`screen/` (the main screen), `ui/` (search bar, status line, flight card),
`theme/` and `settings/` (one file per settings section).

## Building from source

Requires JDK 17 or newer.

```bash
cd desktop
./gradlew run                         # start the app
./gradlew :core:test                  # run the unit tests
./gradlew createDistributable fatJar  # portable app + runnable jar
```

Installers can only be built on their own system:

| System | Command | Output |
|---|---|---|
| Linux | `./gradlew packageDeb packageAppImage` | `.deb`, `.AppImage` |
| Windows | `./gradlew packageMsi packageExe` (needs [WiX](https://wixtoolset.org/)) | `.msi`, `.exe` |
| macOS | `./gradlew packageDmg` | `.dmg` |

Results appear in `desktop/build/compose/binaries/main/` and `desktop/build/libs/`.

## Automatic builds

`.github/workflows/beta.yml` runs the tests and builds for Linux, Windows and macOS on every push to `main`.
To publish the files to the **beta** release, open **Actions → Build beta → Run workflow**.

## Credits

- Flight data: [OpenSky Network](https://opensky-network.org) and [airplanes.live](https://airplanes.live)
- Map tiles: © [OpenStreetMap](https://www.openstreetmap.org/copyright) contributors (street) and Esri (satellite)

## License

See [LICENSE](LICENSE).
