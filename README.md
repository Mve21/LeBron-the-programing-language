# LeBron Language 🏀

A toy programming language with basketball-themed syntax, built from scratch in Java. The project currently implements the **front end of a compiler** — a hand-written lexer and a recursive-descent parser that produce a fully typed AST, visualized both as an ASCII tree and as JSON.

Every keyword in the language is a basketball (and LeBron James) reference: types are shot types, operators are plays, and digits are members of the James family. Source files use the `.le` extension.

```
(* Computes the n-th Fibonacci number *)
|Dunk LeFib(Dunk LeN){|
|Dunk LeA from Bronny|
|Dunk LeB from Zhuri|
|Dunk LeTmp|
|L-train(Dunk LeI from Bronny, LeI good LeN, LeI from LeI passes-to Zhuri){|
    |LeTmp from LeA passes-to LeB|
    |LeA from LeB|
    |LeB from LeTmp|
|}|
|Ohio LeA|
|}|

|Dunk Cleveland{|
|Dunk LeResult from LeFib(Zhuri_Bronny)|
|LePrint(LeResult)|
|Ohio Bronny|
|}|
```

The equivalent C program:

```c
int fib(int n) {
    int a = 0, b = 1, tmp;
    for (int i = 0; i < n; i = i + 1) {
        tmp = a + b;
        a = b;
        b = tmp;
    }
    return a;
}

int main() {
    int result = fib(10);
    print(result);
    return 0;
}
```

## Language Tour

### Source format and comments

Code is written line by line, with every code line wrapped in pipes: `|...|`. **Any non-empty line that is not wrapped in pipes is a comment** and is skipped entirely — no special comment syntax needed:

```
This whole line is a comment.
|Dunk LeScore from Gloria|     <- this is code
(* so is this style, if you like it *)
```

### Identifiers

All user-defined names (variables, functions) must start with the prefix `Le`: `LeScore`, `LeFib`, `LeArr`.

### Numbers

There are no digit characters. Digits are written as names from LeBron's family and nicknames:

| Digit | Word | Digit | Word |
|-------|----------|-------|------------|
| 0 | `Bronny` | 5 | `Gloria` |
| 1 | `Zhuri` | 6 | `Bryce` |
| 2 | `LeBron` | 7 | `King` |
| 3 | `James` | 8 | `Goat` |
| 4 | `Savannah`| 9 | `Sunshine` |

- `_` joins digits into multi-digit numbers: `Zhuri_Bronny` = `10`, `King_Goat` = `78`
- `.` is the decimal point: `Zhuri.Bronny_Gloria` = `1.05`
- A multi-digit number must not start with zero: `Bronny_Zhuri` is a lexical error

### Keywords

| Category | Keyword | Meaning |
|----------|---------------|---------|
| **Types** | `Dunk` | `int` |
| | `Lay-up` | `float` |
| | `Jelly` | `double` |
| | `Middie` | `bool` |
| | `Three` | `char` |
| | `Block` | `string` |
| **Program** | `Cleveland` | `main` function |
| | `Ohio` | `return` |
| | `Glaze` | constant definition (`#define`) |
| **I/O** | `LePrint(x)` | print |
| | `LeScan(x)` | read input |
| **Operators** | `from` | assignment (`=`) |
| | `passes-to` | addition (`+`) |
| | `fouled-by` | subtraction (`-`) |
| | `alley-oop-to`| multiplication (`*`) |
| | `blocked-by` | division (`/`) |
| | `%` | modulo |
| | `dunks-on` | exponentiation |
| | `Brick` | unary minus |
| **Comparison** | `good` | `<` |
| | `not-bad` | `<=` |
| | `bad` | `>` |
| | `not-good` | `>=` |
| | `coast-to-coast` | `==` |
| | `chase-down` | `!=` |
| **Logic** | `and`, `or` | `&&`, `\|\|` |
| **Control flow** | `LBJ` | `if` |
| | `Bron-Bron` | `else if` |
| | `Chosen-one` | `else` |
| | `L-train` | `for` |
| | `LeGoat` | `while` |

### Declarations, arrays and constants

```
|Dunk LeX, LeY from Gloria, LeZ|          declaration list with optional initializers
|Dunk LeArr[Zhuri_Bronny]|                array of 10 ints
|Dunk LeMat[James][James]|                3x3 matrix
|LeMat[Bronny][Zhuri] from LeArr[LeBron]| indexing works in reads and writes
|Glaze LeMax King_Gloria|                 top-level constant: LeMax = 75
```

### Control flow

