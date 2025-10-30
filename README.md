# AlJazari Line Syntax Validator (Java)

A tiny Java tool that validates each line of an AlJazari assembly-like program. It checks command names, operand counts/types, and label/address syntax — and reports precise, human-readable errors.

- Entry point: `src/Main.java`
- Parser core: `src/AlJazariParser.java`
- Input file: `program.txt` (in the project root)

## What it validates

- Commands and expected operand counts
- Operand forms:
  - Registers: AX, BX, CX, DX
  - 8-bit decimal literals: 0..255 (e.g., `9`, `220`)
  - 8-bit memory access: `[0..255]` (e.g., `[220]`)
- Labels and addresses:
  - Label definition at start of a line: `ETIKET1:` .. `ETIKET10:`
  - Jump target (address) operand: `ETIKET1` .. `ETIKET10`

## Grammar (BNF-ish)

```
<line>        ::= <empty>
               | <command>
               | <label> <command>
<label>       ::= "ETIKET" <d1..10> ":"
<address>     ::= "ETIKET" <d1..10>
<command>     ::= <cmd2> <op> <op>
               |  <cmd1> <op>
               |  <cmdj> <address>
<cmd2>        ::= ATM | TOP | CRP | CIK | BOL | VE | VEY
<cmd1>        ::= DEG | OKU | YAZ
<cmdj>        ::= DE | DED | DB | DBE | DK | DKE | D
<op>          ::= AX | BX | CX | DX | <num8> | "[" <num8> "]"
<num8>        ::= decimal integer in [0, 255]
<d1..10>      ::= integer in [1, 10]
```

## Supported commands

- Two operands: `ATM`, `TOP`, `CRP`, `CIK`, `BOL`, `VE`, `VEY`
- One operand: `DEG`, `OKU`, `YAZ`
- One address: `DE`, `DED`, `DB`, `DBE`, `DK`, `DKE`, `D`

## Constraints (per assignment)

To keep things low-level, the parser does manual character scanning only:
- Not used: `split()`, `trim()`, `substring()`, regular expressions
- Tokenization is implemented with simple loops over characters

## Project structure

```
odev_2/
├─ src/
│  ├─ Main.java             # reads program.txt, validates each line, prints errors
│  └─ AlJazariParser.java   # pure line validator (no file I/O)
├─ program.txt              # sample program to validate
├─ README.md
└─ odev_2.iml               # IDE metadata
```

## Prerequisites

- JDK 8+ on Windows (macOS/Linux also fine, adjust commands accordingly)
- Optional: IntelliJ IDEA or any Java IDE

## Build and run (Windows CMD)

1) Open Command Prompt and change to the project directory:

```bat
cd /d "C:\Users\abdul\program yapisi ve anlama\odev_2"
```

2) Compile to the `out` folder:

```bat
if not exist out mkdir out
javac -d out src\*.java
```

3) Run:

```bat
java -cp out Main
```

By default, `Main` reads `program.txt` from the project root. To validate a different file name, change the variable `dosya` in `Main.java`.

## Example: current sample input and output

Input file `program.txt` (included):

```
OKU AX
OKU BX
ATM CX 9
ATN DX BX
CIK AX BX
DB ETIKET1
CIK [220] CX
D ETIKET2
ETIKET1: CIK CXDX
ETIKET2: YAZ DM
YAZ CX
```

Run output:

```
Syntax Error: Line 4 -> ATN DX BX
Reason: Unknown command: 'ATN'.
----------------------------------------
Syntax Error: Line 9 -> ETIKET1: CIK CXDX
Reason: Command 'CIK' requires 2 operands.
----------------------------------------
Syntax Error: Line 10 -> ETIKET2: YAZ DM
Reason: Invalid operand: 'DM'.
----------------------------------------
Syntax errors found in the file.
```

Try fixing the errors (e.g., change `ATN` to `ATM`, make `ETIKET1: CIK CX DX`, and use a valid operand like `AX`), then re-run to get:

```
File successfully validated. No syntax errors.
```

## Tips

- Multiple spaces or tabs between tokens are fine; the tokenizer collapses whitespace.
- Empty lines are allowed.
- Labels must be at the very start of the line (e.g., `ETIKET3:`) and must be followed by a command on the same line.
- Jump targets must be in the range `ETIKET1`..`ETIKET10`.

## License

MIT — see the SPDX header in `AlJazariParser.java`.

## Author
A.Gazel
