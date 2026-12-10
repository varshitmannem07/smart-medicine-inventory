<p align="center">
  <img src="docs/images/banner.png" alt="Smart Medicine Inventory: expiry and low-stock alerts for pharmacies" width="880">
</p>

<p align="center">
  <a href="https://varshitmannem07.github.io/smart-medicine-inventory/"><img alt="Try it in your browser" src="https://img.shields.io/badge/try%20it-in%20your%20browser-0d9488?style=for-the-badge"></a>
  <a href="https://github.com/varshitmannem07/smart-medicine-inventory/releases/latest/download/MedicineInventory_Windows_App.zip"><img alt="Download for Windows" src="https://img.shields.io/badge/download-Windows%20app-2563eb?style=for-the-badge"></a>
  <a href="https://github.com/varshitmannem07/smart-medicine-inventory/releases/latest/download/MedicineInventory_JAR.zip"><img alt="Download JAR" src="https://img.shields.io/badge/download-runnable%20JAR-10b981?style=for-the-badge"></a>
  <a href="docs/Smart_Medicine_Inventory_Report.pdf"><img alt="Project report" src="https://img.shields.io/badge/read-project%20report-f59e0b?style=for-the-badge"></a>
</p>

<p align="center">
  <a href="https://github.com/varshitmannem07/smart-medicine-inventory/actions/workflows/ci.yml"><img alt="CI" src="https://github.com/varshitmannem07/smart-medicine-inventory/actions/workflows/ci.yml/badge.svg"></a>
  <a href="https://github.com/varshitmannem07/smart-medicine-inventory/releases/latest"><img alt="Release" src="https://img.shields.io/github/v/release/varshitmannem07/smart-medicine-inventory"></a>
  <img alt="Java 11+" src="https://img.shields.io/badge/java-11%2B-orange">
  <img alt="No dependencies" src="https://img.shields.io/badge/dependencies-none-success">
  <a href="LICENSE"><img alt="License: MIT" src="https://img.shields.io/badge/license-MIT-blue"></a>
</p>

**Smart Medicine Inventory is a desktop app that tells a pharmacy which medicines have expired, which are about to, and which are running out.** It keeps every batch in a simple CSV file and turns it into a live dashboard: summary cards, a colour-coded table sorted by urgency, an alerts list and a chart. Staff add, edit, search, receive and dispense stock, and every change is validated and saved instantly. It is written in plain Java and Swing, with no libraries.

<p align="center">
  <img src="docs/images/demo.gif" alt="Tour of the app: dashboard, filtering by expired and low stock, live search, adding a medicine with live status preview, a rejected invalid input, and the adjust stock dialog" width="880">
</p>

## Find your code

Each team member explains two files. Click your name's links to open the full code with line numbers.

