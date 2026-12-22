# MicroJava Compiler

A compiler in Java for **MicroJava**, a small Java-like language, that produces bytecode for the MicroJava virtual machine. It covers every phase of the compiler: lexical analysis, LALR(1) parsing with an abstract syntax tree, semantic analysis over a symbol table, and code generation.

The language was extended with a built-in **`set`** type and set operations.

Course project – Compiler Construction 1, School of Electrical Engineering, University of Belgrade.

```
 .mj source ──▶ Lexer (JFlex) ──▶ Parser (CUP, LALR(1)) ──▶ AST ──▶ SemanticPass ──▶ CodeGenerator ──▶ .obj (MicroJava VM bytecode)
```

---

## Language features

- **Program structure:** `program` with global constants, variables and arrays, followed by method declarations with formal parameters and local variables
- **Types:** `int`, `char`, `bool`, arrays, `void` methods, and the extension type `set`
- **Statements:**
  - assignment, `++`, `--`
  - `if` / `else`, including the dangling-else form, resolved in the grammar with matched/unmatched statements
  - `do … while (cond, stmt)` with `break` and `continue`; the condition can be followed by an extra statement
  - `return`, `read(…)`, `print(…)`, `print(ord(…))`
  - method calls
- **Expressions:** `+ - * / %`, unary minus, relational operators `== != < > <= >=`, logical `&&` / `||`, `new T[n]`, array indexing, function calls
- **Set extension:**
  - `add(s, x)` inserts an element if it is not already present
  - `addAll(s, arr)` inserts all elements of an array
  - `s1 = s2 union s3` computes a set union
  - `print(s)` prints every element
- **`map` operator:** `f map arr` applies function `f` to every element of `arr` and returns the sum of the results

---

## Compiler phases

### 1. Lexical analysis (JFlex)
The scanner is generated from `spec/mjlexer.lex`. It recognises keywords (including the extension keywords `union`, `map`, `add`, `addAll`, `ord`), identifiers, numeric, character and boolean literals, operators and `//` comments (handled in a separate lexer state), and tracks the line and column of every token. Consecutive invalid characters are grouped and reported as one lexical error with the line and column where they start; scanning then continues.

### 2. Syntax analysis (CUP, LALR(1))
`MJParser` is generated from the CUP grammar (`spec/mjparser.cup`). The grammar avoids the dangling-else ambiguity through separate matched and unmatched statements, and its labelled productions build an **abstract syntax tree** (classes in `rs.ac.bg.etf.pp1.ast`) that is traversed later with the Visitor pattern. **Error recovery:** on a syntax error inside a statement, the parser skips to the next `;`, reports the line, and keeps parsing.

### 3. Semantic analysis (`SemanticPass`)
A visitor over the AST that uses the MicroJava symbol table (`Tab`). It:
- opens and closes scopes for the program and each method, and inserts constants, variables, arrays and parameters;
- resolves type names, including the extension types `bool` and `set`;
- type-checks assignments, arithmetic, array indexing, `new`, `print`, function calls and `return` against the method's return type;
- reports semantic errors with line numbers: undeclared names, assignment to a constant, a non-function used as a call, a missing `return`, incompatible types, and so on.

### 4. Code generation (`CodeGenerator`)
A second visitor that emits MicroJava VM bytecode through `rs.etf.pp1.mj.runtime.Code`:
- method frames (`enter` / `exit`), with formal parameters and local variables counted by `CounterVisitor`;
- `call` with relative offsets, and an entry point set to `main`;
- arithmetic, array access (`aload` / `astore`, `newarray`) and `print` / `bprint` for `int` and `char`;
- control flow with forward jumps patched afterwards (`putFalseJump`, `fixup`) for `if` / `else`, `do-while`, `break` and `continue`;
- sets implemented as an array plus a hidden element counter, with insert, union and duplicate checks generated as loops in VM bytecode.

---

## Project layout

```
spec/                      mjlexer.lex (JFlex), mjparser.cup (CUP grammar with AST labels),
                           mjparser_astbuild.cup (generated grammar with AST-building actions)
src/rs/ac/bg/etf/pp1/      Yylex, MJParser, sym (generated), SemanticPass, CodeGenerator,
                           CounterVisitor, RuleVisitor
src/rs/ac/bg/etf/pp1/ast/  AST node classes (generated from the grammar)
lib/                       JFlex, CUP, mj-runtime, symboltable, log4j
test/                      example MicroJava programs
```

## Build and run

Requirements: Java (JDK 8+). JFlex, CUP, the MicroJava runtime, the symbol table library and log4j are in `lib/`.

1. Generate the lexer from `spec/mjlexer.lex` (JFlex), and the AST classes and parser from `spec/mjparser.cup` (CUP with AST generation).
2. Compile the sources together with the libraries in `lib/`.
3. Run the compiler on a `.mj` program to get a `.obj` file, then run it on the MicroJava VM (`rs.etf.pp1.mj.runtime.Run`). The disassembler (`rs.etf.pp1.mj.runtime.disasm`) prints the generated bytecode.

Values for `read(…)` are taken from `input.txt`, one number per line.
