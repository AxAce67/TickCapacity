# Changelog

All notable changes to this project are documented here. Versions follow
[Semantic Versioning](https://semver.org/).

## 0.1.5 - 2026-12-24

- New look for the chat: a mark shows at a glance whether something worked, help has one command per line, and errors say what to do next
- The alert settings and the list of benchmark results are easier to read; each result has a button to compare it

## 0.1.4 - 2026-12-24

- `/tc capacity` and the reports are ready much sooner on servers with many days of data; the results are the same
- When `config.yml` has a mistake, `/tc admin reload` says so and keeps the settings as they were
- Fixed: after an empty server had paused, TPS looked far too low for about a minute
- Fixed: when the server crashed or was killed during a benchmark, `pause-when-empty-seconds` in `server.properties` stayed at 0. It is now put back at the next start
- Fixed: a benchmark could end at once, without a single stage, because creating its world counted as an overloaded server
- Fixed: after a step that was too heavy, the benchmark also gave up the smaller step before measuring it
- Fixed: settings that were reloaded during a benchmark were not used by the next one
- Fixed: a benchmark with several runs did not notice players who joined between two runs
- Fixed: normal play was measured, and alerts could be sent, while the benchmark world was still being given back
- Fixed: memory in use was reported too low with the G1 garbage collector until its first full pass
- Fixed: on a server that is never restarted, samples older than `retention-days` were not deleted
- Fixed: someone who lost the permission still saw the monitor after joining again, and nobody got it back after `/reload`
- Fixed: a sample cut off by a crash made the next one unreadable, and an incomplete benchmark result broke `/tc bench list`
- Fixed: the note that memory was the limit got lost once benchmarks were calibrated

## 0.1.3 - 2026-12-23

- With `language: auto`, every player reads messages in the language of their own game; until now everyone got the server's
- Fixed: a server with little memory could run out of it and crash while cleaning up after a benchmark. The chunks are now given back a few at a time
- Fixed: 0.1.2 showed up as 0.1.0 in `/plugins`

## 0.1.2 - 2026-12-23

- The hours chart in `/tc capacity` shows all 24 hours, with bars of equal width, instead of a lone square when there is little data

## 0.1.1 - 2026-12-23

- Sends anonymous usage statistics to bStats; turn it off in `plugins/bStats/config.yml`
- Fixed: the benchmark could take over, and delete, a world with the configured name that it had not created

## 0.1.0 - 2026-11-22

First public beta.

### Added

- Tick time (MSPT), TPS, CPU, memory, GC, chunk and entity monitoring.
- Samples every 10 seconds, stored as one CSV file per day.
- Capacity estimate from real gameplay: recommended and limit player counts with intervals and a
  confidence level; a curved model near saturation; hour-block bootstrap for honest intervals.
- Benchmark with virtual players in a dedicated world: adaptive stage sizes, waits for the server to settle
  before measuring, stays within the memory budget, rolls back steps that are too heavy, optional walking
  virtual players and repeated runs.
- Calibration of benchmarks against real gameplay data.
- Play style (exploration) and peak hour analysis.
- Bottleneck analysis with advice, and a shortcut to a spark profile.
- `/tc` dashboard with clickable screens for capacity, performance, benchmark and admin tasks.
- Live display in the boss bar, action bar and tab list.
- Alerts to admins, the console and Discord.
- Markdown and HTML reports with charts.
- English and Japanese messages.
- Support for Paper 1.20.6 through 26.x.

### Known limitations

- Virtual players are lighter than real ones (no mob spawning or random ticks without a real player
  nearby), so benchmark results are a rough guide. Real gameplay data is more reliable.
- Folia and Spigot are not supported.
