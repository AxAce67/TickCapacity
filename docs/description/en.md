Measures how hard your server is working and estimates how many players fit. You get a recommended number, where the game is still smooth, and a limit, where 20 TPS can no longer be held. If there is not enough data, it says so.

## What it shows

### How things are, and how many players fit

![The /tc screen](https://shelf.aki.sh/media/ffd6222b972b894f8a376994a8a5e569b065ce641c801e7c83460c7e3c2b3932)

`/tc` shows how hard the server is working, the recommended number and the limit, and what to do next. The numbers come from normal play, and each one also says how sure it is.

### Try it before you open

![A benchmark running](https://shelf.aki.sh/media/da9fdddb926011515043d1b053e0d3d042379d9d01173a1c5002b346898c3384)

Before your server opens, a benchmark can add virtual players instead. It runs in a world of its own and does not touch yours.

### Report

![The report: how many players the server can take](https://shelf.aki.sh/media/db6c5547e4b93b14cc246ed34dcc521d3d1fe57afdd3d83085012ce4baf8c0e5)

Write a report with charts to a file.

## Features

- Shows what is causing lag and what you could do about it
- Keeps TPS and player counts on screen in the boss bar, action bar or tab list
- Tells admins, and Discord if you like, when lag goes on for a while or more players are on than recommended

## Getting started

1. Put the jar in `plugins/` and start the server. After 3 minutes it records a sample every 10 seconds.
2. Type `/tc` in the game. The last line tells you what to do next. Only operators can use it.
3. Then just play as usual. After a few days the numbers are reliable.

If you cannot wait, run `/tc bench start` while nobody is online. It gives a rough number in 3 to 6 minutes. Virtual players are lighter than real ones, so a few days of real play tell you more.

## Commands

| Command | |
|---|---|
| `/tc` | How things are, and what to do next |
| `/tc capacity` | How many players fit |
| `/tc perf` | What is causing lag, and what to do about it |
| `/tc monitor` | Keep it on screen |
| `/tc bench start` | Start a benchmark |
| `/tc report` | Make a report with charts |

By default only operators can use these. The other commands, the settings and how the estimate works are in the [README](https://github.com/AxAce67/TickCapacity#readme).

## Troubleshooting

### It says there is not enough data

The calculation needs records with at least 3 different player counts, for example 1, 2 and 3 players. On a server where only one person plays, waiting does not help. For a rough number now, use `/tc bench start`.

### `/tc` does not work

By default only operators can use it. To show it to others, give them the `tickcapacity.use` permission.

### The benchmark does not start, or stops early

It does not start while someone other than you is online, and it stops when someone joins. Run it when nobody is there. `/tc bench start force` keeps going with players online, but they may notice lag.

It also stops when memory is about to run out. In that case, give the server more memory.

### The benchmark and the records of real play differ a lot

Trust the records of real play. Virtual players are lighter than real ones, so the benchmark tends to give a higher number.

## Requirements

- Paper 1.20.6 to 26.3, or a fork such as Purpur. It does not run on Spigot or Folia
- Java 21 or newer
- Messages are in English and Japanese, in the language of each player's game. You can also set `language` in `config.yml`

### Connections to other sites

- Sends anonymous usage statistics (server version, number of players and the like) to [bStats](https://bstats.org). To turn it off, set `enabled: false` in `plugins/bStats/config.yml`
- Asks [CraftShelf](https://shelf.aki.sh) twice a day whether a new version is out. It sends only the versions of this plugin and of Minecraft. To turn it off, set `update-check: false` in `config.yml`

This is a beta. If something is wrong, please report it on [GitHub](https://github.com/AxAce67/TickCapacity/issues).
