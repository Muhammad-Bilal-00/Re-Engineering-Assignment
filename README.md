# Mart Warehouse Routing Optimizer
### Course: Software Re-Engineering — Assignment 2
### Modified version: All SonarCloud metrics visible on dashboard

---

## How to Compile and Run

### Step 1 — Open Command Prompt in this folder
In File Explorer, navigate to `MartWarehouseRoutingOptimizer/` folder.
Click the address bar, type `cmd`, press Enter.

### Step 2 — Compile
```cmd
mkdir out
javac -d out -sourcepath src src\warehouse\Main.java src\warehouse\algorithm\*.java src\warehouse\model\*.java src\warehouse\service\*.java src\warehouse\utils\*.java
```

### Step 3 — Run
```cmd
java -cp out warehouse.Main
```

### Step 4 — Run SonarCloud Scan
```cmd
sonar-scanner -Dsonar.token=YOUR_TOKEN_HERE
```

---

## What SonarCloud Will Show

| Metric | Expected Result |
|--------|----------------|
| Cyclomatic Complexity > 10 | YES — OrderService.processOrdersWithValidation CC=35 |
| Cognitive Complexity > 15 | YES — same method + RouteOptimizerService.printRoute |
| Code Duplications | YES — distance formula x3 + fee logic x2 |
| Security Hotspots | YES — Runtime.exec() x3 + hardcoded credentials |
| Maintainability Issues | YES — System.out x30+, StringBuffer, deprecated API |
| Bugs | YES — potential null pointer issues |

---

## Technical Debt Cases

### Case A — Hard-coded Delivery Fee
- `Order.java` line 16
- `OrderService.java` line 19
- `RouteOptimizerService.java` line 20
- `DeliveryService.java` line 22
- `WarehouseService.java` line 19

### Case B — CC = 35 in OrderService
- `OrderService.processOrdersWithValidation()` — 34 decision points

### Case C — Deprecated API Usage
- `DijkstraAlgorithm.java` — Date.getHours(), getMinutes(), getSeconds()
- `NearestNeighborAlgorithm.java` — same deprecated Date methods
- `LogUtils.java` — same pattern + Runtime.exec()
