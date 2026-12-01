# Digital Circuit Simulator
**BITS Pilani, Hyderabad Campus — OOP Project**
* Malav Patel | B Narayana Chandrabose Reddy | Meemansa Kapur*
* 2023A3PS0357H | 2023A3PS0313H | 2022B2A31833H


## How to Run

### Option A — VS Code (Recommended)
1. Install **Extension Pack for Java** from VS Code marketplace
2. Open this folder in VS Code: `File > Open Folder`
3. Wait for Java project to load (bottom status bar shows "Java" icon)
4. Press **F5** or click `Run > Start Debugging`
5. Select **"Run Digital Circuit Simulator"**

### Option B — Run the JAR directly
```bash
java -jar DigitalCircuitSimulator.jar
```

### Option C — Compile and run manually
```bash

javac --release 11 -d out -sourcepath src $(find src -name "*.java")
java -cp out simulator.gui.CircuitSimulator
```

**Requirement:** Java 11 or higher.

---

## How to Use

### Adding Components
| Button | What it adds |
|--------|-------------|
| AND    | AND logic gate (2 inputs, 1 output) |
| OR     | OR logic gate (2 inputs, 1 output) |
| NOT    | NOT gate / inverter (1 input, 1 output) |
| XOR    | XOR gate (2 inputs, 1 output) |
| SW     | Switch — interactive input (click to toggle) |
| LED    | LED — visual output indicator |

Select a component button, then **click anywhere on the canvas** to place it.
Components auto-avoid overlapping each other.

### Connecting with Wires
1. Select the **`~ Wire`** tool (or press **W**)
2. Click a **numbered node dot** on any component to start a wire
3. Click another **numbered dot** to complete the connection
4. Wires are routed with L-shaped paths; they can visually cross

**Node colors:**
- 🔵 Blue dot = OUTPUT node (signal source)
- 🟠 Orange dot = INPUT node (signal destination)
- Active (HIGH) wires turn orange during simulation

### Simulating
- **Click a Switch** (SELECT tool) to toggle it ON/OFF
- Press **Run** or **F5** to re-evaluate the circuit
- **LEDs glow orange** when their input is HIGH (logic 1)
- Short circuit check runs automatically on simulation

### Open Pin Defaults (as per spec)
- Unconnected **Switch output** → HIGH (1, VCC)
- Unconnected **LED input** → LOW (0, GND)

### Truth Table
- Click **Table** (Ctrl+T) to generate all 2ⁿ switch combinations
- Green cells = LED ON, Red cells = LED OFF
- Export to CSV with the Export button

### Short Circuit Detection
- Click **Short?** to check explicitly
- A short circuit is flagged when:
  1. Two OUTPUT nodes with conflicting values are directly wired together, OR
  2. A single INPUT node is driven by two sources with different values

### Saving / Loading
- **Ctrl+S** — Save circuit (`.dcs` JSON format)
- **Ctrl+O** — Load a previously saved circuit
- **New** — Start fresh (confirms before clearing)

### Keyboard Shortcuts
| Key       | Action                  |
|-----------|-------------------------|
| Esc       | Switch to SELECT tool   |
| W         | Switch to WIRE tool     |
| Delete    | Delete selected component |
| Ctrl+S    | Save                    |
| Ctrl+O    | Load                    |
| Ctrl+T    | Truth Table             |
| F5        | Run simulation          |

---

## Project Structure

```
DigitalCircuitSimulator/
├── src/
│   └── simulator/
│       ├── model/              ← Domain model (OOP layer)
│       │   ├── CircuitComponent.java   (abstract base)
│       │   ├── LogicGate.java          (AND/OR/NOT/XOR)
│       │   ├── Switch.java             (interactive input)
│       │   ├── LED.java                (visual output)
│       │   ├── Node.java               (numbered connection pin)
│       │   ├── Wire.java               (node-to-node connection)
│       │   ├── Circuit.java            (central container)
│       │   └── GateType.java           (enum)
│       ├── service/            ← Business logic
│       │   ├── Simulator.java          (signal propagation)
│       │   └── TruthTable.java         (2ⁿ enumeration)
│       ├── persistence/        ← Save/Load
│       │   └── FileManager.java        (JSON .dcs format)
│       └── gui/                ← Swing presentation
│           ├── CircuitSimulator.java   (JFrame, main entry)
│           ├── CircuitCanvas.java      (JPanel, drawing + interaction)
│           └── TruthTableDialog.java   (truth table viewer)
├── out/                        ← Compiled classes (generated, not in Git)
├── DigitalCircuitSimulator.jar ← Runnable JAR
├── .vscode/
│   ├── launch.json
│   └── settings.json
└── README.md
```


