# Changelog

All notable changes to this project are documented here. Versions follow
[Semantic Versioning](https://semver.org/).

## 0.2.2 - 2026-12-30

### Fixed

- Included the bStats license in the plugin jar

## 0.2.1 - 2026-12-30

### Fixed

- Preparing the spawn area for a new benchmark world could briefly freeze the server
- A change in player count during a benchmark could skew the estimate
- Older valid results could be missed when several recent benchmarks had stopped early
- Reports written in the same second could overwrite one another

## 0.2.0 - 2026-12-25

### Added

- Admins and the console are told when a new version is out, with a link to what changed. `update-check: false` turns that off

## 0.1.5 - 2026-12-24

### Changed

- New look for the chat: a mark shows whether something worked, and commands can be clicked
- Errors say what to do next
- The alert settings and the list of benchmark results are easier to read; each result has a button to compare it

## 0.1.4 - 2026-12-24

### Changed

- `/tc capacity` and the reports are ready much sooner on servers with many days of data
- When `config.yml` has a mistake, `/tc admin reload` says so and keeps the settings as they were

### Fixed

- After an empty server had paused, TPS looked far too low for about a minute
- When the server crashed or was killed during a benchmark, `pause-when-empty-seconds` in `server.properties` stayed at 0
- A benchmark could end at once, without a single stage, because creating its world counted as an overloaded server
- After a step that was too heavy, the benchmark also gave up the smaller step before measuring it
- Settings that were reloaded during a benchmark were not used by the next one
- A benchmark with several runs did not notice players who joined between two runs
- Normal play was measured, and alerts could be sent, while the benchmark world was still being given back
- Memory in use was reported too low with the G1 garbage collector until its first full pass
- On a server that is never restarted, samples older than `retention-days` were not deleted
- Someone who lost the permission still saw the monitor after joining again, and nobody got it back after `/reload`
- A sample cut off by a crash made the next one unreadable, and an incomplete benchmark result broke `/tc bench list`
- The note that memory was the limit got lost once benchmarks were calibrated

## 0.1.3 - 2026-12-23

### Changed

- With `language: auto`, every player reads messages in the language of their own game

### Fixed

- A server with little memory could run out of it and crash while cleaning up after a benchmark
- 0.1.2 showed up as 0.1.0 in `/plugins`

## 0.1.2 - 2026-12-23

### Changed

- The hours chart in `/tc capacity` shows all 24 hours, with bars of equal width

## 0.1.1 - 2026-12-23

### Added

- Sends anonymous usage statistics to bStats; turn it off in `plugins/bStats/config.yml`

### Fixed

- The benchmark could take over, and delete, a world with the configured name that it had not created

## 0.1.0 - 2026-11-22

First public beta. Virtual players are lighter than real ones, so benchmark results are a rough guide. Folia and Spigot are not supported.

### Added

- Watches tick time (MSPT), TPS, CPU, memory, GC, chunks and entities, every 10 seconds
- Estimates how many players the server can take, from real play: a recommended number and a limit, with how sure they are
- A benchmark with virtual players in a world of its own, which backs off when a step is too heavy
- Benchmarks are corrected with data from real play
- Shows how much players explore, and the peak hours
- Says what slows the server down and what to do about it, with a shortcut to a spark profile
- `/tc` dashboard with clickable screens for capacity, performance, benchmark and admin tasks
- Live display in the boss bar, action bar and tab list
- Alerts to admins, the console and Discord
- Markdown and HTML reports with charts
- English and Japanese
- Works on Paper 1.20.6 to 26.x
