# JVM Basics

## JDK, JRE and JVM

| Term | Full form | What it is | Who needs it |
|------|-----------|------------|--------------|
| **JVM** | Java Virtual Machine | The engine that actually **runs** Java bytecode. It loads classes, checks them, manages memory (garbage collection) and turns bytecode into machine instructions (with the JIT compiler). | Everyone running Java |
| **JRE** | Java Runtime Environment | The **JVM plus the standard class libraries** (`java.lang`, `java.util`, ...) a program needs at runtime. | People who only *run* Java apps |
| **JDK** | Java Development Kit | The **JRE plus development tools**: `javac` (compiler), `jar`, `javadoc`, `jdb` (debugger), etc. | Developers who *write and compile* Java |

An easy way to remember it: **JDK ⊃ JRE ⊃ JVM**. The JDK contains everything in the JRE, and the JRE contains the JVM.

(Since Java 11, Oracle doesn't ship a separate JRE download. You install the JDK, which includes the runtime.)

## What is bytecode?

When you run `javac Student.java`, the compiler does **not** produce machine code for your CPU. It produces a `Student.class` file with **bytecode**, a compact set of instructions for the JVM, not for any real processor.

At runtime the JVM reads this bytecode. It interprets it and compiles frequently used parts ("hot" code) into native machine code with its Just-In-Time (JIT) compiler. So bytecode is the in-between format: lower-level than Java source, but not tied to any operating system or CPU.

## "Write once, run anywhere"

"Write once, run anywhere" (WORA) means you compile your Java program **one time**, and the same `.class` / `.jar` files run on Windows, Linux or macOS without changes or recompiling. This works because your code targets the JVM, not the operating system. Each platform has its own JVM that understands the same bytecode.

For example, the `LearnTrack` classes compiled on a Windows laptop can be copied to a Linux server and started with `java -cp out com.airtribe.learntrack.ui.Main`. The Linux JVM handles the platform-specific details. Developers write against one standard platform, and the JVM vendors handle the differences between machines.
