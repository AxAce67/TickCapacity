Use `/tc` to estimate how many players your server can handle based on normal play. It shows a recommended player count for smooth play and a separate estimate of when the server will fall below 20 TPS.

## What it shows

### Read the estimate

![The /tc screen](../images/dashboard.webp)

Check the confidence shown beside the estimate. If there is too little data, let people play as usual and check `/tc` again after a few days with different numbers of players online.

### Test before opening the server

![Preparing terrain for successive benchmark stages](../images/bench-en.gif)

When the server is empty, run `/tc bench start` to add virtual players in a separate test world. They put less load on the server than real players, so treat the result as a starting point.

### Read the confidence level

![The test reaches nine virtual players and finishes with low confidence](../images/benchmark.gif)

We shortened each stage to nine seconds and added three virtual players at a time. The final count of ten includes one camera account and nine virtual players. The test never reached the tick time limit, so the estimate of 235 players has low confidence.

### Save a report

![The report: how many players the server can take](https://shelf.aki.sh/media/db6c5547e4b93b14cc246ed34dcc521d3d1fe57afdd3d83085012ce4baf8c0e5)

Run `/tc report` to save an HTML report with charts and a Markdown file. Save a report before and after changing a setting to compare the results.

### Lag only in the evening?

Use `/tc capacity details` to compare times of day. During the next busy period, open `/tc perf` to see which worlds take the most processing time before you change the player limit.

## Features

- Shows what is causing lag and what you could do about it
- Keeps TPS and player counts on screen in the boss bar, action bar or tab list
- Tells admins, and Discord if you like, when lag goes on for a while or more players are on than recommended

## Getting started

1. Put the jar in `plugins/` and start the server. After 3 minutes it records a sample every 10 seconds.
2. Type `/tc` in the game. The last line tells you what to do next. Only operators can use it.
3. Then just play as usual. Check back after a few days to see how the estimates change.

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
