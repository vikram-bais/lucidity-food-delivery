# Batch Delivery Route Optimizer

**Minimize total delivery time for a batch of N orders—one executive, multiple pickups and drops.**

---

## The Problem

Imagine a delivery executive (let’s call him **Aman**) standing idle in Koramangala when his phone rings: he’s just been assigned a **batch of N orders** that need to be delivered in the **shortest possible time**.

Each order has:

- A **restaurant** (pickup) with an average meal-preparation time  
- A **consumer** (drop) location  

There are many valid ways to visit pickups and drops. The goal is to find the **visit order** that minimizes total time from “start” to “last drop,” including:

- Travel time between locations  
- Waiting at restaurants for food to be ready  

This project helps Aman (and the system) figure out **that optimal sequence**.

---

## Assumptions

| Assumption | Description |
|------------|-------------|
| **Simultaneous order broadcast** | All restaurants are notified of their orders at the same time. |
| **Immediate prep** | All restaurants accept and start meal preparation immediately. |
| **Travel time** | Computed using the **Haversine formula** with an **average speed of 20 km/hr**. |
| **No batching constraints** | Capacity (e.g. max orders per batch) is not modeled; we only optimize the sequence for the given set of orders. |

---

## Solution Approach

- **Search space:** All valid **permutations** of pickup and drop locations where every drop is visited only **after** its corresponding pickup.
- **Objective:** For each candidate sequence, compute **total time** (travel + wait at restaurants) and choose the sequence with the **minimum** total time.
- **Travel:** Haversine distance between consecutive stops, converted to time using 20 km/hr.
- **Wait:** At each restaurant, if the executive arrives before prep is done, we model waiting until prep time (in minutes) has elapsed.

So the optimizer:

1. Enumerates only **feasible** paths (pickup before drop for each order).  
2. For each path, computes total time (travel + wait).  
3. Returns the path with the **minimum** total time.

---

## Project Structure

```
.
├── README.md
└── com/
    └── delivery/
        ├── Main.java                    # Entry point, sample batch of 2 orders
        ├── model/
        │   ├── Coordinate.java          # (lat, lon) record
        │   ├── Location.java            # id + coordinate + PICKUP/DROP
        │   ├── LocationType.java        # PICKUP, DROP
        │   └── Order.java               # id, pickup, drop, prepTimeMinutes
        ├── service/
        │   ├── RouteOptimizer.java      # Interface: findOptimalRoute(start, orders)
        │   └── BatchRouteOptimizer.java # Permutation-based implementation
        └── strategy/
            ├── DistanceStrategy.java    # Interface: distance in meters
            └── HaversineStrategy.java   # Haversine implementation
```

- **Models:** Immutable data (e.g. Java records) for coordinates, locations, and orders.  
- **Strategy pattern:** `DistanceStrategy` allows swapping Haversine for another distance implementation (e.g. road distance) without changing the optimizer.  
- **RouteOptimizer:** Abstraction for “given start position and list of orders, return optimal sequence of locations.”

---

## Build & Run

**Requirements:** JDK 17+ (uses records).

From the project root (`app/`):

```bash
# Compile
javac com/delivery/model/*.java com/delivery/strategy/*.java com/delivery/service/*.java com/delivery/Main.java

# Run
java -cp . com.delivery.Main
```

Expected output is the optimal delivery sequence (e.g. `R1 -> … -> C1 -> … -> DONE` or similar, depending on the sample data in `Main.java`).

---

## Example (from `Main.java`)

- **Aman’s start:** Koramangala `(12.9352, 77.6245)`  
- **Order 1:** Restaurant R1 → Consumer C1, prep time 15 min  
- **Order 2:** Restaurant R2 → Consumer C2, prep time 10 min  

The program prints the **optimal sequence** of location IDs (R1, R2, C1, C2 in some order that respects pickup-before-drop and minimizes total time).

---

## Possible Extensions

- **Larger N:** For large N, permutation search becomes expensive; consider heuristics (e.g. greedy, genetic algorithms) or constraint solvers.  
- **Real road distances:** Replace `HaversineStrategy` with a strategy that uses a routing API (e.g. OSRM, Google Directions) for drive time.  
- **Time windows:** Add “deliver by” constraints and filter or rank paths by feasibility and slack.  
- **Configurable speed:** Pass average speed (e.g. 20 km/hr) as a parameter instead of a constant.

---

## License

Internal / interview project. Use as needed.
