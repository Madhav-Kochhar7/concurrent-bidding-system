# Master Java Engineering & Project Guide
## Concurrent Online Auction System — Complete Syllabus Theory (Lectures 1–30) & Architectural Walkthrough

**Prepared by:** Senior Java Professor & Principal Architect Reference  
**Course Scope:** Lectures 1–30 (CE-1, CE-2, and CA-3 Project Milestone)  
**Target Codebase:** `concurrent_bidding_system` (Plain Java 8+ & JDBC with MySQL)

---

# Table of Contents

- [PART I: COMPLETE SYLLABUS THEORY (LECTURES 1–30)](#part-i-complete-syllabus-theory-lectures-130)
  - [Module 1: Core Java & Object-Oriented Engineering (Lectures 1–4 / CE-1)](#module-1-core-java--object-oriented-engineering-lectures-14--ce-1)
    - [Lecture 1: Object-Oriented Programming Concepts & Modeling](#lecture-1-object-oriented-programming-concepts--modeling)
    - [Lecture 2: Arrays, String Architecture, StringBuilder/StringBuffer & Wrappers](#lecture-2-arrays-string-architecture-stringbuilderstringbuffer--wrappers)
    - [Lecture 3: Exception Handling Architecture & Custom Exceptions](#lecture-3-exception-handling-architecture--custom-exceptions)
    - [Lecture 4: Integrated Console Coding, Debugging & Input Validation](#lecture-4-integrated-console-coding-debugging--input-validation)
  - [Module 2: Collections Framework & Concurrency Fundamentals (Lectures 5–14 / CE-2)](#module-2-collections-framework--concurrency-fundamentals-lectures-514--ce-2)
    - [Lecture 5: Collections Framework — Lists & Sets](#lecture-5-collections-framework--lists--sets)
    - [Lecture 6–7: Maps, Hashing Internals, Queues, Deques & Iterators](#lecture-67-maps-hashing-internals-queues-deques--iterators)
    - [Lecture 8: Ordering Contracts (`Comparable` vs `Comparator`) & `Collections` Utilities](#lecture-8-ordering-contracts-comparable-vs-comparator--collections-utilities)
    - [Lecture 9–10: Multiprogramming, Multithreading, Concurrency & Thread Primitives](#lecture-910-multiprogramming-multithreading-concurrency--thread-primitives)
    - [Lecture 11–12: Thread Lifecycle, States, Scheduling, Daemons & Priorities](#lecture-1112-thread-lifecycle-states-scheduling-daemons--priorities)
    - [Lecture 13–14: Shared State, Race Conditions, Critical Sections & `synchronized`](#lecture-1314-shared-state-race-conditions-critical-sections--synchronized)
  - [Module 3: Inter-Thread Communication, JDBC, Modern Java & File I/O (Lectures 15–27 / CA-3)](#module-3-inter-thread-communication-jdbc-modern-java--file-io-lectures-1527--ca-3)
    - [Lecture 15–16: Inter-Thread Communication (`wait`, `notify`, `notifyAll`) & Guarded Blocks](#lecture-1516-inter-thread-communication-wait-notify-notifyall--guarded-blocks)
    - [Lecture 17–18: JDBC Architecture, Relational Foundations, Drivers & `DriverManager`](#lecture-1718-jdbc-architecture-relational-foundations-drivers--drivermanager)
    - [Lecture 19: `Statement` vs `PreparedStatement`, Parameter Binding & Secure SQL](#lecture-19-statement-vs-preparedstatement-parameter-binding--secure-sql)
    - [Lecture 20: CRUD Operations, `ResultSet` Processing, ORM Mapping & Batching](#lecture-20-crud-operations-resultset-processing-orm-mapping--batching)
    - [Lecture 21–22: Lambda Expressions, Functional Interfaces & Method References](#lecture-2122-lambda-expressions-functional-interfaces--method-references)
    - [Lecture 23: Stream API Fundamentals, Pipelines, Laziness & Intermediate Operations](#lecture-23-stream-api-fundamentals-pipelines-laziness--intermediate-operations)
    - [Lecture 24: Introductory Generics, Type Erasure, Diamond Operator & Wildcards](#lecture-24-introductory-generics-type-erasure-diamond-operator--wildcards)
    - [Lecture 25: Java I/O Streams (`FileInputStream`/`OutputStream`, `FileReader`/`Writer`, `StreamTokenizer`)](#lecture-25-java-io-streams-fileinputstreamoutputstream-filereaderwriter-streamtokenizer)
    - [Lecture 26–27: File Handling + Collections Integration & Resource Safety](#lecture-2627-file-handling--collections-integration--resource-safety)
  - [Module 4: Guided Java Project Lifecycle (Lectures 28–30)](#module-4-guided-java-project-lifecycle-lectures-2830)
- [PART II: PROJECT ARCHITECTURE & CODE WALKTHROUGH](#part-ii-project-architecture--code-walkthrough)
  - [1. System Overview & Requirements](#1-system-overview--requirements)
  - [2. High-Level Architecture & Concurrency Topology](#2-high-level-architecture--concurrency-topology)
  - [3. Relational Database Design (`schema.sql`)](#3-relational-database-design-schemasql)
  - [4. Complete File-by-File Code Walkthrough](#4-complete-file-by-file-code-walkthrough)
  - [5. Syllabus-to-Project Traceability Matrix](#5-syllabus-to-project-traceability-matrix)
  - [6. Setup, Execution & Live Evaluation Demo Script](#6-setup-execution--live-evaluation-demo-script)
  - [7. Senior Professor Viva Examination Bank](#7-senior-professor-viva-examination-bank)

---

# PART I: COMPLETE SYLLABUS THEORY (LECTURES 1–30)

---

## Module 1: Core Java & Object-Oriented Engineering (Lectures 1–4 / CE-1)

### Lecture 1: Object-Oriented Programming Concepts & Modeling

Object-Oriented Programming (OOP) models software systems around **objects**—cohesive entities that bind **state** (fields/attributes) and **behavior** (methods/operations) together, rather than treating data and functions as separate, disconnected artifacts.

#### 1.1 Classes, Objects, and JVM Memory Layout
- **Class**: A compile-time blueprint (template) defining the structure (fields) and capabilities (methods) of a concept. Its compiled bytecode metadata resides in the JVM **Metaspace**.
- **Object**: A runtime instance of a class allocated dynamically on the JVM **Heap** via the `new` operator.
- **Stack vs. Heap**:
  - **JVM Stack (per thread)**: Stores method stack frames, local primitive variables, and *reference variables* (memory pointers to Heap objects). Stack frames are popped automatically when a method returns.
  - **JVM Heap (shared across all threads)**: Stores all actual object instances and arrays. Memory is reclaimed automatically by the **Garbage Collector (GC)** once an object becomes unreachable.

#### 1.2 Methods & Java's Strict Pass-by-Value Semantics
A critical distinction often misunderstood by students: **Java is ALWAYS strictly pass-by-value—never pass-by-reference.**
- **For Primitives (`int`, `double`, `boolean`)**: A copy of the actual value is pushed onto the callee's stack frame. Reassigning the parameter inside the method does not affect the caller's variable.
- **For Object References (`Item`, `Auction`)**: A copy of the **memory address (pointer)** is passed by value.
  - Modifying the *internal state* of the object via that copied pointer (e.g., `item.setWinner("Bot-1")`) mutates the shared Heap object visible to the caller.
  - Reassigning the parameter reference itself (`item = new Item(...)`) only overwrites the local copy of the pointer; the caller's reference still points to the original object.

#### 1.3 Constructors, Overloading, and Chaining (`this()` & `super()`)
- **Constructor**: A special initialization block sharing the class name with no return type. Invoked automatically during `new` after memory allocation and default field initialization (`0`, `false`, `null`).
- **Default Constructor Rule**: If you define *zero* constructors, `javac` synthesizes a no-argument constructor (`public ClassName() {}`). The moment you declare *any* parameterized constructor, the compiler stops generating the default no-arg constructor.
- **Constructor Overloading**: Providing multiple constructors with distinct parameter signatures so objects can be built in different contexts (e.g., `Item(name, startPrice, minIncrement)` before DB persistence vs. `Item(id, name, startPrice, minIncrement)` when loading a row with an `item_id` from MySQL).
- **Constructor Chaining**:
  - `this(...)`: Invokes another constructor in the *same* class. Must be the very first statement.
  - `super(...)`: Invokes a constructor of the *direct parent* class. If neither `this(...)` nor `super(...)` is written explicitly, the compiler inserts `super()` as line 1.

#### 1.4 The `this` and `static` Keywords
- **`this` Reference**: An implicit `final` reference passed to every non-static method and constructor pointing to the *current invoking instance*. Used to resolve **variable shadowing** when parameter names match field names (`this.name = name;`) or to pass the current object to another method.
- **`static` Modifier**: Marks a member as belonging to the **class itself** rather than any specific instance:
  - **`static` Variables**: Shared single copy across all instances (e.g., constants like `private static final DateTimeFormatter IST_FORMATTER`).
  - **`static` Methods**: Invoked via `ClassName.method()` without instantiating an object (e.g., `DBHelper.getConnection()`, `Main.main()`). Cannot directly reference `this`, `super`, or instance variables because no instance exists in a static context.
  - **`static` Initializer Block (`static { ... }`)**: Executes **exactly once** when the JVM classloader loads the class into memory, before any constructor or static method runs—ideal for loading `.env` configuration or initializing immutable lookup tables.

#### 1.5 The Four Pillars of OOP

1. **Encapsulation (Information Hiding & Invariant Protection)**:
   - Declare fields `private` so external code cannot silently corrupt object state (e.g., setting `bid.amount = -500`).
   - Expose controlled accessors (`getters`) and validated state-transition methods (`setters` or domain methods like `placeBid()`).
   - **Benefit**: Internal representation can evolve (e.g., switching `ArrayList` internals or caching fields) without breaking callers.

2. **Inheritance (`extends` — IS-A Relationship)**:
   - Enables a child class (subclass) to inherit non-private fields and methods from a parent class (superclass).
   - **Single Class Inheritance**: Java forbids extending multiple classes (`class C extends A, B`) to eliminate the **Diamond Problem** (ambiguity when `A` and `B` both override a method from a common grandparent).
   - Every class implicitly extends `java.lang.Object`, inheriting `toString()`, `equals()`, `hashCode()`, `getClass()`, `wait()`, `notify()`, and `notifyAll()`.
   - **Composition (HAS-A) vs. Inheritance (IS-A)**: Prefer Composition (`Auction` *has an* `Item` and *has a* `Bid`) over Inheritance unless a true subtype relationship exists (`InvalidBidException` *is an* `Exception`).

3. **Polymorphism ("Many Forms")**:
   - **Compile-Time Polymorphism (Static Binding / Method Overloading)**: Multiple methods in the same class share a name with different parameter lists (count, types, or order). The compiler selects the exact target at compile time based on static argument types.
   - **Runtime Polymorphism (Dynamic Method Dispatch / Method Overriding)**: A subclass provides a specialized implementation (`@Override`) of an inherited method with the same signature (and covariant return type, equal or wider visibility, and equal or narrower checked exceptions).
     - At runtime, the JVM inspects the **actual object type on the Heap** using its **Virtual Method Table (vtable)**—not the reference variable's declared type—to dispatch the call.
     - Example: `Runnable task = new BidderBot(...);` — calling `task.run()` executes `BidderBot`'s overridden `run()` via dynamic dispatch.

4. **Abstraction (`abstract class` vs. `interface`)**:
   - Separates *what* contract a component fulfills from *how* it implements it.

   | Dimension | Abstract Class (`abstract class`) | Interface (`interface`) |
   |---|---|---|
   | **Purpose** | Partial implementation for closely related classes ("IS-A") | Behavioral capability contract across unrelated classes ("CAN-DO") |
   | **State (Fields)** | Can have instance fields (mutable, any visibility) | Only `public static final` constants |
   | **Constructors** | Yes (called via `super()` during subclass construction) | No |
   | **Inheritance** | Single (`extends` only one class) | Multiple (`implements` many interfaces) |
   | **Methods** | `abstract` + concrete methods (any visibility) | `abstract` (implicitly `public`), `default` (Java 8+), `static` (Java 8+), `private` (Java 9+) |

---

### Lecture 2: Arrays, String Architecture, StringBuilder/StringBuffer & Wrappers

#### 2.1 Multi-Dimensional Arrays in Java Memory
Unlike C/C++ where `int a[3][4]` allocates one flat contiguous block of 12 integers, Java implements multi-dimensional arrays as **arrays of object references to sub-arrays**:
- `int[][] matrix = new int[3][4];` allocates an outer array of 3 references on the Heap, each pointing to a separate `int[4]` array on the Heap.
- **Ragged (Jagged) Arrays**: Because inner arrays are independent Heap objects, rows can have different lengths:
  ```java
  int[][] jagged = new int[2][];
  jagged[0] = new int[3];
  jagged[1] = new int[5];
  ```
- **Bounds Checking**: Java always validates indices at runtime and throws `ArrayIndexOutOfBoundsException` rather than permitting unsafe pointer overruns.

#### 2.2 String Architecture, Immutability & the String Constant Pool (SCP)
In Java, `java.lang.String` is declared `public final class String` and backed by an encapsulated `private final byte[] value` (Java 9+ Compact Strings) or `char[]` (Java 8). Once created, its contents **can never be modified**.

- **Why Java Made `String` Immutable**:
  1. **Security**: Strings hold JDBC URLs, passwords, filenames, and network hosts. If a caller could mutate the string after validation checks pass, security checks could be bypassed.
  2. **Thread Safety**: Immutable objects never change state, so any number of threads can read the same `String` concurrently without `synchronized`.
  3. **Hashcode Caching**: `String` caches its `hash` field after the first `hashCode()` call. Because its content never changes, it is the ideal `HashMap` key (`HashMap<String, Integer>`).
  4. **String Constant Pool (SCP) Optimization**: Allows multiple variables with identical literal values to safely alias the exact same Heap object without side effects.

- **String Constant Pool (SCP) vs. `new String()` vs. `.intern()`**:
  - The SCP is a dedicated hash table inside the JVM Heap.
  - **Literal Assignment**: `String a = "Auction"; String b = "Auction";` $\to$ JVM checks SCP, creates `"Auction"` once, and assigns both `a` and `b` the same address (`a == b` is `true`).
  - **Explicit Constructor**: `String c = new String("Auction");` $\to$ forces allocation of a brand-new `String` object in the general Heap outside the pool (`a == c` is `false`).
  - **Interning**: Calling `c.intern()` looks up `"Auction"` in the SCP and returns the pooled canonical reference (`a == c.intern()` is `true`).

- **Reference Equality (`==`) vs. Value Equality (`.equals()`)**:
  - `==` compares **memory addresses** stored in reference variables.
  - `.equals()` compares **character sequence contents** (and `.equalsIgnoreCase()` ignores case, as in `bidder.equalsIgnoreCase("close")`). Always use `.equals()` when comparing string values!

#### 2.3 String Operations, Formatting, `StringBuilder` & `StringBuffer`
- **Essential Methods**: `length()`, `charAt(i)`, `substring(start, end)`, `indexOf()`, `contains()`, `startsWith()`, `endsWith()`, `trim()` (removes ASCII whitespace $\le$ `\u0020`), `strip()` (Java 11 Unicode whitespace), `split(regex)`, `replace()`, `toLowerCase()`, `toUpperCase()`.
- **Formatting**: `System.out.printf("%-5d %-20s%n", id, name)` and `String.format(...)` provide aligned tabular console formatting (`-` left-aligns, `5`/`20` specify minimum column width, `%n` emits platform-independent newline).
- **The Loop Concatenation Trap (`O(N²)`)**:
  ```java
  String s = "";
  for (int i = 0; i < 10000; i++) s += i; // BAD: allocates 10,000 discarded String objects!
  ```
  Since strings are immutable, `s += i` allocates a new `StringBuilder`, copies all existing characters, appends `i`, converts back to `String`, and discards the old `String` on every iteration ($1 + 2 + \dots + N = O(N^2)$ memory copying).
- **`StringBuilder` vs. `StringBuffer`**:
  - Both extend `AbstractStringBuilder` and maintain a **mutable** resizable internal character buffer (`O(1)` amortized append).
  - **`StringBuilder`** (Java 5+): **Not synchronized**, zero lock overhead, fastest. Default choice for single-threaded or local method string building.
  - **`StringBuffer`** (Java 1.0): Methods are **`synchronized`** (thread-safe), carrying monitor lock overhead. Use only when multiple threads share and mutate the same buffer instance.

#### 2.4 Wrapper Classes, Autoboxing, Unboxing & the Integer Cache
Every primitive type has an immutable reference wrapper in `java.lang` (`byte`$\to$`Byte`, `short`$\to$`Short`, `int`$\to$`Integer`, `long`$\to$`Long`, `float`$\to$`Float`, `double`$\to$`Double`, `char`$\to$`Character`, `boolean`$\to$`Boolean`).
- **Why Wrappers Exist**: Java Generics (`ArrayList<Bid>`, `HashMap<String, Integer>`) only accept reference types, never primitives (`int`). Wrappers also provide utility methods like `Integer.parseInt(line)` and `String.valueOf(...)`.
- **Autoboxing & Unboxing** (compiler-inserted syntactic sugar since Java 5):
  - Autoboxing: `Integer count = 5;` compiles to `Integer.valueOf(5);`.
  - Unboxing: `int n = count + 1;` compiles to `count.intValue() + 1;`.
- **The Integer Cache (`[-128, 127]`)**: `Integer.valueOf(int)` caches wrapper instances for values `-128` to `127`.
  - `Integer x = 100, y = 100;` $\to$ `x == y` is `true` (same cached object).
  - `Integer p = 200, q = 200;` $\to$ `p == q` is `false` (distinct objects). **Always compare wrappers with `.equals()`, never `==`.**
- **The `NullPointerException` Unboxing Trap**: If an `Integer` reference is `null`, unboxing it (`int val = map.get("missing");`) invokes `null.intValue()` and crashes with `NullPointerException`. Using `bidCounts.getOrDefault(bidder, 0)` avoids this trap cleanly.

---

### Lecture 3: Exception Handling Architecture & Custom Exceptions

#### 3.1 The `Throwable` Hierarchy
```
                      java.lang.Throwable
                       /               \
          java.lang.Error             java.lang.Exception
       (OutOfMemoryError,           /                     \
        StackOverflowError)    Checked Exceptions      java.lang.RuntimeException
                             (SQLException,          (NullPointerException,
                              IOException,            NumberFormatException,
                              InterruptedException,   IllegalMonitorStateException,
                              InvalidBidException)    ConcurrentModificationException)
```
- **`Error`**: Severe JVM/hardware failures outside application recovery scope. Never catch `Error`.
- **`Exception` (Checked Exceptions)**: Conditions external or integral to the business contract that a resilient caller *must* anticipate. Enforced by `javac` at compile time (**Catch-or-Specify Requirement**: either `try-catch` it or declare `throws` in the method signature).
- **`RuntimeException` (Unchecked Exceptions)**: Programming defects or bad inputs (`NullPointerException`, `ArithmeticException`, `ArrayIndexOutOfBoundsException`, `NumberFormatException`). Not checked by the compiler; should normally be prevented with validation rather than caught silently (except boundary parsing like `Integer.parseInt()`).

#### 3.2 `try`, `catch`, `finally`, Multi-Catch & Exception Propagation
- **Exception Propagation**: When a method throws an exception without catching it, the JVM halts normal execution in that frame and unwinds the Call Stack frame by frame until a matching `catch` block is found—or terminates the thread via the `UncaughtExceptionHandler` if `main()`/`run()` is reached unhandled.
- **Catch Ordering Rule**: Subclass exceptions must appear *before* superclass exceptions (`catch (FileNotFoundException e)` before `catch (IOException e)`), otherwise compilation fails with "exception has already been caught".
- **Multi-Catch (Java 7+)**: `catch (IOException | SQLException e)` handles disjoint exception types cleanly without duplicating handler code. Note that `e` is implicitly `final` and alternatives cannot share a parent-child relationship.
- **`finally` Block**: Always executes whether `try` completes normally, throws an exception, or hits a `return` statement (unless `System.exit()` kills the JVM or the thread/machine crashes). *Warning*: never put a `return` inside `finally`, as it silently swallows any thrown exception!
- **Try-with-Resources (Java 7+)**:
  ```java
  try (Connection conn = getConnection();
       PreparedStatement stmt = conn.prepareStatement(sql)) {
      ...
  }
  ```
  Any resource implementing `java.lang.AutoCloseable` is automatically closed in **reverse order of declaration** when exiting the `try` block. If both the `try` body and `.close()` throw exceptions, Try-with-Resources preserves the primary exception and attaches the `.close()` exception as a **suppressed exception** (`Throwable.getSuppressed()`), solving the classic `finally` masking bug.

#### 3.3 `throw` vs. `throws` & Custom Exceptions
- **`throw`**: Keyword executed at runtime inside a method body to throw a single exception object (`throw new InvalidBidException("Auction is closed");`).
- **`throws`**: Keyword in a method declaration header warning callers of checked exceptions the method may propagate (`public synchronized void placeBid(...) throws InvalidBidException`).
- **Overriding Rule**: An overridden method in a subclass **cannot** declare broader checked exceptions than the superclass method (it may throw the same, a subclass, or none, though it may throw any unchecked `RuntimeException`).
- **Custom Checked Exception**:
  ```java
  public class InvalidBidException extends Exception {
      public InvalidBidException(String message) {
          super(message);
      }
  }
  ```
  Calling `super(message)` passes the diagnostic string to `Throwable`, making `e.getMessage()` and stack traces immediately informative.

---

### Lecture 4: Integrated Console Coding, Debugging & Input Validation

- **The `Scanner.nextInt()` Buffer Bug**: `nextInt()` parses digits up to whitespace and leaves the `\n` newline character in `System.in`. A subsequent `nextLine()` reads that leftover `\n` as an empty string `""` and skips user input.
- **Defensive Pattern**: Always consume entire lines with `scanner.nextLine().trim()` and parse explicitly with `Integer.parseInt()` inside a retry loop catching `NumberFormatException`, enforcing domain constraints (non-empty strings, positive integers `> 0`) before constructing domain objects.
- **Debugging & Boundary Cases**: Always verify edge conditions: empty inputs, `null` references, zero/negative numbers, empty collections (e.g., 0 bids $\to$ `UNSOLD`), and state transitions (bidding after `close()`).

---

## Module 2: Collections Framework & Concurrency Fundamentals (Lectures 5–14 / CE-2)

### Lecture 5: Collections Framework — Lists & Sets

The Java Collections Framework (`java.util`) provides unified interfaces (`Collection<E>`, `List<E>`, `Set<E>`, `Queue<E>`, `Map<K, V>`) with interchangeable, optimized implementations.

```
                         java.lang.Iterable<E>
                                   |
                         java.util.Collection<E>
                       /           |             \
                List<E>          Set<E>          Queue<E>
               /       \        /   |   \             |
         ArrayList  LinkedList HashSet | TreeSet    Deque<E>
                                LinkedHashSet          |
                                              ArrayDeque / PriorityQueue
```

#### 5.1 `ArrayList<E>` vs. `LinkedList<E>`

| Property / Operation | `ArrayList<E>` | `LinkedList<E>` |
|---|---|---|
| **Internal Data Structure** | Dynamically resizing contiguous `Object[] elementData` | Doubly-linked list of `Node<E>` (`item`, `prev`, `next`) |
| **Resizing Strategy** | Grows by $1.5\times$ (`old + (old >> 1)`) via `Arrays.copyOf` | Allocates a new `Node` object per element (no array resize) |
| **Random Access (`get(i)`)** | **$O(1)$** (direct index offset) | **$O(n)$** (traverses from nearest head/tail) |
| **Append at End (`add(e)`)** | **$O(1)$ amortized** | **$O(1)$** |
| **Insert/Remove at Front (`idx 0`)** | **$O(n)$** (shifts all elements right/left) | **$O(1)$** |
| **Insert/Remove in Middle** | $O(n)$ (`System.arraycopy`) | $O(n)$ search + $O(1)$ pointer relink |
| **Memory Footprint** | Minimal (4–8 bytes per ref slot) | Heavy (~40 bytes of `Node` object + 3 pointers per element) |
| **CPU Hardware Cache Locality** | **Excellent** (contiguous memory prefetched into L1/L2 cache) | **Poor** (scattered Heap nodes cause CPU cache misses) |

**Professor's Verdict**: Use `ArrayList` 95% of the time—especially for append-only histories and sequential iteration. Use `LinkedList` (or better, `ArrayDeque`) only when you have heavy FIFO/head deletions.

#### 5.2 `HashSet<E>`, `LinkedHashSet<E>`, and `TreeSet<E>`
All `Set` implementations enforce **uniqueness** (no duplicate elements):

| Feature | `HashSet<E>` | `LinkedHashSet<E>` | `TreeSet<E>` |
|---|---|---|---|
| **Backing Structure** | `HashMap<E, Object>` (dummy `PRESENT` value) | `LinkedHashMap<E, Object>` | Red-Black Balanced Binary Search Tree (`TreeMap`) |
| **Ordering Guarantee** | None (pseudo-random hash order) | **Insertion Order** | **Sorted Order** (Natural `Comparable` or `Comparator`) |
| **Time Complexity (`add`/`contains`/`remove`)** | **$O(1)$** average | **$O(1)$** average | **$O(\log n)$** guaranteed |
| **`null` Elements** | Allows one `null` | Allows one `null` | **Disallows `null`** (throws `NullPointerException` on comparison) |
| **Equality Mechanism** | `hashCode()` + `equals()` | `hashCode()` + `equals()` | `compareTo()` / `compare()` == 0 |

---

### Lecture 6–7: Maps, Hashing Internals, Queues, Deques & Iterators

#### 6.1 `HashMap<K, V>` Internals (Deep Dive)
`Map<K, V>` is **not** a subtype of `Collection<E>`; it maps unique keys to values.
1. **Bucket Array**: Internally holds `Node<K, V>[] table` (default initial capacity = `16`, always a power of 2).
2. **Hash Spreading**: Computes `h = (key == null) ? 0 : (h = key.hashCode()) ^ (h >>> 16)`. XORing upper 16 bits into lower 16 bits prevents hash collisions when table sizes are small.
3. **Fast Modulo Index**: Computes `index = (n - 1) & h`. Because $n$ is a power of 2, bitwise `& (n - 1)` is equivalent to `h % n` but significantly faster at the CPU level.
4. **Collision Resolution (Separate Chaining)**: If multiple keys map to the same bucket index, they form a singly-linked list of `Node`s. During lookup (`get`), `HashMap` compares `hash` and `key.equals()` along the chain.
5. **Java 8 Treeification**: If a single bucket's chain reaches `TREEIFY_THRESHOLD = 8` *and* the table capacity is at least `MIN_TREEIFY_CAPACITY = 64`, the bucket converts from a linked list ($O(n)$ worst case) into a **Red-Black Tree** ($O(\log n)$ worst case), defending against Hash-Flooding DoS attacks. (It untreeifies back to a list at `6`).
6. **Load Factor & Rehashing**: Default `loadFactor = 0.75f`. When `size > capacity * 0.75` (default threshold $16 \times 0.75 = 12$), `resize()` doubles the table (`32`) and redistributes entries across new buckets.
7. **The `hashCode()` and `equals()` Contract**:
   - If `a.equals(b)` is `true`, then `a.hashCode() == b.hashCode()` **MUST** be `true`.
   - Violating this breaks `HashMap` and `HashSet` lookups completely.
   - Note: two unequal objects *may* share the same hash code (a collision), though distinct hash codes improve distribution.

#### 6.2 `LinkedHashMap` & `TreeMap`
- **`LinkedHashMap<K, V>`**: Extends `HashMap` by weaving a doubly-linked list across all entries.
  - Default `accessOrder = false`: preserves **insertion order**.
  - `accessOrder = true`: moves accessed entries to the tail on every `get()`/`put()`, enabling clean **$O(1)$ LRU (Least Recently Used) Cache** implementations by overriding `removeEldestEntry()`.
- **`TreeMap<K, V>`**: Implements `NavigableMap` via a Red-Black Tree. Keys are always sorted (`O(log n)` operations), exposing range queries like `firstKey()`, `lastKey()`, `floorKey()`, `ceilingKey()`, and `subMap()`.

#### 6.3 `Queue`, `Deque`, and `PriorityQueue`
- **`Queue<E>` (FIFO)**: Two sets of methods—**Exception-throwing** (`add`, `remove`, `element`) vs. **Special-value-returning** (`offer`, `poll`, `peek`, returning `false`/`null` when full/empty). Always prefer `offer`/`poll`/`peek`.
- **`Deque<E>` (Double-Ended Queue)**: Supports insertion/removal at both front and back (`offerFirst`, `offerLast`, `pollFirst`, `pollLast`). **`ArrayDeque<E>`** is faster than both legacy `Stack` (which is synchronized and extends `Vector`) and `LinkedList`.
- **`PriorityQueue<E>`**: Unbounded priority queue backed by a **binary min-heap** array (`Object[]`). `offer()` ($O(\log n)$) and `poll()` ($O(\log n)$) always extract the *smallest* element according to natural order or `Comparator` (`peek()` is $O(1)$). Note: iterating a `PriorityQueue` does *not* yield sorted order; only repeated `poll()` does.

#### 6.4 Traversal: `Iterator` vs. `ListIterator` & Fail-Fast Behavior
- **`Iterator<E>`**: Works on any `Collection`. Forward-only (`hasNext()`, `next()`, `remove()`).
- **`ListIterator<E>`**: Available only on `List`. Bidirectional (`hasPrevious()`, `previous()`), supports `set(E)`, `add(E)`, and index inspection (`nextIndex()`).
- **Fail-Fast Mechanism**: Standard collections maintain a structural modification counter `modCount`. The `Iterator` snapshots `expectedModCount = modCount`. If the collection is structurally modified via `list.add()` or `list.remove()` directly during an enhanced `for-each` loop or active iteration (instead of `iterator.remove()`), `next()` throws `ConcurrentModificationException` immediately rather than risking silent corruption.

---

### Lecture 8: Ordering Contracts (`Comparable` vs `Comparator`) & `Collections` Utilities

| Dimension | `java.lang.Comparable<T>` | `java.util.Comparator<T>` |
|---|---|---|
| **Method** | `int compareTo(T o)` | `int compare(T o1, T o2)` |
| **Role** | **Natural / Default Ordering** inside the domain class | **External / Custom Ordering** strategy |
| **Class Modification** | Modifies the target class (`implements Comparable<Bid>`) | Separate helper or Lambda (`(a, b) -> ...`) |
| **Multiple Orders** | Only one natural order allowed | Unlimited strategies (`byPrice`, `byBidder`, `byId`) |
| **Java 8 Composition** | N/A | `Comparator.comparing(Bid::getAmount).reversed().thenComparing(Bid::getBidder)` |

- **Sign Rule**: Negative if first < second; `0` if equal; positive if first > second. Avoid `a.getAmount() - b.getAmount()` when values can be large/negative due to **integer overflow**; use `Integer.compare(a, b)` instead!
- **`Collections` Utility Methods**: `Collections.sort(list)`, `Collections.reverse(list)`, `Collections.binarySearch(sortedList, key)` (requires sorted list, $O(\log n)$), `Collections.max()`/`min()`, `Collections.unmodifiableList(list)`, `Collections.synchronizedList(list)`.

---

### Lecture 9–10: Multiprogramming, Multithreading, Concurrency & Thread Primitives

#### 9.1 Program, Process, and Thread
- **Program**: A passive executable artifact stored on disk (`.class` files).
- **Process**: An active OS-level executing instance of a program. Each process owns an **isolated virtual address space**, page tables, file descriptors, and security context. Context-switching between processes is expensive (TLB/cache flushes).
- **Thread**: The smallest schedulable unit of CPU execution inside a process ("lightweight process").
  - **Shared across threads in the same JVM**: **Heap** (objects, arrays) and **Metaspace** (class definitions, static variables).
  - **Private to each thread**: **JVM Call Stack** (local variables, method frames) and **Program Counter (PC)** register.

#### 9.2 Multiprogramming vs. Multithreading vs. Concurrency vs. Parallelism
- **Multiprogramming**: Running multiple independent processes concurrently on a single CPU by switching between them when one blocks on I/O.
- **Multithreading**: Running multiple concurrent execution paths *within the same process*, sharing Heap state for high responsiveness and lower overhead.
- **Concurrency vs. Parallelism** (Rob Pike's classic distinction):
  - **Concurrency** is about **structure**: dealing with multiple tasks at once over overlapping time intervals (interleaving via OS time-slicing even on 1 CPU core).
  - **Parallelism** is about **execution**: physically executing multiple computations at the exact same instant across multiple CPU cores.

#### 9.3 Creating Threads: Extending `Thread` vs. Implementing `Runnable`
1. **`extends Thread`**: Couples the task directly to the OS thread wrapper and wastes your single inheritance slot.
2. **`implements Runnable` (Preferred Engineering Practice)**:
   - Decouples **what work runs** (`Runnable.run()`) from **how it runs** (`new Thread(runnable)` or Executor thread pools).
   - Preserves single-class inheritance (`class X extends Base implements Runnable`).
   - `Runnable` is a `@FunctionalInterface`, compatible with lambdas.

#### 9.4 `start()` vs. `run()`, `sleep()`, `join()`, and `interrupt()`
- **`thread.start()` vs. `thread.run()`**:
  - `start()` invokes native OS thread allocation, creates a new Call Stack, transitions the thread from `NEW` to `RUNNABLE`, and has the JVM execute `run()` asynchronously on that **new thread**.
  - Calling `run()` directly behaves like an ordinary synchronous method call on the **caller's own thread**—zero concurrency occurs.
- **`Thread.sleep(millis)`**: Static method pausing the *currently executing* thread for `millis` milliseconds (`TIMED_WAITING`). **Crucial: `sleep()` does NOT release any `synchronized` locks the thread holds!**
- **`targetThread.join()`**: Suspends the calling thread (`WAITING`) until `targetThread` finishes `run()` (`TERMINATED`). Also establishes a Java Memory Model **happens-before** edge so all writes made by `targetThread` are guaranteed visible after `join()` returns.
- **`targetThread.interrupt()`**: Cooperative cancellation mechanism (unlike deprecated/dangerous `Thread.stop()`, which could leave shared objects corrupted mid-update).
  - Sets the target thread's boolean interrupt flag to `true`.
  - If the thread is currently blocked inside `sleep()`, `wait()`, or `join()`, that method clears the interrupt flag and throws **`InterruptedException`**.
  - **Best Practice**: Inside `catch (InterruptedException e)`, always either re-throw or restore the flag via `Thread.currentThread().interrupt()` before breaking out, so higher-level code does not lose the cancellation signal.

---

### Lecture 11–12: Thread Lifecycle, States, Scheduling, Daemons & Priorities

#### 11.1 The 6 JVM Thread States (`java.lang.Thread.State`)
```
                           +-------+
                           |  NEW  |  new Thread(r)
                           +---+---+
                               |
                               | .start()
                               v
                      +-----------------+
         +----------->|    RUNNABLE     |<-----------+
         |            | (Ready/Running) |            |
         |            +--+------+---+---+            |
         |               |      |   |                |
    Lock |   synchronized|      |   | run() exits    | notify() / notifyAll() /
acquired |   contention  |      |   v                | sleep timeout / join done
         |               v      | +------------+     |
         |        +---------+   | | TERMINATED |     |
         +--------| BLOCKED |   | +------------+     |
                  +---------+   |                    |
                                | wait() / join()    |
                                | sleep(ms)          |
                                v                    |
                 +-----------------------------+     |
                 |  WAITING  /  TIMED_WAITING  |-----+
                 +-----------------------------+
```
1. **`NEW`**: Thread object instantiated, `.start()` not yet called.
2. **`RUNNABLE`**: Eligible to run; either actively executing on a CPU core or queued in the OS scheduler awaiting a time slice.
3. **`BLOCKED`**: Waiting to acquire an intrinsic monitor lock (`synchronized`) currently held by another thread.
4. **`WAITING`**: Suspended indefinitely until another thread explicitly signals it (`Object.wait()`, `Thread.join()`).
5. **`TIMED_WAITING`**: Suspended for a bounded duration (`Thread.sleep(ms)`, `Object.wait(ms)`, `Thread.join(ms)`).
6. **`TERMINATED`**: `run()` has exited normally or via an uncaught exception. A terminated thread can never be `.start()`ed again (throws `IllegalThreadStateException`).

#### 11.2 Daemon Threads, Priorities & Scheduling
- **User Threads vs. Daemon Threads**:
  - **User Threads** (default): Keep the JVM alive. The JVM exits only after **all** non-daemon user threads finish.
  - **Daemon Threads** (`t.setDaemon(true)` before `t.start()`): Background service threads (e.g., JVM Garbage Collector). When all user threads finish, the JVM abruptly terminates remaining daemon threads and exits without waiting for their `finally` blocks.
- **Thread Priorities**: Constants `Thread.MIN_PRIORITY (1)`, `Thread.NORM_PRIORITY (5)`, `Thread.MAX_PRIORITY (10)`. Priorities are merely **scheduling hints** to the underlying OS thread scheduler—never rely on thread priorities for program correctness or synchronization!

---

### Lecture 13–14: Shared State, Race Conditions, Critical Sections & `synchronized`

#### 13.1 Critical Sections & Race Conditions
- **Critical Section**: Any code segment that reads and/or modifies shared mutable state accessed by multiple threads.
- **Race Condition**: A concurrency defect where correctness depends on the unpredictable timing/interleaving of thread execution. Common patterns:
  1. **Check-Then-Act** (e.g., reading `highestBid`, validating `amount >= minimum`, then assigning `highestBid`):
     - Thread A checks `highestBid` (100) $\to$ passes validation.
     - OS context switch! Thread B also checks `highestBid` (still 100) $\to$ passes validation with a lower bid than Thread A!
     - Thread A writes 150; Thread B overwrites `highestBid` with 120 and appends an invalid bid to history!
  2. **Read-Modify-Write** (e.g., `count++`, which is actually three distinct bytecode steps: `READ count` $\to$ `ADD 1` $\to$ `WRITE count`). Two threads reading `5` concurrently both write back `6` (lost update).

#### 13.2 Intrinsic Locks (Monitors), `synchronized`, Atomicity & Visibility
Every Java object on the Heap has an associated **intrinsic lock (monitor)** managed by the JVM.
- **`synchronized` Instance Method**: `public synchronized void placeBid(...)` acquires the monitor lock on `this` (`Auction` instance).
- **`synchronized` Static Method**: Acquires the lock on the `Class` object (`Auction.class`).
- **`synchronized` Block**: `synchronized (lockObject) { ... }` narrows locking scope to only the minimal critical section, improving concurrency throughput.
- **Reentrancy**: Java intrinsic locks are **reentrant**. If a thread holding the `Auction` monitor invokes another `synchronized` method on the same `Auction` instance, it increments a hold count instead of deadlocking itself! (Crucial in our `Auction` or caller paths).

#### 13.3 Atomicity vs. Visibility (The Java Memory Model & `volatile`)
Modern multi-core CPUs cache variables in private **L1/L2/L3 caches** rather than reading/writing main RAM on every instruction.
- **Visibility Failure**: Thread 1 writes `open = false` in its CPU core's store buffer/L1 cache. Without synchronization or `volatile`, Thread 2 running on another CPU core might keep reading stale cached `open = true` indefinitely!
- **Two Guarantees of `synchronized`**:
  1. **Atomicity (Mutual Exclusion)**: Only one thread executes inside the monitor at a time; intermediate states cannot be observed.
  2. **Visibility (Happens-Before)**: Unlocking a monitor flushes all local modified writes to main memory; acquiring that same monitor invalidates stale local CPU caches so the thread reads fresh values from main memory.
- **`volatile`**: Guarantees **visibility** and prevents compiler/CPU instruction reordering across the volatile read/write, bypassing `synchronized` locking overhead for simple flags—**HOWEVER**, `volatile` does **NOT** guarantee atomicity for compound read-modify-write operations like `count++` or check-then-act!
- **Deadlock Awareness**: Occurs when two or more threads wait forever for locks held by each other (requires *Mutual Exclusion*, *Hold and Wait*, *No Preemption*, and *Circular Wait*—Coffman conditions). Prevented by acquiring locks in a consistent global order or keeping lock acquisition clean and non-nested.

---

## Module 3: Inter-Thread Communication, JDBC, Modern Java & File I/O (Lectures 15–27 / CA-3)

### Lecture 15–16: Inter-Thread Communication (`wait`, `notify`, `notifyAll`) & Guarded Blocks

Polling in a tight loop (`while (auction.isOpen()) {}`) wastes 100% of a CPU core (**busy-waiting**). Java solves thread coordination using monitor wait sets defined on `java.lang.Object`.

#### 15.1 Why `wait()`, `notify()`, `notifyAll()` Live on `Object` (and Inside `synchronized`)
- Every Java object can act as a monitor lock and maintains both an **Entry Set** (threads `BLOCKED` waiting to acquire the lock) and a **Wait Set** (threads `WAITING` via `wait()`).
- Calling `wait()`, `notify()`, or `notifyAll()` *without* owning that object's monitor lock throws **`IllegalMonitorStateException`** at runtime. Why? To prevent the **Lost Wakeup Problem** (checking a condition, getting context-switched before calling `wait()`, while another thread calls `notify()` into thin air!).
- **`wait()` vs. `sleep()`**:
  - `wait()` **releases** the object's monitor lock immediately before suspending the thread (`WAITING`), allowing another thread (like `AuctionTimer`) to enter `synchronized close()` and call `notifyAll()`. When awakened, `wait()` must re-acquire the monitor lock before returning.
  - `sleep()` **holds** all locks while sleeping (`TIMED_WAITING`).
- **`notify()` vs. `notifyAll()`**:
  - `notify()` wakes **one arbitrary** thread from the Wait Set. Risky if multiple threads wait for different conditions on the same monitor (can accidentally wake the wrong thread and cause missed signals).
  - `notifyAll()` wakes **all** threads in the Wait Set so they compete fairly to re-acquire the lock and inspect the state. Safe default unless you control single-condition homogeneity.

#### 15.2 Guarded Blocks: Why `while` Instead of `if`?
```java
public synchronized Bid waitForResult() throws InterruptedException {
    while (open) {   // NEVER use 'if (open)'!
        wait();
    }
    return highestBid;
}
```
Two fundamental reasons `while` is mandatory:
1. **Spurious Wakeups**: OS-level thread primitives (like POSIX `pthread_cond_wait`) can occasionally wake a waiting thread even though no thread called `notify()` or `notifyAll()`.
2. **Stolen / Reverted Condition**: Between `notifyAll()` waking Thread A and Thread A re-acquiring the monitor lock, another thread B could have acquired the lock first and flipped the guarded state back. A `while` loop guarantees the invariant is re-tested upon waking before proceeding.

#### 15.3 Producer-Consumer Coordination
In Producer-Consumer architectures using a bounded buffer (queue):
- **Producers** guard on `while (queue.isFull()) wait();`, push an item, and call `notifyAll()`.
- **Consumers** guard on `while (queue.isEmpty()) wait();`, pop an item, and call `notifyAll()`.
In our auction system, `TimerThread` acts as the state producer (producing the closed auction outcome and calling `notifyAll()`), while `main` acts as the guarded consumer (`waitForResult()`).

---

### Lecture 17–18: JDBC Architecture, Relational Foundations, Drivers & `DriverManager`

#### 17.1 Relational & SQL Foundations for JDBC
- **Relational Schema**: Organizes entities into tables (relations) of typed columns (attributes) and rows (tuples).
- **Primary Key (`PRIMARY KEY`)**: Uniquely identifies every row in a table (`NOT NULL` + `UNIQUE`). Using `AUTO_INCREMENT` delegates surrogate ID generation atomically to the database engine.
- **Foreign Key (`FOREIGN KEY`)**: Links a child table (`bids.item_id`) to a parent table (`items.item_id`), enforcing **Referential Integrity**—orphan bids pointing to nonexistent items are rejected by MySQL.
- **Transactions (ACID)**: Atomicity, Consistency, Isolation, Durability. By default, JDBC connections operate in `autoCommit = true` mode (each SQL statement/batch commits immediately unless explicitly grouped via `conn.setAutoCommit(false)`).

#### 17.2 JDBC API Architecture & The 4 Driver Types
```
  +--------------------------------------------------------------+
  |               Java Application (DBHelper.java)               |
  +--------------------------------------------------------------+
                                 |
  +--------------------------------------------------------------+
  |             JDBC API (java.sql.* Interfaces)                 |
  |    DriverManager | Connection | PreparedStatement | ResultSet|
  +--------------------------------------------------------------+
                                 |
  +--------------------------------------------------------------+
  |     Type 4 Pure Java Driver (mysql-connector-j-8.4.0.jar)    |
  |             (com.mysql.cj.jdbc.Driver)                       |
  +--------------------------------------------------------------+
                                 |  TCP/IP Socket (Port 3306)
  +--------------------------------------------------------------+
  |                  MySQL Relational Database                   |
  +--------------------------------------------------------------+
```
- **Type 1 (JDBC-ODBC Bridge)**: Translated JDBC to Windows ODBC via native bridges. Removed in Java 8.
- **Type 2 (Native-API Driver)**: Called database-specific C/C++ client libraries via JNI. Platform-dependent.
- **Type 3 (Network-Protocol / Middleware Driver)**: Sent database-independent calls to a middle-tier proxy server.
- **Type 4 (Pure Java Thin Driver — Industry Standard)**: Written 100% in Java; speaks the database's native wire protocol directly over TCP/IP (e.g., `mysql-connector-j-8.4.0.jar`). Zero native installation needed.

#### 17.3 JDBC URL, `DriverManager` & `Connection`
- **Connection URL Anatomy**: `jdbc:<subprotocol>://<host>:<port>/<database>?<queryParams>`
  - Project URL: `jdbc:mysql://localhost:3306/auction_db?serverTimezone=Asia/Kolkata`
  - `serverTimezone=Asia/Kolkata` aligns JDBC timestamp conversions cleanly with Indian Standard Time (`+05:30`).
- **SPI Auto-Discovery (JDBC 4.0+)**: Placing the connector `.jar` on the classpath allows `DriverManager` to auto-discover `com.mysql.cj.jdbc.Driver` via `META-INF/services/java.sql.Driver`, eliminating manual `Class.forName(...)` boilerplate.
- **`Connection`**: Encapsulates an open network session with MySQL. Expensive to create; always close promptly via Try-with-Resources.

---

### Lecture 19: `Statement` vs `PreparedStatement`, Parameter Binding & Secure SQL

| Comparison Criterion | `java.sql.Statement` | `java.sql.PreparedStatement` |
|---|---|---|
| **SQL Compilation** | Parsed & compiled by DB on *every* call | Pre-compiled **once** into a parameterized query plan |
| **SQL Injection Risk** | **Vulnerable** (raw string concatenation) | **Immune** (`?` placeholders treated strictly as data values) |
| **Performance in Loops** | Poor | High (reuses cached DB execution plan + supports efficient batching) |
| **Data Typing & Escaping** | Error-prone string formatting for quotes/dates | Clean, strongly typed setters (`setInt`, `setString`, `setTimestamp`) |

#### 19.1 Anatomy of SQL Injection & Why `PreparedStatement` Blocks It
If a naive app uses `Statement`:
```java
String sql = "SELECT * FROM items WHERE name = '" + userInput + "'";
```
An attacker typing `' OR '1'='1` transforms the SQL AST into `WHERE name = '' OR '1'='1'`, returning all rows or executing destructive commands!  
With `PreparedStatement`:
```java
String sql = "SELECT * FROM bids WHERE item_id = ?";
PreparedStatement stmt = conn.prepareStatement(sql);
stmt.setInt(1, itemId); // 1-based parameter index!
```
The database engine parses the SQL grammar *before* receiving parameter values. Bound values can **never** alter SQL syntax structure.

#### 19.2 Execution Methods
- **`executeQuery()`**: Runs `SELECT` statements; returns a `ResultSet`. Throws `SQLException` if used for `INSERT`/`UPDATE`.
- **`executeUpdate()`**: Runs DML (`INSERT`, `UPDATE`, `DELETE`) or DDL (`CREATE TABLE`). Returns `int` count of affected rows.
- **`execute()`**: Generic method returning `boolean` (`true` if result is a `ResultSet`, `false` if update count). Used for dynamic/unknown SQL or stored procedures.

---

### Lecture 20: CRUD Operations, `ResultSet` Processing, ORM Mapping & Batching

- **CRUD**: **C**reate (`INSERT`), **R**ead (`SELECT`), **U**pdate (`UPDATE`), **D**elete (`DELETE`).
- **`ResultSet` Cursor Mechanics**:
  - Initially positioned **before the first row** (`beforeFirst`).
  - Calling `rs.next()` advances the cursor forward one row, returning `true` if a row exists or `false` past the last row.
  - Columns are read via typed getters (`rs.getInt("item_id")`, `rs.getString("name")`, `rs.getTimestamp("placed_at")`).
- **Java-Object Mapping (Manual ORM)**: Converting relational rows from `ResultSet` back into domain objects (`new Item(rs.getInt(...), ...)` + `item.setWinner(...)`).
- **Auto-Generated Keys (`Statement.RETURN_GENERATED_KEYS`)**:
  - Passes a flag to `conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)`. After `stmt.executeUpdate()`, `stmt.getGeneratedKeys()` yields a single-column `ResultSet` containing the `AUTO_INCREMENT` key assigned by MySQL—preventing race conditions inherent to `SELECT MAX(id)`.
- **Batch Processing (`addBatch()` & `executeBatch()`)**:
  - Instead of firing $N$ separate network roundtrips over TCP port 3306, `addBatch()` queues parameter sets locally and `executeBatch()` sends all inserts together in a single network transmission.

---

### Lecture 21–22: Lambda Expressions, Functional Interfaces & Method References

#### 21.1 Functional Interfaces (`@FunctionalInterface`)
An interface containing **exactly one abstract method** (Single Abstract Method — SAM). It may contain any number of `default`, `static`, or `Object`-inherited methods (`equals`, `toString`).
Core interfaces in `java.util.function`:

| Interface | Abstract Method | Purpose | Example |
|---|---|---|---|
| **`Predicate<T>`** | `boolean test(T t)` | Boolean test / filtering | `b -> b.getAmount() >= 500` |
| **`Function<T, R>`** | `R apply(T t)` | Transform `T` $\to$ `R` | `b -> b.getBidder()` |
| **`Consumer<T>`** | `void accept(T t)` | Side effect (consumes input, returns nothing) | `b -> System.out.println(b)` |
| **`Supplier<T>`** | `T get()` | Factory / lazy value provider | `() -> new ArrayList<>()` |

#### 21.2 Lambda Syntax & Variable Capture
```java
(Bid a, Bid b) -> Integer.compare(a.getAmount(), b.getAmount())
// With type inference and single-expression body:
(a, b) -> Integer.compare(a.getAmount(), b.getAmount())
```
- **Target Typing**: A lambda has no standalone type; its type is inferred from the surrounding functional interface target context.
- **Effectively Final Capture**: Lambdas can access local variables from the enclosing method **only if** those variables are `final` or *effectively final* (never reassigned after initialization). Why? Because local stack variables disappear when the enclosing method returns, while the lambda object on the Heap might outlive it—so Java captures a **copy** of the variable's value.

#### 21.3 Method References (`::`)
Compact syntax when a lambda simply delegates directly to an existing method:
1. **Static Method**: `Integer::parseInt` $\equiv$ `s -> Integer.parseInt(s)`
2. **Bound Instance Method** (specific object): `System.out::println` $\equiv$ `x -> System.out.println(x)`
3. **Unbound Instance Method** (arbitrary object of type `T`): `Bid::getAmount` $\equiv$ `bid -> bid.getAmount()`
4. **Constructor Reference**: `ArrayList::new` $\equiv$ `() -> new ArrayList<>()`

---

### Lecture 23: Stream API Fundamentals, Pipelines, Laziness & Intermediate Operations

A `Stream<T>` (`java.util.stream`) is a declarative data-processing pipeline—**not** a data structure. Streams never mutate their underlying source collection and can be traversed **only once**.

```
[Source: List/Array] ---> [Intermediate Ops (Lazy)] ---> [Terminal Op (Eager)]
   history.stream()         .filter(...) .map(...)        .collect(...) / .count()
```

#### 23.1 Laziness & Loop Fusion
- **Intermediate Operations** return a new `Stream` and do **nothing** immediately (**Lazy Evaluation**).
- Execution begins only when a **Terminal Operation** (`collect`, `forEach`, `count`, `max`, `findFirst`, `reduce`) is called.
- **Loop Fusion & Short-Circuiting**: Instead of scanning the entire collection once per operation, Streams fuse intermediate steps per element vertically and stop early on short-circuiting terminals like `limit(3)` or `findFirst()`.

#### 23.2 Key Operations
- **`filter(Predicate<T>)`**: Retains elements matching a condition.
- **`map(Function<T, R>)`**: Transforms each element to a new type/value (`1-to-1`). (Also `flatMap` for `1-to-many` flattening).
- **`sorted()` / `sorted(Comparator<T>)`**: Stateful operation sorting stream elements.
- **`distinct()`**: Stateful operation eliminating duplicates using `Object.equals()` and `hashCode()`.
- **`limit(n)`**: Truncates stream after at most `n` elements (short-circuiting).
- **`skip(n)`**: Discards the first `n` elements (useful for pagination alongside `limit`).

*Example (if expressing our `Main` report declaratively)*:
```java
Map<String, Long> counts = history.stream()
    .collect(Collectors.groupingBy(Bid::getBidder, Collectors.counting()));
```

---

### Lecture 24: Introductory Generics, Type Erasure, Diamond Operator & Wildcards

#### 24.1 Why Generics?
Before Java 5, collections held raw `Object` references (`ArrayList list = new ArrayList();`). Adding a `String` to a list of `Bid`s compiled cleanly—then crashed at runtime with `ClassCastException` during casting.
- **Generics (`<T>`)** shift type validation from **runtime** to **compile time** and eliminate manual casts (`Bid b = history.get(0);`).
- **Generic Class**: `class Box<T> { private T val; }`
- **Generic Method**: `public static <T> void printList(List<T> items)`
- **Diamond Operator (`<>`, Java 7+)**: `ArrayList<Bid> history = new ArrayList<>();` infers type arguments on the right-hand side automatically.

#### 24.2 Type Erasure
Generics are a **compile-time abstraction**. To preserve binary compatibility with pre-Java 5 JVMs, the compiler performs **Type Erasure**:
1. Replaces unbounded type parameters `T` with `Object` (and bounded `<T extends Number>` with `Number`).
2. Inserts invisible type casts in the bytecode wherever generic values are retrieved.
3. Because of Type Erasure, `new ArrayList<String>().getClass() == new ArrayList<Bid>().getClass()` (`true`), and you **cannot** write `new T()`, `instanceof List<String>`, or create generic arrays (`new T[10]`).

#### 24.3 Bounded Parameters & Wildcards (PECS Principle)
Generics are **invariant**: even though `Integer` extends `Number`, `List<Integer>` is **NOT** a subtype of `List<Number>`! Wildcards solve this flexibility gap:
- **Unbounded (`<?>`)**: Any unknown type (only `Object` methods usable safely).
- **Upper-Bounded (`<? extends T>`)**: Accepts `T` or any subclass of `T`. Safe to **read** as `T`; cannot add elements (except `null`).
- **Lower-Bounded (`<? super T>`)**: Accepts `T` or any superclass of `T`. Safe to **write** instances of `T`; reads yield only `Object`.
- **PECS Rule (Joshua Bloch)**: **P**roducer `extends`, **C**onsumer `super`.

---

### Lecture 25: Java I/O Streams (`FileInputStream`/`OutputStream`, `FileReader`/`Writer`, `StreamTokenizer`)

Java `java.io` organizes I/O into **Byte Streams** and **Character Streams** using the **Decorator Pattern**.

| Aspect | Byte Streams | Character Streams |
|---|---|---|
| **Base Abstract Classes** | `InputStream` / `OutputStream` | `Reader` / `Writer` |
| **Data Unit** | 8-bit raw bytes (`0–255`) | 16-bit Unicode characters (`UTF-16` internally) |
| **Use Case** | Binary files (images, audio, `.jar`, `.class`) | Text files (`.txt`, `.csv`, `.sql`, `.env`) |
| **File Implementations** | `FileInputStream` / `FileOutputStream` | `FileReader` / `FileWriter` |
| **Character Encoding** | None (raw bytes) | Converts bytes $\leftrightarrow$ chars using Charset (UTF-8 / platform default) |

- **Buffering (Decorator Pattern)**: Wrapping raw streams in `BufferedInputStream`/`BufferedReader` cuts OS kernel system calls dramatically by reading large chunks into RAM once, and gives `BufferedReader.readLine()`.
- **`StreamTokenizer`**: Wraps a `Reader` to break text into lexical tokens (`TT_WORD`, `TT_NUMBER`, `TT_EOF`, `TT_EOL`), useful for parsing structured numeric/word streams without loading entire files into memory.

---

### Lecture 26–27: File Handling + Collections Integration & Resource Safety

Combining Java I/O with Collections solves real persistence & configuration tasks:
- **Reading Text/CSV/Config into Collections**:
  1. Open file inside `try (BufferedReader br = new BufferedReader(new FileReader(file)))`.
  2. Read line by line (`while ((line = br.readLine()) != null)`), trim whitespace, skip comments/blank lines.
  3. Split/tokenize fields (`line.split(",")` or `line.indexOf('=')`), validate formats, and populate an `ArrayList<Item>` or `HashMap<String, String>`.
- **Writing Collections to Files**: Wrap `FileWriter` in `BufferedWriter` / `PrintWriter`, format lines cleanly, flush/close automatically via Try-with-Resources.
- **In Our Project**: `DBHelper.loadEnvFile(".env")` directly applies this exact pattern—exception-safe Try-with-Resources file reading via `BufferedReader(new FileReader(file))` into a `Map<String, String>` (`HashMap`)!

---

## Module 4: Guided Java Project Lifecycle (Lectures 28–30)

### Lecture 28: Project Planning & Architecture
1. **Problem Definition**: Build a multi-threaded console auction engine where concurrent automated bots compete under strict bidding rules against a countdown timer, backed by relational database persistence.
2. **Data Model**: `Item` (entity), `Bid` (value object), `InvalidBidException` (checked business rule exception).
3. **Collection & Persistence Choices**: `ArrayList<Bid>` (append-only chronological history), `HashMap<String, Integer>` (frequency analysis), MySQL + JDBC (`DBHelper`) for durable persistence.

### Lecture 29: Implementation & Integration
- Core auction invariants in `Auction`.
- Concurrency (`BidderBot` and `AuctionTimer` implementing `Runnable`), intrinsic synchronization (`synchronized`), monitor coordination (`wait()` / `notifyAll()`), thread joining (`join()`), and cooperative interruption (`interrupt()`).
- JDBC persistence (`PreparedStatement`, auto-generated keys, batch updates, `ResultSet` mapping, `.env` file loading).

### Lecture 30: Testing, Refactoring & Viva Defense
- **Input Sanitization**: `readPositiveInt()` loop preventing `NumberFormatException` crashes; empty-name guards; defensive null checks on timestamps and DB rows.
- **Refactoring & Duplication Removal**: Extracted `createItemFromInput()` in `Main` so manual and bot auctions share one item-creation and DB-save path; centralized all SQL and `.env` loading in `DBHelper`.
- **Graceful Degradation**: Catching `SQLException` at service boundaries so in-memory auctions still run cleanly even if MySQL is offline.

---

# PART II: PROJECT ARCHITECTURE & CODE WALKTHROUGH

---

## 1. System Overview & Requirements

The **Concurrent Online Auction System** models single-item sequential or concurrent auctions in Plain Java + JDBC (MySQL) with zero external frameworks:

1. **Item Setup**: Every item has a `name`, `startPrice`, and `minIncrement` (whole-number rupees as `int`).
2. **Strict Bid Validation**:
   - Rejected if the auction is already closed (`InvalidBidException("Auction is closed")`).
   - First bid must be $\ge \text{startPrice}$.
   - Subsequent bids must be $\ge \text{highestBid.amount} + \text{minIncrement}$.
3. **Auction Outcome**: Highest bidder wins (`winner`, `finalPrice`). If zero valid bids are placed, the item is marked `UNSOLD`.
4. **Concurrency**: In Option 2, two independent `BidderBot` threads (`BidderThread-1`, `BidderThread-2`) compete concurrently for 5 seconds while `TimerThread` runs in the background.
5. **Persistence & Analytics**: Items, bids (batch-saved), and winners persist in MySQL (`auction_db`); IST timestamps (`dd-MM-yyyy HH:mm:ss IST`) are formatted on retrieval; `HashMap` computes the most active bidder report.

---

## 2. High-Level Architecture & Concurrency Topology

### 2.1 Layered Architecture (N-Tier Separation of Concerns)

```
+-----------------------------------------------------------------------+
|                    PRESENTATION & ORCHESTRATION LAYER                 |
|                      Main.java (Console CLI Menu)                     |
|   - Input validation (readPositiveInt)                                |
|   - Thread creation, start(), join(), interrupt()                     |
|   - HashMap activity analytics (printMostActiveBidderReport)          |
+-----------------------------------------------------------------------+
                 |                                      |
                 v                                      v
+-----------------------------------+   +-------------------------------+
|    BUSINESS & CONCURRENCY LAYER   |   |    PERSISTENCE / JDBC LAYER   |
| - Auction.java (synchronized)     |   | - DBHelper.java               |
| - BidderBot.java (Runnable)       |   |   * .env File I/O Loader      |
| - AuctionTimer.java (Runnable)    |   |   * PreparedStatement CRUD    |
| - InvalidBidException.java        |   |   * Batch Inserts & Keys      |
+-----------------------------------+   |   * IST DateTimeFormatter     |
                 |                      +-------------------------------+
                 v                                      |
+-----------------------------------+                   v
|        DOMAIN MODEL LAYER         |   +-------------------------------+
| - Item.java (Entity POJO)         |   |    MySQL 8 Database (TCP)     |
| - Bid.java  (Value Object)        |   |    auction_db (items, bids)   |
+-----------------------------------+   +-------------------------------+
```

### 2.2 Multi-Threaded Runtime Interaction Flow (Option 2)

```
   main Thread             BidderThread-1           BidderThread-2            TimerThread
       |                         |                        |                        |
       |-- new Thread(...) ----->| [NEW]                  |                        |
       |-- new Thread(...) ------------------------------>| [NEW]                  |
       |-- new Thread(...) ------------------------------------------------------->| [NEW]
       |                         |                        |                        |
       |-- start() all --------->| [RUNNABLE]             | [RUNNABLE]             | [RUNNABLE]
       |                         |                        |                        |
       |-- waitForResult()       |-- sleep(600..1100ms)   |-- sleep(600..1100ms)   |-- sleep(5000ms)
       |   while(open) wait()    |   [TIMED_WAITING]      |   [TIMED_WAITING]      |   [TIMED_WAITING]
       |   [WAITING]             |                        |                        |
       |   (Releases lock!)      |-- placeBid()           |                        |
       |                         |   (Acquires lock)      |-- placeBid()           |
       |                         |                        |   [BLOCKED]            |
       |                         |<-- releases lock ------|   (Acquires lock)      |
       |                         |                        |                        |
       |                         |                        |                        |-- wakes up (5s)
       |                         |                        |                        |-- auction.close()
       |                         |<----------- notifyAll() ------------------------|   open = false
       |<-- wakes up ------------|                        |                        |-- [TERMINATED]
       |   (Re-checks !open)     |-- sees !isOpen()       |-- sees !isOpen()       |
       |                         |-- [TERMINATED]         |-- [TERMINATED]         |
       |-- timerThread.join()    |                        |                        |
       |-- bot.join() all        |                        |                        |
       |                         |                        |                        |
       |-- printAuctionSummary() & HashMap Report         |                        |
       |-- DBHelper.saveBids() & DBHelper.saveResult()    |                        |
```

---

## 3. Relational Database Design (`schema.sql`)

```sql
CREATE DATABASE IF NOT EXISTS auction_db;
USE auction_db;

CREATE TABLE IF NOT EXISTS items (
  item_id INT AUTO_INCREMENT PRIMARY KEY,
  name VARCHAR(100) NOT NULL,
  start_price INT NOT NULL,
  min_increment INT NOT NULL,
  winner VARCHAR(50),
  final_price INT
);

CREATE TABLE IF NOT EXISTS bids (
  bid_id INT AUTO_INCREMENT PRIMARY KEY,
  item_id INT NOT NULL,
  bidder_name VARCHAR(50) NOT NULL,
  amount INT NOT NULL,
  placed_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
  FOREIGN KEY (item_id) REFERENCES items(item_id)
);
```

- **One-to-Many Relationship**: One row in `items` (`item_id`) links to zero or more rows in `bids` (`item_id`).
- **Referential Integrity**: `FOREIGN KEY (item_id) REFERENCES items(item_id)` ensures a bid can never be inserted for a non-existent item.
- **Automatic Timestamps**: `placed_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP` records insertion timestamps on the database server automatically without Java having to fabricate clock times.
- **Indian Timezone Display**: In [DBHelper.java](file:///home/mdhv/projects/concurrent_bidding_system/src/DBHelper.java), `URL` configures `?serverTimezone=Asia/Kolkata`, and `getBidHistory()` formats retrieved `Timestamp` values using `DateTimeFormatter.ofPattern("dd-MM-yyyy HH:mm:ss").withZone(ZoneId.of("Asia/Kolkata"))`.

---

## 4. Complete File-by-File Code Walkthrough

### 4.1 [Item.java](file:///home/mdhv/projects/concurrent_bidding_system/src/Item.java) — Domain Entity
**Concepts**: Encapsulation, Constructor Overloading, `this` shadow resolution, `toString()` overriding.
- All 6 attributes (`id`, `name`, `startPrice`, `minIncrement`, `winner`, `finalPrice`) are `private`.
- Constructor 1 (`Item(name, startPrice, minIncrement)`) creates new items before MySQL assigns `item_id`.
- Constructor 2 (`Item(id, name, startPrice, minIncrement)`) hydrates rows read back from MySQL `ResultSet`.
- `toString()` prints a clean representation depending on whether `id > 0` has been assigned by the database.

### 4.2 [Bid.java](file:///home/mdhv/projects/concurrent_bidding_system/src/Bid.java) — Immutable Value Object
**Concepts**: Encapsulation, Immutability (getters only, no setters), `toString()`.
- Holds `bidder` (`String`) and `amount` (`int`) with no mutators, making every `Bid` instance safely immutable once created.

### 4.3 [InvalidBidException.java](file:///home/mdhv/projects/concurrent_bidding_system/src/InvalidBidException.java) — Custom Checked Exception
**Concepts**: Inheritance (`extends Exception`), `super(message)` constructor chaining, compile-time checked contracts.
- Forces callers (`Main` and `BidderBot`) to explicitly handle bid validation rejections rather than crashing.

### 4.4 [Auction.java](file:///home/mdhv/projects/concurrent_bidding_system/src/Auction.java) — Synchronized Shared Monitor & Business Engine
**Concepts**: `ArrayList`, Critical Sections, Intrinsic Monitor Locks (`synchronized`), Mutual Exclusion, Atomicity, Guarded Blocks (`while (open) wait()`), `notifyAll()`.

Key mechanics inside `Auction`:
- **`placeBid(String bidder, int amount)` (`synchronized`)**:
  - Acquires `this` monitor lock so only one thread executes validation and update at a time.
  - Rejects if `!open`.
  - Computes `minimum = (highestBid == null) ? item.getStartPrice() : highestBid.getAmount() + item.getMinIncrement()`.
  - Throws `InvalidBidException` if `amount < minimum`.
  - Atomically updates `highestBid` and appends to `history` (`ArrayList<Bid>`).
- **`close()` (`synchronized`)**:
  - Idempotent guard: `if (!open) return;`.
  - Marks `open = false`, records `winner` and `finalPrice` on `item` if `highestBid != null`, and calls **`notifyAll()`** to wake any thread blocked in `waitForResult()`.
- **`waitForResult()` (`synchronized`)**:
  - Uses `while (open) { wait(); }` to release the monitor lock safely until `close()` completes—protecting against spurious wakeups.
- **`isOpen()`, `getItem()`, `getHighestBid()`, `getHistory()`, `getMinimumNextBid()` (`synchronized`)**:
  - Synchronizing read accessors ensures memory visibility across CPU caches under the Java Memory Model so bots never read stale `open` or `highestBid` values.

### 4.5 [BidderBot.java](file:///home/mdhv/projects/concurrent_bidding_system/src/BidderBot.java) — Autonomous Bidder Worker (`Runnable`)
**Concepts**: `Runnable` interface, `Thread.sleep()`, Random jitter, `Thread.currentThread().getName()`, Cooperative Interruption (`InterruptedException`).
- Loops `while (auction.isOpen())`.
- Sleeps `600 + random.nextInt(501)` ms (`600–1100 ms`), giving paced, readable concurrent output (~8–12 total bids over 5 seconds).
- Re-checks `if (!auction.isOpen()) break;` after waking up.
- Computes `min = auction.getMinimumNextBid()` plus random extra `[0 .. 2 * minIncrement]`.
- Attempts `auction.placeBid(name, bidAmount)`. If another bot acquired the monitor and raised the price milliseconds earlier, `InvalidBidException` is caught and ignored cleanly.
- If interrupted while sleeping, restores interrupt status (`Thread.currentThread().interrupt()`) and exits cleanly.

### 4.6 [AuctionTimer.java](file:///home/mdhv/projects/concurrent_bidding_system/src/AuctionTimer.java) — Independent Timer (`Runnable`)
**Concepts**: `Runnable`, Background execution, `Thread.sleep()`, Graceful interruption handling.
- Sleeps for `durationSeconds * 1000L` without blocking bidder bots.
- If interrupted early, restores interrupt flag, logs interruption, and still invokes `auction.close()` so `Main` never deadlocks inside `waitForResult()`.
- On normal completion, prints `[TimerThread] Time's up (5s)! Closing auction...` and invokes `auction.close()`.

### 4.7 [DBHelper.java](file:///home/mdhv/projects/concurrent_bidding_system/src/DBHelper.java) — JDBC Persistence & `.env` Config Loader
**Concepts**: `static` initializer block, Java I/O (`BufferedReader` + `FileReader`), Try-with-Resources, `Map`/`HashMap`, JDBC `DriverManager`, `PreparedStatement`, `Statement.RETURN_GENERATED_KEYS`, Batch Updates (`addBatch()`/`executeBatch()`), `ResultSet` ORM hydration, `Timestamp` + `DateTimeFormatter` (`Asia/Kolkata`).

Highlights:
- **Zero-Dependency `.env` Loader**: `static { ... }` calls `loadEnvFile(".env")` using `BufferedReader` & `FileReader` inside Try-with-Resources, strips quotes/comments, falls back to `System.getenv()`, and initializes `URL`, `USER`, and `PASSWORD`.
- **`saveItem(Item)`**: Uses `PreparedStatement` with `Statement.RETURN_GENERATED_KEYS` and populates `item.setId(generatedId)`.
- **`saveBids(int itemId, ArrayList<Bid>)`**: Loops through accepted bids adding each to a JDBC batch (`stmt.addBatch()`) and executes all inserts in one database roundtrip (`stmt.executeBatch()`).
- **`saveResult(...)`, `getAllItems()`, `getItemById(...)`**: All SQL statements use `?` placeholders (zero SQL injection surface) and Try-with-Resources.
- **`getBidHistory(int itemId)`**: Converts `rs.getTimestamp("placed_at")` via `IST_FORMATTER.format(placedAtTs.toInstant())` into `"dd-MM-yyyy HH:mm:ss"` IST.

### 4.8 [Main.java](file:///home/mdhv/projects/concurrent_bidding_system/src/Main.java) — CLI Controller, Thread Orchestrator & Analytics
**Concepts**: Menu dispatch, DRY helper extraction (`createItemFromInput`), `Thread` lifecycle logging (`NEW` $\to$ `TERMINATED`), `join()`, `interrupt()`, `HashMap<String, Integer>` aggregation (`getOrDefault`, `entrySet`), defensive input parsing, `SQLException` graceful degradation.

Highlights:
- **Menu**:
  1. Manual auction (validates user bids via console until `'close'`).
  2. Concurrent bot auction (`runBotAuction()`): Creates `BidderThread-1`, `BidderThread-2`, and `TimerThread`, logs `NEW` state, calls `.start()`, suspends in `auction.waitForResult()`, barriers with `join()`, logs `TERMINATED` state, prints summary + `HashMap` report, and persists to MySQL. On `InterruptedException`, interrupts worker threads cleanly.
  3. Shows all items and winners formatted in a `printf` table from MySQL.
  4. Queries and prints chronological bid history with IST timestamps for an `item_id`.
- **`printMostActiveBidderReport(ArrayList<Bid>)`**: Counts bids per bidder in $O(N)$ time using `HashMap<String, Integer>` and `bidCounts.put(bidder, bidCounts.getOrDefault(bidder, 0) + 1);`, then scans `entrySet()` to identify the most active bidder and print a per-bidder breakdown.

---

## 5. Syllabus-to-Project Traceability Matrix

| Syllabus Lecture(s) | Core Topic | Where Demonstrated / Related in Project |
|---|---|---|
| **L1 (CE-1)** | Classes, Objects, `this`/`static`, Encapsulation, Overloading, Overriding (`toString`), Interfaces | `Item`, `Bid`, `InvalidBidException`, `Auction`, `DBHelper` (`static` block/methods), `BidderBot`/`AuctionTimer` (`implements Runnable`) |
| **L2 (CE-1)** | Arrays, String immutability/comparison, `printf`, Wrappers (`Integer.parseInt`, `Integer`) | `Main.readPositiveInt()`, `bidder.equalsIgnoreCase("close")`, `printf` table formatting, `HashMap<String, Integer>` |
| **L3 (CE-1)** | Checked vs Unchecked exceptions, `try`/`catch`, `throw`/`throws`, Custom exceptions, Try-with-Resources | `InvalidBidException extends Exception`, `throws InvalidBidException`, `throws SQLException`, Try-with-Resources in `DBHelper` |
| **L4 (CE-1)** | Console debugging, Scanner validation, Edge cases | `readPositiveInt()`, non-empty name loops, `UNSOLD` 0-bid check |
| **L5 (CE-2)** | `ArrayList` selection over `LinkedList`, `Set` tradeoffs | `ArrayList<Bid> history` in `Auction`; `ArrayList<Thread>` and `ArrayList<Item>` in `Main`/`DBHelper` |
| **L6–7 (CE-2)** | `HashMap` hashing & traversal (`entrySet`, `getOrDefault`) | `Main.printMostActiveBidderReport()` (`HashMap<String, Integer>`); `DBHelper.loadEnvFile()` (`HashMap<String, String>`) |
| **L8 (CE-2)** | `Comparable`/`Comparator` & sorting concepts | Theoretical foundation; SQL `ORDER BY item_id` / `ORDER BY bid_id` used for DB ordering |
| **L9–10 (CE-2)** | Process vs Thread, Concurrency vs Parallelism, `Thread` & `Runnable`, `start`/`run`, `sleep`, `join`, `interrupt` | `BidderBot` & `AuctionTimer` (`Runnable`); `Main.runBotAuction()` (`start()`, `join()`, `interrupt()`, `Thread.sleep()`) |
| **L11–12 (CE-2)** | Thread Lifecycle (`NEW`, `RUNNABLE`, `BLOCKED`, `WAITING`, `TIMED_WAITING`, `TERMINATED`), Execution tracing | Thread names (`BidderThread-1`, `BidderThread-2`, `TimerThread`) + `.getState()` logs (`NEW` $\to$ `TERMINATED`) |
| **L13–14 (CE-2)** | Shared data, Critical sections, `synchronized`, Intrinsic locks, Atomicity & Visibility | All state-mutating and state-reading methods on `Auction` marked `synchronized` |
| **L15–16 (CA-3)** | Inter-thread communication: `wait()`, `notifyAll()`, Guarded blocks (`while`) | `Auction.waitForResult()` (`while (open) wait();`) & `Auction.close()` (`notifyAll()`) |
| **L17–18 (CA-3)** | Relational schema, JDBC Architecture, Type 4 Driver, URL, `DriverManager`, `Connection` | `schema.sql` (`items`, `bids` with PK/FK), `lib/mysql-connector-j-8.4.0.jar`, `DBHelper.getConnection()` |
| **L19 (CA-3)** | `PreparedStatement`, `executeQuery()`, `executeUpdate()`, Parameter binding, Try-with-Resources | Every SQL method in `DBHelper` (`?` placeholders preventing SQL Injection) |
| **L20 (CA-3)** | CRUD, `ResultSet` cursor & ORM mapping, Auto-generated keys, Batching, Timestamps | `saveItem` (`RETURN_GENERATED_KEYS`), `saveBids` (`addBatch`/`executeBatch`), `saveResult`, `getAllItems`, `getBidHistory` (IST) |
| **L21–23 (CA-3)** | Lambdas, Functional Interfaces, Method References, Stream API (`filter`/`map`/`sorted`) | Covered in Part I theory; imperative loops used intentionally in project for beginner-friendly simplicity |
| **L24 (CA-3)** | Generics (`<T>`, Diamond operator `<>`, Compile-time type safety) | `ArrayList<Bid>`, `ArrayList<Item>`, `ArrayList<Thread>`, `HashMap<String, Integer>`, `Map<String, String>` |
| **L25–27 (CA-3)** | File I/O (`FileReader`, `BufferedReader`) + Collection integration, Exception-safe handling | `DBHelper.loadEnvFile(".env")` reads `.env` safely via Try-with-Resources into `HashMap<String, String>` |
| **L28–30 (CA-3)** | Project Planning, Integration, Refactoring, Documentation, Viva Readiness | `Main.createItemFromInput()` refactoring, `README.md`, `GUIDE.md`, end-to-end verification |

---

## 6. Setup, Execution & Live Evaluation Demo Script

### 6.1 Environment Preparation
```bash
# 1. Start MySQL / MariaDB service
sudo systemctl start mysqld   # (or mariadb)

# 2. Load database schema
mysql -u root -p < schema.sql

# 3. Verify .env credentials (do NOT commit .env)
cat .env
# URL=jdbc:mysql://localhost:3306/auction_db?serverTimezone=Asia/Kolkata
# USER=root
# PASSWORD=your_password

# 4. Compile & Run (Linux/macOS)
javac -cp "lib/*:src" src/*.java
java -cp "lib/*:src" Main

# (Windows uses semicolon ; in classpath: "lib/*;src")
```

### 6.2 Step-by-Step Viva Demonstration Order
1. **Option `2` — Live Concurrent Auction (5 seconds)**:
   - Enter item details (e.g., `Smart Watch`, start price `200`, min increment `25`).
   - Show the evaluator:
     - `[Main] Threads created (state: NEW).`
     - `[BidderThread-1]` and `[BidderThread-2]` competing asynchronously in real time, producing strictly increasing bids protected by `synchronized`.
     - `[TimerThread] Time's up (5s)! Closing auction...` calling `close()` $\to$ `notifyAll()`.
     - `[Main] All worker threads finished (state: TERMINATED).` confirming `join()` barrier completion.
     - The `HashMap` Most Active Bidder Report and `[DB] Auction result and ... bids saved to database.`.
2. **Option `3` & Option `4` — JDBC Persistence & IST Timestamps**:
   - Select `3` to display the persisted `items` table with `Winner` and `Final Price`.
   - Select `4`, enter the item ID, and display every bot bid retrieved from `bids` formatted in `dd-MM-yyyy HH:mm:ss IST`.
3. **Option `1` — Validation & Custom Exception Demo**:
   - Enter a bid below `startPrice` or `minimum` to demonstrate `InvalidBidException` rejection (`REJECTED: Bid must be at least ...`), then place valid bids and type `close`.

---

## 7. Senior Professor Viva Examination Bank

1. **Q: Why does `waitForResult()` use `while (open) wait();` instead of `if (open) wait();`?**  
   *A:* Two reasons: (a) **Spurious wakeups**—the OS/JVM can occasionally wake a waiting thread without `notifyAll()` being called; (b) **Condition verification**—another thread could alter state before the awakened thread re-acquires the monitor lock. `while` guarantees `open` is re-evaluated upon waking.

2. **Q: Why must `wait()` and `notifyAll()` be called inside a `synchronized` method/block?**  
   *A:* Otherwise the JVM throws `IllegalMonitorStateException`. Synchronizing prevents the **Lost Wakeup Problem** (a context switch occurring between checking `open` and calling `wait()`, causing `notifyAll()` to fire before the thread begins waiting).

3. **Q: What happens if you call `bot.run()` instead of `bot.start()`?**  
   *A:* Calling `run()` executes the method synchronously on the `main` thread like any regular method—no new OS thread is created, and `main` blocks inside `BidderBot`'s loop forever while the timer never even starts! Calling `start()` asks the JVM to allocate a new thread and call stack and schedule `run()` asynchronously.

4. **Q: Why did you choose `ArrayList` instead of `LinkedList` for `Auction.history`?**  
   *A:* `Auction.history` is an append-only, read-heavy list. `ArrayList` gives $O(1)$ random access (`get(i)`), amortized $O(1)$ appends at the end, no ~40-byte `Node` wrapper overhead per bid, and vastly superior **CPU L1/L2 cache locality** due to contiguous array storage.

5. **Q: Why is `placeBid()` `synchronized`? Isn't `volatile` enough?**  
   *A:* No. `volatile` guarantees only memory *visibility*, not *atomicity*. `placeBid()` performs a multi-step **check-then-act** sequence (check `open`, compute `minimum`, compare `amount < minimum`, update `highestBid`, append to `history`). Without `synchronized`, two threads could pass the `minimum` check simultaneously and corrupt `highestBid` and `history`.

6. **Q: What do `join()` and `interrupt()` do?**  
   *A:* `join()` blocks the calling thread (`main`) until the worker thread finishes (`TERMINATED`), guaranteeing all bids are finalized before printing the summary and saving to MySQL, and establishing a happens-before visibility edge. `interrupt()` sets a thread's interrupt flag and throws `InterruptedException` if the thread is sleeping or waiting, enabling clean cooperative shutdown.

7. **Q: Why use `PreparedStatement` over `Statement`, and how do you get the auto-increment ID?**  
   *A:* `PreparedStatement` prevents **SQL Injection** (because `?` parameters are bound as literal values rather than parsed SQL tokens), caches pre-compiled query execution plans on the DB server, and handles escaping cleanly. We pass `Statement.RETURN_GENERATED_KEYS` to `prepareStatement()` and read `stmt.getGeneratedKeys()` rather than issuing an unsafe `SELECT MAX(item_id)` query.

8. **Q: Why are all bids saved in a batch after the auction closes instead of inside `placeBid()`?**  
   *A:* Executing network I/O (`INSERT` over TCP) inside a `synchronized` method holds the monitor lock for tens of milliseconds, stalling competing bidder threads. Recording bids in memory first and calling `DBHelper.saveBids()` with `addBatch()`/`executeBatch()` after `join()` keeps live bidding lock-contention near zero and slashes DB network roundtrips to one batch call.

9. **Q: How does `DBHelper` load database credentials without hardcoding secrets into Git?**  
   *A:* A `static` initializer block executes once at class-load time, reading `.env` via `BufferedReader`/`FileReader` inside Try-with-Resources into a `HashMap`, with `System.getenv()` fallback. `.env` is listed in `.gitignore`, while `.env.example` documents the expected template.

10. **Q: Why did `DBHelper.getBidHistory()` format `Timestamp` with `ZoneId.of("Asia/Kolkata")`?**  
    *A:* MySQL stores `TIMESTAMP` in UTC and defaults to `YYYY-MM-DD HH:MM:SS` string output. Converting `rs.getTimestamp("placed_at").toInstant()` using `DateTimeFormatter.ofPattern("dd-MM-yyyy HH:mm:ss").withZone(ZoneId.of("Asia/Kolkata"))` guarantees consistent **Indian Standard Time (`DD-MM-YYYY HH:MM:SS IST`)** regardless of the host server's locale.
