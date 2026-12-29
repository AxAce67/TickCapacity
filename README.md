<div align="center">

<img src=".github/icon.png" width="96" height="96" alt="">

# TickCapacity

Measures your server and estimates how many players it can hold (Minecraft plugin, Paper / Purpur)

[![build](https://img.shields.io/github/actions/workflow/status/AxAce67/TickCapacity/ci.yml?branch=main&label=build)](https://github.com/AxAce67/TickCapacity/actions/workflows/ci.yml) [![release](https://img.shields.io/github/v/release/AxAce67/TickCapacity?include_prereleases&label=release)](https://github.com/AxAce67/TickCapacity/releases) [![license](https://img.shields.io/github/license/AxAce67/TickCapacity)](LICENSE)<br>
![Minecraft](https://img.shields.io/badge/Minecraft-1.20.6%E2%80%9326.3-62B47A) ![server](https://img.shields.io/badge/server-Paper%20%7C%20Purpur-1E88E5) ![Java](https://img.shields.io/badge/Java-21%2B-E76F00)

**English** | [日本語](README.ja.md)

</div>

Download: [CraftShelf](https://shelf.aki.sh/en/p/tickcapacity) · [GitHub Releases](https://github.com/AxAce67/TickCapacity/releases)

Use `/tc` to estimate how many players your server can handle based on normal play. It shows a recommended player count for smooth play and a separate estimate of when the server will fall below 20 TPS.

<img src=".github/images/en/dashboard.jpg" width="100%" alt="The /tc screen">

## Features

- Estimates capacity from normal play and shows a confidence rating for each estimate
- Before your server opens, a benchmark can add virtual players instead. It runs in a world of its own and does not touch yours
- Shows what is causing lag and what you could do about it
- Keeps TPS and player counts on screen in the boss bar, action bar or tab list
- Tells admins, and Discord if you like, when lag goes on for a while or more players are on than recommended
- Writes a report with charts to a file

## Getting started

1. Put the jar in `plugins/` and start the server. After 3 minutes it records a sample every 10 seconds.
2. Type `/tc` in the game. The last line tells you what to do next. Only operators can use it.
3. Then just play as usual. Check back after a few days to see how the estimates change.

If you cannot wait, run `/tc bench start` while nobody is online. It gives a rough number in 3 to 6 minutes. Virtual players are lighter than real ones, so a few days of real play tell you more.

### Before raising the player cap

Run `/tc capacity details` to compare estimates by time of day and play style. If lag only appears at peak hours, check `/tc perf` during that window to compare tick times and load across worlds.

### Compare the forecast with live play

| When | What to check |
|---|---|
| Before launch | Run `/tc bench start` on an empty server for a first estimate |
| After launch | Once the server has seen different player counts, use `/tc capacity details` to compare play styles |
| Before changing the player limit | Save a charted HTML report and a Markdown copy with `/tc report` |

![Preparing terrain for successive benchmark stages](docs/images/bench-en.gif)

### Read the confidence level

We added three virtual players at a time up to nine. The server never reached the tick time limit, so the result has low confidence. The estimate of 83 players goes well beyond the nine tested.

We measured each stage for nine seconds. The final count of ten includes the camera account. Normally, run `/tc bench start` on an empty server and compare the estimate with `/tc` during busy hours after launch.

<details>
<summary>Watch · Read the confidence level</summary>

![The test reaches nine virtual players and finishes with low confidence](docs/images/benchmark-en.gif)

</details>

## Commands and permissions

Everything is reachable from `/tc` (alias of `/tickcapacity`) through clickable buttons. Hover over values
for details.

| Command | Permission | |
|---|---|---|
| `/tc` | `tickcapacity.use` | Overview: state, players vs. capacity, top issue, next step |
| `/tc capacity [details]` | `tickcapacity.use` | How many players fit: real data, benchmark, play style, peak hours |
| `/tc perf` | `tickcapacity.use` | TPS, tick time, CPU, memory, world load, causes and advice |
| `/tc monitor [bossbar\|actionbar\|tab\|off]` | `tickcapacity.use` | Live display, remembered per player |
| `/tc bench` | `tickcapacity.use` | Benchmark overview and last result |
| `/tc bench start [runs] [force]`, `stop` | `tickcapacity.admin` | Run or stop a benchmark |
| `/tc bench list`, `compare <id> <id>` | `tickcapacity.use` | Saved results |
| `/tc report` | `tickcapacity.admin` | Markdown and HTML report with charts |
| `/tc admin reload\|alerts\|alert-test\|calibration-reset\|profile [s]` | `tickcapacity.admin` | Maintenance |

Both permissions default to operators.

## Configuration

`plugins/TickCapacity/config.yml`. Every option is commented; the ones you are most likely to change:

| Option | Default | |
|---|---|---|
| `language` | `auto` | `auto`, `en` or `ja` |
| `update-check` | `true` | Tell admins and the console when a new version is out |
| `estimation.comfortable-mspt` | `30.0` | Mean tick time considered smooth |
| `estimation.limit-mspt` | `50.0` | Mean tick time at which 20 TPS breaks |
| `benchmark.max-virtual-players` | `40` | Upper bound for the benchmark |
| `benchmark.movement-blocks-per-second` | `0` | Let virtual players walk and generate terrain (e.g. `4.3`) |
| `benchmark.progress-display` | `[bossbar]` | Any of `bossbar`, `actionbar`, `tab` |
| `monitor.default-display` | `[bossbar]` | Used by `/tc monitor` without arguments |
| `alerts.mspt-threshold` | `45.0` | Alert when the 30-second average stays above this |
| `alerts.discord-webhook` | empty | Discord webhook URL |

## Live display and alerts

`/tc monitor` shows `TPS 20.0 | MSPT 12.3 ms | 14/28` (online / recommended) in the boss bar, action bar
and/or tab list. Benchmark progress can use the same displays.

Admins who are online and the console are told in these cases, and Discord too if you set it up:

- Lag goes on for a while, and when it is over
- There are more players than the recommended number or the limit (only with medium or better confidence)

`/tc admin alert-test` sends a test alert.

## How the estimate works

A Minecraft server does its work 20 times a second. As long as each round takes no more than 50 milliseconds, there is no
lag. TickCapacity finds out how much longer a round takes as players join, and works out how many fit.

### From everyday play

Every 10 seconds it stores the number of players, the time per round (MSPT) and more. From how the two go together it gives:

- **Recommended**: 30 ms or less on average, and hardly ever over 50 ms
- **Limit**: 50 ms on average

Each answer is marked low, medium or high confidence. It rises with busier hours and more days of play; until there are 3
days of records it is "medium" at most.

### Benchmark

`/tc bench start` adds virtual players bit by bit in a world of its own, `tickcapacity_benchmark`, to see where it gets too
heavy. Your worlds are never touched.

- It ends when it reaches the limit, when no more players fit in memory, or at the highest number you allow (40). The result
  says which.
- It stops right away if someone joins. Start it with `force` to keep going.
- `/tc bench start 3` measures three times, for a steadier result.

Virtual players are lighter than real ones, so take the result as a rough guide. Records of real play are more reliable.

The maths, and a setting that makes the benchmark more realistic, are in [docs/estimate.md](docs/estimate.md).

## Data files

```
plugins/TickCapacity/
├── config.yml
├── samples/YYYY-MM-DD.csv      samples, one file per day (deleted after 30 days)
├── results/<id>.json           benchmark results
├── calibration.json            benchmark calibration
└── reports/report-<time>.md / .html
```

## Requirements

- Paper 1.20.6 to 26.3, or a fork such as Purpur. It does not run on Spigot or Folia
- Java 21 or newer
- Messages are in English and Japanese, in the language of each player's game. You can also set `language` in `config.yml`
- Sends anonymous usage statistics (server version, number of players and the like) to [bStats](https://bstats.org). To turn it off, set `enabled: false` in `plugins/bStats/config.yml`
- Asks [CraftShelf](https://shelf.aki.sh) twice a day whether a new version is out. It sends only the versions of this plugin and of Minecraft. To turn it off, set `update-check: false` in `config.yml`

## Compatibility

The plugin is built against the Paper 1.20.6 API. Newer features are detected at startup and used when
present (the log shows `Server features: ...`).

| Feature | Used on | Older versions |
|---|---|---|
| Pause-when-empty handling | 1.21.2+ | servers never pause, nothing needed |
| `GameRules` constants | 26.x | classic `GameRule` constants |
| `Mob#setPersistenceRequired` | 26.3+ | `setRemoveWhenFarAway(false)` |
| Command hidden without permission | 1.21+ | still enforced, but listed in tab completion |

Tested on 1.20.6, 1.21.1, 1.21.4, 1.21.8, 1.21.11, 26.1.2, 26.2 and 26.3.

## Building and testing

```bash
./gradlew build                                   # compile, unit tests, build/libs/TickCapacity-<version>.jar
./gradlew runServer                               # local Paper test server with the plugin
scripts/smoke-test.sh 1.20.6 1.21.4 26.3          # real servers: every command and a short benchmark
```

The smoke test downloads Paper (checksum verified) into `run/smoke/<version>/`. GitHub Actions runs the
unit tests and the smoke test for every supported version; versions before 26 run on Java 21.

| Package | |
|---|---|
| `core` | Statistics and estimation, no Bukkit dependency, unit tested |
| `bench` | Benchmark: runner, virtual players, terrain loading, world handling |
| `monitor`, `sampling` | Tick timing, JVM metrics, sampling to CSV |
| `capacity` | Cached estimates and calibration |
| `display`, `alert` | Boss bar / action bar / tab list, alerts |
| `report`, `command` | Chat screens, reports, the `/tc` command |
| `compat` | Differences between server versions |

## License

[MIT](LICENSE)
