Measures how hard your server is working and estimates how many players fit. You get a recommended number, where the game is still smooth, and a limit, where 20 TPS can no longer be held. If there is not enough data, it says so.

```
━━━━ TickCapacity ━━━━
● Smooth  TPS 20.0 · load 24%
Players 12 / rec. 28 / limit 49 (medium)
✔ No problems
➤ ~2 more day(s) to high confidence [open]
```

## Features

- Works out the number from normal play. Each number also says how sure it is
- Before your server opens, a benchmark can add virtual players instead. It runs in a world of its own and does not touch yours
- Shows what is causing lag and what you could do about it
- Keeps TPS and player counts on screen in the boss bar, action bar or tab list
- Tells admins, and Discord if you like, when lag goes on for a while or more players are on than recommended
- Writes a report with charts to a file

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

## Requirements

- Paper 1.20.6 to 26.3, or a fork such as Purpur. It does not run on Spigot or Folia
- Java 21 or newer
- Messages are in English and Japanese, in the language of each player's game. You can also set `language` in `config.yml`
- Sends anonymous usage statistics (server version, number of players and the like) to [bStats](https://bstats.org). To turn it off, set `enabled: false` in `plugins/bStats/config.yml`

This is a beta. If something is wrong, please report it on [GitHub](https://github.com/AxAce67/TickCapacity/issues).
