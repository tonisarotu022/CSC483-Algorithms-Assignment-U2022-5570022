# CSC483-Algorithms-Assignment-U2022-5570022

## What's in here

```
src/
  search/               Question 1 - search algorithms and hybrid index
    Product.java
    SearchAlgorithms.java
    HybridIndex.java
    SearchBenchmark.java
  sorting/              Question 2C - sorting algorithm comparison
    SortAlgorithms.java
    SortBenchmark.java
data/
  products_sample.csv   Small sample dataset (10 products)
```

---

## Requirements

- Java 11 or higher
- No external libraries or build tools needed

---

## How to compile and run

Open a terminal and navigate to the project root folder (where `src/` is).

**Compile:**
```bash
javac src/search/*.java
javac src/sorting/*.java
```

**Run Question 1 benchmark (search performance):**
```bash
java -cp src search.SearchBenchmark
```

**Run Question 2C benchmark (sorting comparison):**
```bash
java -cp src sorting.SortBenchmark
```