```
|LBJ(LeX good LeY and LeX bad Bronny){|
    |LePrint(LeX)|
|}|
|Bron-Bron(LeX coast-to-coast LeY){|
    |LePrint(LeY)|
|}|
|Chosen-one{|
    |LePrint(Bronny)|
|}|

|LeGoat(LeI good Zhuri_Bronny){|              while loop
    |LeI from LeI passes-to Zhuri|
|}|

|L-train(Dunk LeI from Bronny, LeI good Gloria, LeI from LeI passes-to Zhuri){|
    |LePrint(LeI)|                            for loop: init, condition, update
|}|
```

### Functions

```
|Dunk LeCalc(Dunk LeX, Dunk LeY){|     typed function with return
|Ohio LeX passes-to LeY|
|}|

|LeShout(Dunk LeTimes){|               void function (no return type, no return)
|LePrint(LeTimes)|
|}|
```

Every program must contain a main function: `|Dunk Cleveland{|` ... `|Ohio Bronny|` `|}|`.

The full grammar in EBNF, together with all lexical conventions, lives in
[`src/main/resources/Gramatika_LeBron_jezika.txt`](src/main/resources/Gramatika_LeBron_jezika.txt).

## What the project does

The pipeline currently has two phases:

1. **Lexer** (`src/main/java/lexer`) — a hand-written scanner that handles the pipe/comment convention, converts digit-words into numeric literals (including floats), classifies keywords vs. `Le`-identifiers, and reports lexical errors with exact line/column positions.
2. **Parser** (`src/main/java/parser`) — a recursive-descent parser that builds a typed AST (`parser/ast`). Statement and expression nodes implement the **Visitor pattern** (`Stmt.Visitor`, `Expr.Visitor`), which is used by:
   - `PrettyPrinter` — renders the AST as an ASCII tree and as pretty-printed JSON (via Gson),
   - `ExprPrinter` — renders any expression subtree back into readable infix form.

For a valid program the output contains three sections: a formatted **token table**, the **AST tree**, and the **JSON dump** of the tree. For an invalid program you get a precise error such as:

```
Error: LEXER > Multi-digit number starting with 0 at line 3, col 19
Error: PARSER > Expected ')' after condition, got: NEWLINE at line 6, col 32
```

## Getting started

Requirements: **JDK 21+** and **Maven**.

```bash
mvn compile
mvn exec:java -Dexec.mainClass=application.Application -Dexec.args=src/main/resources/primer1.le
```

Or from an IDE: run `application.Application` with a path to a `.le` file as the only argument.

## Example programs

Eleven examples live in [`src/main/resources`](src/main/resources):

| File | Demonstrates |
|------|--------------|
| `primer1.le` | `Glaze` constant, function definition and call |
| `primer2.le` | float literals, unary minus, `if` |
| `primer3.le` | `for` loop |
| `primer4.le` | ❌ lexical error: unknown keyword, illegal character |
| `primer5.le` | ❌ lexical error: multi-digit number starting with 0 |
| `primer6.le` | ⚠️ semantic error (undeclared variable) — parses today, will be caught by the semantic phase |
| `primer7.le` | ❌ syntax error: missing `)` in function header |
| `primer8.le` | ❌ syntax error: missing `)` in `while` |
| `primer9.le` | ❌ syntax error: `:` instead of `from` |
| `primer10.le` | `if` / `else if` / `else` chain |
| `primer11.le` | arrays, matrices, indexed assignment, `LeScan` into an element, decimals, exponentiation |

## Roadmap

The goal is to make LeBron programs actually run. Planned phases:

1. **Semantic analysis** — symbol table with scopes, type checking with implicit numeric conversions (`int → float → double`), function arity/type checks, return-type validation. The visitor infrastructure is already in place for this.
2. **Bytecode compiler** — a custom stack-machine instruction set (~30 opcodes), a code generator implemented as another AST visitor, jump backpatching for control flow.
3. **Virtual machine** — operand stack, call frames, array support; executes the generated bytecode.
4. **Language extensions** — bool literals and bool conditions, string/char literals, `break`/`continue`, `do-while`.

## Project structure

```
src/main/java
├── application/Application.java    entry point: file → tokens → AST → printouts
├── lexer/
│   ├── Lexer.java                  tokenizer: keywords, identifiers, number-words
│   ├── ScannerCore.java            low-level cursor: lines, columns, comment skipping
│   └── token/                      Token, TokenType, TokenFormatter
└── parser/
    ├── Parser.java                 recursive-descent parser
    ├── ast/                        AST nodes + Visitor interfaces
    ├── PrettyPrinter.java          AST → ASCII tree / JSON (Stmt.Visitor)
    ├── ExprPrinter.java            AST → infix text (Expr.Visitor)
    └── Types.java                  type model
```

## Authors

Built by **Miloš Veličković** and **Boris** as a compiler-construction university project, since extended and maintained as a personal project.
