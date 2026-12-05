# Setup Instructions

## JDK version used

```
java version "17.0.12" 2024-07-16 LTS
Java(TM) SE Runtime Environment (build 17.0.12+8-LTS-286)
Java HotSpot(TM) 64-Bit Server VM (build 17.0.12+8-LTS-286, mixed mode, sharing)
javac 17.0.12
```

Any JDK **17 or newer** works. The screenshot below was taken in IntelliJ IDEA using OpenJDK 26.0.1, which the IDE downloaded. The project uses `switch` arrow syntax (`case 1 -> ...`), which needs Java 14+.

## Installing the JDK (Windows)

1. Download the JDK 17 (LTS) installer from Oracle or Eclipse Adoptium (Temurin).
2. Run the installer. The default path is something like `C:\Program Files\Java\jdk-17`.
3. Set the environment variables:
   - `JAVA_HOME` = `C:\Program Files\Java\jdk-17`
   - Add `%JAVA_HOME%\bin` to `Path`
4. Open a new terminal and check that it works:
   ```
   java -version
   javac -version
   ```

## Running "Hello World"

The program is in [`docs/HelloWorld.java`](HelloWorld.java):

```java
public class HelloWorld {
    public static void main(String[] args) {
        System.out.println("Hello, World!");
    }
}
```

Steps, run from the `docs` folder:

```
javac HelloWorld.java      # compiles source -> HelloWorld.class (bytecode)
java HelloWorld            # the JVM loads and runs the bytecode
```

Output:

```
Hello, World!
```

What happened:
1. `javac` (the compiler, part of the JDK) turned `HelloWorld.java` into `HelloWorld.class`, which holds **bytecode**.
2. `java` started a **JVM**, loaded the class, found `public static void main(String[] args)` and ran it.
3. `System.out.println` printed the text to the console.

### Screenshot

Hello World run inside IntelliJ IDEA. The console shows `Hello, World!` and `Process finished with exit code 0`:

![Hello World run in IntelliJ IDEA](images/hello_world.png)
