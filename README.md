# EPSSim — Educational Process Scheduling Simulator

EPSSim is a Java-based CPU scheduling simulator designed for teaching operating systems courses. It runs ten scheduling algorithms simultaneously on the same randomly generated workload, collects performance metrics for each, and outputs a side-by-side comparison that lets students observe the trade-offs between algorithms under controlled, reproducible conditions.

## Features

- **Ten scheduling algorithms** — two classical and eight modern variants (see [Algorithms](#algorithms))
- **Simultaneous comparison** — all algorithms run on the same process set, so results are directly comparable
- **Reproducible experiments** — configurable random seed ensures the same workload can be regenerated across sessions
- **Detailed step-by-step output** — at each scheduling decision the simulator prints the ready queue state and the selected process
- **Configurable parameters** — per-algorithm tuning via `config.properties` (quantum, thresholds, weights, etc.)
- **Data export** — results can be exported to CSV and TXT for further statistical analysis (e.g., with R)

## Requirements

- Java <!-- TODO: minimum version, e.g. 11 --> or higher
- <!-- TODO: build tool — Maven / Gradle / plain javac -->

## Getting Started

```bash
# Clone the repository
git clone https://github.com/<!-- TODO: username -->/EPSSim.git
cd EPSSim

# Build
<!-- TODO: e.g. mvn package  /  gradle build  /  javac -d out src/**/*.java -->

# Run
<!-- TODO: e.g. java -jar target/epssim.jar  /  java -cp out App -->
```

At startup the simulator prompts for three values:

| Prompt | Description |
|--------|-------------|
| Number of processes | How many processes to generate |
| Maximum burst time (BT) | Upper bound for randomly generated burst times |
| Maximum arrival time (AT) | Upper bound for randomly generated arrival times |

## Configuration

Algorithm behaviour is controlled through `config.properties` in the project root. Each algorithm has its own key:

```properties
# Example entry — ETS algorithm
ETS.parameters=1.0,5,100,MEDIA,0.5,false

# Random seed (remove or set to 0 for a different workload each run)
seed=42
```

Set `seed` to a fixed value to reproduce the exact same process set in every run — useful for classroom demonstrations and controlled experiments.

## Algorithms

| ID | Name | Type |
|----|------|------|
| RR | Round Robin | Classical |
| SJF | Shortest Job First | Classical |
| ADRR | Adaptive Dynamic Round Robin | Modern |
| MMRR | Min-Max Round Robin | Modern |
| K-Factor | K-Factor | Modern |
| DMLFQ | Dynamic Multilevel Feedback Queue | Modern |
| ETS | Estimated Time Slice | Modern |
| PBRR | Priority-Based Round Robin | Modern |
| IRR | Improved Round Robin | Modern |
| MTSJRR | Mean Time Slice with Job-Ratio Round Robin | Modern |

## Output Metrics

| Metric | Meaning |
|--------|---------|
| MTT | Mean Turnaround Time |
| MWT | Mean Waiting Time |
| NCS | Number of Context Switches |
| NS | Number of Sortings |

Results are printed to the console after all algorithms finish. To save them, enable CSV/TXT export in `config.properties`:

```properties
export.csv=true
export.txt=true
```

## Project Structure

```
App.java                  Entry point
Scheduler.java            Central coordinator
CPU.java                  CPU model
Process.java              Process representation
Algorithm.java            Abstract base class
  ├── RoundRobin.java
  ├── ShortestJobFirst.java
  ├── ADRR.java
  ├── MMRR.java
  ├── KFactor.java
  ├── DMLFQ.java
  ├── ETS.java
  ├── PBRR.java
  ├── IRR.java
  └── MTSJRR.java
config.properties         Per-algorithm configuration
```

## Citation

If you use EPSSim in your research or teaching, please cite:

```bibtex
@inproceedings{epssim2025,
  author    = {<!-- TODO: authors -->},
  title     = {{EPSSim}: Aprendiendo Planificación del Procesador mediante la Simulación},
  booktitle = {Actas de las XXX Jornadas sobre la Enseñanza Universitaria de la Informática (JENUI)},
  year      = {2025}
}
```

## License

This project is licensed under the [MIT License](LICENSE).

```
MIT License

Copyright (c) 2025 <!-- TODO: author name(s) -->

Permission is hereby granted, free of charge, to any person obtaining a copy
of this software and associated documentation files (the "Software"), to deal
in the Software without restriction, including without limitation the rights
to use, copy, modify, merge, publish, distribute, sublicense, and/or sell
copies of the Software, and to permit persons to whom the Software is
furnished to do so, subject to the following conditions:

The above copyright notice and this permission notice shall be included in all
copies or substantial portions of the Software.

THE SOFTWARE IS PROVIDED "AS IS", WITHOUT WARRANTY OF ANY KIND, EXPRESS OR
IMPLIED, INCLUDING BUT NOT LIMITED TO THE WARRANTIES OF MERCHANTABILITY,
FITNESS FOR A PARTICULAR PURPOSE AND NONINFRINGEMENT. IN NO EVENT SHALL THE
AUTHORS OR COPYRIGHT HOLDERS BE LIABLE FOR ANY CLAIM, DAMAGES OR OTHER
LIABILITY, WHETHER IN AN ACTION OF CONTRACT, TORT OR OTHERWISE, ARISING FROM,
OUT OF OR IN CONNECTION WITH THE SOFTWARE OR THE USE OR OTHER DEALINGS IN THE
SOFTWARE.
```
