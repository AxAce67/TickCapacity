# How the estimate is calculated

**English** | [日本語](estimate.ja.md)

The long version of what the [README](../README.md) says, with the statistics.

## From everyday play

Each 10-second sample stores the online player count with the tick time distribution, CPU, memory, GC, loaded chunks,
entities and newly generated chunks.

- Samples are grouped by player count and the median tick time (MSPT) of each group is used, so autosaves and other spikes
  do not distort the result.
- A weighted line `MSPT = base + k × players` is fitted. With enough data an upward-curving model is also tried and used
  when it fits clearly better, so the limit is not too high on servers that slow down quickly near it.
- Recommended: mean MSPT ≤ 30 ms and 95th percentile ≤ 50 ms. Limit: mean MSPT 50 ms.
- The interval is the wider of the regression band and a bootstrap over one-hour blocks. Samples taken in the same hour are
  not independent, and ignoring that makes intervals far too narrow.
- Confidence depends on how far the answer is beyond the busiest measured hour, how many different player counts were seen,
  the interval width and the length of the history (less than 3 days caps it at "medium").

`/tc capacity` also shows how capacity changes with play style (quiet, typical, lots of exploration) and which hours are
busiest.

## Benchmark

Virtual players are added in a separate world with a fixed seed. One virtual player is a square of ticking chunks the size
of your simulation distance plus 45 mobs (configurable).

- Steps adapt: large while there is headroom, small near the limit.
- Before each measurement it waits until the server has settled after loading the new chunks.
- Load that is too heavy while being added is taken back and a smaller step is tried.
- It stops right away when the heap is about to run out.
- Mobs are never saved to disk. The world stays loaded but empty afterwards, so the next run can use the same terrain.

### Why virtual players are lighter

Without a real player nearby, Minecraft skips mob spawning and random ticks in a chunk, so the load often stops growing
after a dozen or so. The plugin detects this, marks the result as low confidence and shows it as a rough guide.

### Making it more realistic

Add this to `spigot.yml` and restart the server:

```yaml
world-settings:
  tickcapacity_benchmark:
    entity-activation-range:
      animals: 0
      monsters: 0
      raiders: 0
      misc: 0
```

## Correcting the benchmark

Once real data reaches medium confidence and a benchmark exists on the same hardware and view/simulation distance, the ratio
between real and virtual per-player cost is stored in `calibration.json`. Later benchmarks, for example after a hardware
upgrade, are then converted to real-player numbers.