| Team member | Folder | File 1 | File 2 |
| --- | --- | --- | --- |
| Varshith Mannem | [`src/app`](https://github.com/varshitmannem07/smart-medicine-inventory/tree/main/src/app) | [Main.java](https://github.com/varshitmannem07/smart-medicine-inventory/blob/main/src/app/Main.java) | [InventoryGUI.java](https://github.com/varshitmannem07/smart-medicine-inventory/blob/main/src/app/InventoryGUI.java) |
| Dorolla Sai Hansika | [`src/model`](https://github.com/varshitmannem07/smart-medicine-inventory/tree/main/src/model) | [Product.java](https://github.com/varshitmannem07/smart-medicine-inventory/blob/main/src/model/Product.java) | [Medicine.java](https://github.com/varshitmannem07/smart-medicine-inventory/blob/main/src/model/Medicine.java) |
| Mithra Rudrashetty | [`src/alerts`](https://github.com/varshitmannem07/smart-medicine-inventory/tree/main/src/alerts) | [AlertService.java](https://github.com/varshitmannem07/smart-medicine-inventory/blob/main/src/alerts/AlertService.java) | [InventoryStats.java](https://github.com/varshitmannem07/smart-medicine-inventory/blob/main/src/alerts/InventoryStats.java) |
| Hruday Reddy | [`src/manager`](https://github.com/varshitmannem07/smart-medicine-inventory/tree/main/src/manager) | [InventoryManager.java](https://github.com/varshitmannem07/smart-medicine-inventory/blob/main/src/manager/InventoryManager.java) | [MedicineFormDialog.java](https://github.com/varshitmannem07/smart-medicine-inventory/blob/main/src/manager/MedicineFormDialog.java) |
| Mahasvin Dommaraju | [`src/storage`](https://github.com/varshitmannem07/smart-medicine-inventory/tree/main/src/storage) | [FileManager.java](https://github.com/varshitmannem07/smart-medicine-inventory/blob/main/src/storage/FileManager.java) | [InventoryTest.java](https://github.com/varshitmannem07/smart-medicine-inventory/blob/main/src/storage/InventoryTest.java) |
| Virat Thipparthi | [`src/ui`](https://github.com/varshitmannem07/smart-medicine-inventory/tree/main/src/ui) | [UIComponents.java](https://github.com/varshitmannem07/smart-medicine-inventory/blob/main/src/ui/UIComponents.java) | [Renderers.java](https://github.com/varshitmannem07/smart-medicine-inventory/blob/main/src/ui/Renderers.java) |

## Why this matters

- **Expired medicine is a safety problem, not just a stock problem.** A batch that quietly passes its date on the shelf can be handed to a patient. Catching it needs someone to compare every expiry date with today, every day.
- **Shortages are discovered at the counter.** Without a running count, the store finds out a medicine is gone when a customer asks for it.
- **Paper and spreadsheets do not warn anyone.** They store the data, but nobody is told when something needs attention.

Smart Medicine Inventory does that comparison continuously and puts the answer on one screen: **what needs attention right now, and how urgent is it?**

## How to install

| Option | Works on | Needs Java? | Download |
| --- | --- | --- | --- |
| **Windows app** (recommended) | Windows 10 / 11 | No, Java is bundled | [MedicineInventory_Windows_App.zip](https://github.com/varshitmannem07/smart-medicine-inventory/releases/latest/download/MedicineInventory_Windows_App.zip) (24.5 MB) |
| **Runnable JAR** | Windows, macOS, Linux | Java 11 or newer | [MedicineInventory_JAR.zip](https://github.com/varshitmannem07/smart-medicine-inventory/releases/latest/download/MedicineInventory_JAR.zip) (63 KB) |
| **From source** | Any | JDK 11 or newer | See [Run from source](#run-from-source) |

### Windows app: four steps, no installer

**1. Download.** Open the [latest release](https://github.com/varshitmannem07/smart-medicine-inventory/releases/latest) and click **MedicineInventory_Windows_App.zip** under *Assets*.

<p align="center"><img src="docs/images/install-1-download.png" alt="Release page with MedicineInventory_Windows_App.zip highlighted under Assets" width="820"></p>

**2. Extract.** Open your Downloads folder, select the ZIP and click **Extract all**, then **Extract**. Do not run the app from inside the ZIP, or your changes will not be saved.

<p align="center"><img src="docs/images/install-2-extract.png" alt="File Explorer with the downloaded ZIP selected and the Extract all button highlighted" width="820"></p>

**3. Open.** In the extracted `MedicineInventory` folder, double-click **MedicineInventory** (the blue cross icon). Keep the `app` and `runtime` folders next to it: they contain the program and its own copy of Java.

<p align="center"><img src="docs/images/install-3-open.png" alt="The extracted MedicineInventory folder with MedicineInventory.exe highlighted next to the app and runtime folders" width="820"></p>

> **"Windows protected your PC"?** The app is not signed with a paid certificate, so Windows SmartScreen may warn you the first time. Click **More info**, then **Run anyway**.

**4. Done.** The dashboard opens with the 40 sample batches.

<p align="center"><img src="docs/images/install-4-running.png" alt="Smart Medicine Inventory running as a Windows app, showing the dashboard" width="880"></p>

Your data is saved in `MedicineInventory\app\data\medicines.csv`. Copy that file to back up your inventory. There is no installer: to uninstall, delete the folder (and any reports you exported).

### Runnable JAR (macOS, Linux or Windows with Java)

1. Install Java 11 or newer if `java -version` does not show it ([Temurin](https://adoptium.net) is free).
2. Download [MedicineInventory_JAR.zip](https://github.com/varshitmannem07/smart-medicine-inventory/releases/latest/download/MedicineInventory_JAR.zip) and extract it.
3. Double-click `MedicineInventory.jar`, or run:

   ```bash
   cd MedicineInventory
   java -jar MedicineInventory.jar
   ```

Keep `MedicineInventory.jar` and the `data` folder together; the app reads and saves `data/medicines.csv` next to the JAR.

## Try it

Things to try with the 40 sample batches:

1. Click the **Expired** card, then **Low stock**. The table filters instantly, and the active card is outlined.
2. Type `anti` in the search box. Antibiotics and antihistamines appear as you type.
3. Click **+ Add medicine**. The ID is suggested (`M41`), and the status preview updates while you type the expiry date.
4. Enter a quantity of `-5` and press Save. The error appears inside the form, and nothing is saved.
5. Select a row and click **Adjust stock** to receive units. Its *Low stock* badge disappears.
6. Click any alert on the right to jump to that batch, or **Export report** to get a CSV for Excel.

| Sample data | Value |
| --- | --- |
| Batches / units in stock | 40 / 1,697 |
| Expired | 6 (value at risk 2,129.40) |
| Expiring within 30 days | 8 |
| Low stock (under 10 units) | 11 |
| Alerts | 25 |

The records are fictional. Their dates are chosen so these numbers stay the same from 3 to 7 December 2026.

## Screenshots

| Dashboard | Filter: expired only |
| --- | --- |
| ![Dashboard with summary cards, sorted table, alerts and chart](docs/images/dashboard.png) | ![Expired card selected, table shows only expired batches](docs/images/filter-expired.png) |
| **Live search** | **Filter: low stock** |
| ![Searching for "anti"](docs/images/live-search.png) | ![Low stock card selected](docs/images/filter-low-stock.png) |

| Add with live preview | Invalid input caught | Adjust stock | Confirm delete |
| --- | --- | --- | --- |
| ![Add medicine form](docs/images/add-medicine.png) | ![Negative quantity rejected in the form](docs/images/validation-error.png) | ![Adjust stock dialog](docs/images/adjust-stock.png) | ![Delete confirmation](docs/images/confirm-delete.png) |

## Features

| Feature | Details |
| --- | --- |
| Dashboard cards | Total batches, expired (with value at risk), expiring soon, low stock, total stock value. Click to filter. |
| Colour-coded table | Status badges, *Days left* in words ("49 days ago", "Today", "7 days"), sortable columns, most urgent first |
| Alerts panel | Expired first, then expiring soon, then low stock. Click an alert to find the batch. |
| Expiry chart | Donut chart drawn with Java 2D |
| Add / Edit form | Suggested ID, category list, quick dates (+1 month, +6 months, +1 year), live status preview, inline errors |
| Adjust stock | Receive or dispense units; dispensing more than is in stock is refused |
| Validation | No negative quantity or price, no impossible dates, no empty fields, no duplicate IDs |
| Safe saving | Every change is written to a temporary file first; nothing is lost if saving fails |
| Export | CSV report with stock value, days left and statuses, ready for Excel |
| Usability | Keyboard shortcuts (Ctrl+N, Ctrl+F, Enter, Delete, F5), adapts to small laptop screens |

## How it works

The code is 12 files in 6 folders under `src`, one folder per team member. Each box below is one file, each group is one folder, and the arrows show which part uses which.

```mermaid
flowchart TB
    subgraph P1["src/app · Varshith: start and main window"]
        direction LR
        MAIN["Main.java"] --> GUI["InventoryGUI.java"]
    end
    subgraph P6["src/ui · Virat: how it looks"]
        direction LR
        UI["UIComponents.java"] ~~~ REN["Renderers.java"]
    end
    subgraph P4["src/manager · Hruday: changing data"]
        direction LR
        FORM["MedicineFormDialog.java"] --> MGR["InventoryManager.java"]
    end
    subgraph P3["src/alerts · Mithra: alerts and numbers"]
        direction LR
        ALERT["AlertService.java"] ~~~ STATS["InventoryStats.java"]
    end
    subgraph P5["src/storage · Mahasvin: files and tests"]
        direction LR
        TEST["InventoryTest.java"] ~~~ FILE["FileManager.java"]
    end
    subgraph P2["src/model · Hansika: data model"]
        direction LR
        MED["Medicine.java"] --> PROD["Product.java"]
    end
    P1 -->|draws with| P6
    P1 -->|add / edit| P4
    P4 -->|alerts, numbers| P3
    P4 -->|load / save| P5
    P3 -->|reads| P2
    P5 -->|reads / writes| P2
```

1. **Load.** On start-up `FileManager` reads `data/medicines.csv`, checks the header and turns each line into a `Medicine`. A bad line stops loading with an error naming the line number.
2. **Classify.** Every status comes from one place, `Medicine`:

   | Condition | Status |
   | --- | --- |
   | Expiry date before today | **Expired** |
   | 0–30 days left (the expiry day counts as 0) | **Expiring soon** |
   | More than 30 days left | **Not near expiry** |
   | Fewer than 10 units (independent of expiry) | **Low stock** |

3. **Alert.** `InventoryManager` holds a `List<AlertService>` and asks each one for alerts. The expiry and stock services are different classes behind one interface, so adding a new alert type means adding one class.
4. **Change safely.** Every edit is applied to a *copy* of the list, checked for duplicate IDs, and written to disk. The in-memory list is replaced only if the write succeeded.
5. **Refresh.** The cards, table, alerts and chart are recalculated after every change, and every 60 seconds, because the statuses depend on the date.

<details>
<summary><b>Detailed diagrams from the report (architecture, all 24 classes, workflow)</b></summary>

<br>

![Three-layer architecture](docs/images/architecture.png)

![UML class diagram](docs/images/class-diagram.png)

![GUI class hierarchy: our Swing subclasses and what they override](docs/images/gui-classes.png)

![Use case diagram](docs/images/use-case.png)

![Application flowchart](docs/images/flowchart.png)

</details>

## Object-oriented design

Built for the CS F213 Object-Oriented Programming course, so the design shows each concept in working code:

| Concept | Where |
| --- | --- |
| Encapsulation | `Product.setQuantity()` rejects negatives; `InventoryStats` is immutable; `InventoryManager.all()` returns a read-only copy |
| Inheritance | `Medicine extends Product`; `StatCard extends CardPanel extends JPanel`; `StatusPillRenderer extends CellRenderer extends DefaultTableCellRenderer` |
| Abstraction | `abstract class Product` with `abstract String getDetails()` |
| Interfaces and polymorphism | `AlertService` with two implementations called through one loop; every custom component overrides `paintComponent()` |
| Exception handling | Custom `InvalidMedicineException`; every GUI action runs through `safe()`; try-with-resources for files |
| Collections and generics | `ArrayList`, `HashSet` (duplicate IDs), `TreeSet` (categories), `Comparator` |
| Functional interfaces | `MedicineFormDialog.SaveAction`: `manager::addMedicine` for Add, a lambda for Edit |
| Event handling | Action, Document, Mouse, ListSelection and Component listeners, key bindings, Swing `Timer` |

The full explanation, with diagrams and test evidence, is in the [project report](docs/Smart_Medicine_Inventory_Report.pdf).

## Project structure

12 source files in 6 folders, one folder per team member. Files that hold several classes have one `public` class (or none) and list their classes at the top. All classes are in Java's default package, so the folders only group the files: compile them together.

```
src/
  app/       Main.java, InventoryGUI.java                 Varshith Mannem
  model/     Product.java, Medicine.java                  Dorolla Sai Hansika
  alerts/    AlertService.java, InventoryStats.java       Mithra Rudrashetty
  manager/   InventoryManager.java, MedicineFormDialog.java   Hruday Reddy
  storage/   FileManager.java, InventoryTest.java         Mahasvin Dommaraju
  ui/        UIComponents.java, Renderers.java            Virat Thipparthi
data/medicines.csv   40 sample batches
docs/                project report and images
```

| File | Classes inside | What it does | Explained by |
| --- | --- | --- | --- |
| `src/app/Main.java` | `Main` | Starts the app, finds the data file | Varshith Mannem |
| `src/app/InventoryGUI.java` | `InventoryGUI` | Main window: cards, table, alerts, chart | Varshith Mannem |
| `src/model/Product.java` | `Product`, `InvalidMedicineException` | Abstract base class and custom exception | Dorolla Sai Hansika |
| `src/model/Medicine.java` | `Medicine` | Batch data and the expiry / stock rules | Dorolla Sai Hansika |
| `src/alerts/AlertService.java` | `AlertService`, `ExpiryAlertService`, `StockAlertService` | Alert interface and its two implementations | Mithra Rudrashetty |
| `src/alerts/InventoryStats.java` | `InventoryStats` | Dashboard numbers | Mithra Rudrashetty |
| `src/manager/InventoryManager.java` | `InventoryManager` | Add, edit, delete, search, adjust stock, safe save | Hruday Reddy |
| `src/manager/MedicineFormDialog.java` | `MedicineFormDialog` | Add / Edit form with live preview | Hruday Reddy |
| `src/storage/FileManager.java` | `FileManager`, `ReportExporter` | Load / save the CSV, export the report | Mahasvin Dommaraju |
| `src/storage/InventoryTest.java` | `InventoryTest` | 22 automated tests | Mahasvin Dommaraju |
| `src/ui/UIComponents.java` | `Theme`, `CardPanel`, `StatCard`, `RoundedButton`, `RoundedBorder`, `SearchField` | Custom Swing components | Virat Thipparthi |
| `src/ui/Renderers.java` | `CellRenderer`, `StatusPillRenderer`, `AlertCellRenderer`, `StatusChart` | Table cells, status badges, alert list, chart | Virat Thipparthi |

## Run from source

Requires a JDK, version 11 or newer ([Temurin](https://adoptium.net) is free).

```bash
javac --release 11 -d out src/*/*.java  # Windows PowerShell: (Get-ChildItem src -Recurse -Filter *.java).FullName
java -cp out Main                       # start the app
java -cp out InventoryTest              # run the tests
```

Run from the project folder so `data/medicines.csv` is found. Any IDE works too: in VS Code open the folder and run `Main` (the six source folders are set in `.vscode/settings.json`); in IntelliJ mark each folder under `src` as a source root.

## Tests

`InventoryTest` runs **22 tests** against a temporary file with a fixed date, so they never touch the real data and give the same result every day. They cover add, update, delete and reload, duplicate IDs, negative quantity, impossible dates, both sides of every boundary (expiry today, day 30, day 31, quantity 9 vs 10), stock value, dashboard statistics, receiving and over-dispensing stock, ID suggestion and report export.

[CI](.github/workflows/ci.yml) compiles the code and runs every test on **Java 11 and Java 21** on every push. The source files are pure ASCII, so they compile identically everywhere.

## Limitations and roadmap

- **Single user, local file.** Data lives in one CSV on one computer.
- **Fixed limits.** 30 days and 10 units are constants in `Medicine`.
- **Simple CSV.** Names cannot contain commas.

Next steps:

- [ ] Database storage for several users and a change history
- [ ] User accounts and an audit log
- [ ] Per-medicine warning periods and reorder levels
- [ ] Barcode scanner input
- [ ] E-mail reminders when the app is closed

## Team

Built by Varshith Mannem ([varshitmannem07](https://github.com/varshitmannem07)), Dorolla Sai Hansika, Mithra Rudrashetty ([rudrashettymithra-collab](https://github.com/rudrashettymithra-collab)), Hruday Reddy, Mahasvin Dommaraju and Virat Thipparthi for CS F213 Object-Oriented Programming at BITS Pilani, Dubai Campus.

This is an educational prototype. Do not base real dispensing decisions on it.

## License

[MIT](LICENSE)
