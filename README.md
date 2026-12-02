# MediFlow – Smart Healthcare. Smoother Appointments.

## Open in VS Code

1. **File → Open Folder…** and choose this `MediFlow` folder. Accept the recommended extensions (Live Server, Extension Pack for Java).
2. **Website (HTML/CSS/JS):** right-click `web/index.html` → **Open with Live Server** (or just double-click the file). Files: `web/index.html`, `web/css/styles.css`, `web/js/app.js`, `web/images/background.jpg`.
3. **Java console app:** open the Run and Debug panel and press ▶ **MediFlow (console)** or **MediFlow (console, demo data)**. Or from the terminal:
   ```
   mkdir out
   javac -d out src/*.java
   java -cp out Main --demo
   ```

Patients are registered with a **date of birth** (`yyyy-MM-dd`); the age is calculated from it in both the website and the Java app.

---

NIBM HDSE – Programming Data Structures and Algorithms I – Coursework 1
Language: Java (console application) · IDE: NetBeans · No database · No external libraries · No Java Collections

---

## 1. System architecture and purpose of each class

```
MediFlow/
└── src/
    ├── Main.java                 starts the program (java Main  |  java Main --demo)
    ├── ConsoleUI.java            menus, prompts and printing (talks to AppointmentManager)
    ├── InputHelper.java          reads + validates keyboard input (never crashes)
    ├── Validator.java            all validation rules (name, date of birth, date, time, ...)
    ├── TextUtil.java             table padding + [SUCCESS]/[WARNING]/[ERROR] messages
    │
    ├── AppointmentManager.java   the "brain": owns all structures and business rules
    ├── Patient.java              patient data
    ├── Appointment.java          appointment data + priority + arrival sequence number
    ├── PatientSchedule.java      patient + their next active appointment (for sorting)
    ├── UndoAction.java           one entry of the undo history
    │
    ├── PatientManagement.java    DATA STRUCTURE: singly linked list of patients
    ├── AppointmentRegistry.java  DATA STRUCTURE: linked list of every appointment (any status)
    ├── PriorityQueue.java        DATA STRUCTURE: linked-list priority queue (waiting list)
    ├── Stack.java                DATA STRUCTURE: linked-list stack (undo history)
    │
    ├── SearchAlgorithms.java     ALGORITHMS: linear search, binary search
    └── SortingAlgorithms.java    ALGORITHMS: bubble sort, insertion sort
```

Layers (each class has one job):

| Layer | Classes | Responsibility |
|---|---|---|
| Entry | Main | start-up only |
| Interface | ConsoleUI, InputHelper, TextUtil | talk to the receptionist |
| Rules | AppointmentManager, Validator | decide what is allowed |
| Data | Patient, Appointment, PatientSchedule, UndoAction | hold information |
| Data structures | PatientManagement, AppointmentRegistry, PriorityQueue, Stack | store the data |
| Algorithms | SearchAlgorithms, SortingAlgorithms | search and sort |

## 2. Data structures and algorithms used by each feature

| Menu option | Data structure | Algorithm |
|---|---|---|
| 1 Register patient | **Linked list** (`PatientManagement.insert`) | Duplicate check = linear traversal; pushes to **Stack** for undo |
| 2 Book appointment | **Priority Queue** (`enqueue`), AppointmentRegistry | Ordered insertion using priority + sequence number; **Stack** push |
| 3 View waiting list | **Priority Queue** (`display`) | Traversal in service order |
| 4 Serve next | **Priority Queue** (`dequeue`) | Remove the head (highest priority, FIFO on ties) |
| 5 Cancel | Registry (find by ID), **Priority Queue** (`remove`) | Linear search by ID; **Stack** push |
| 6 View all patients | **Linked list** (`display`) | Traversal |
| 7 Search | Array copy of the linked list | **Linear Search** (ID, name), **Binary Search** (ID) |
| 8 Sort | Array copy of the linked list | **Bubble Sort** (name), **Insertion Sort** (date/time) |
| 9 Undo | **Stack** (`push`, `pop`, `peek`) | LIFO |

Algorithm count: priority-queue insertion, linear search (ID), linear search (name), binary search, bubble sort, insertion sort, stack LIFO undo = **7 algorithms**.

---

## 3. Source code

The complete source of all 16 classes is in the `src/` folder (also in the ZIP). Every class compiles with no warnings and has no TODOs or placeholders.

## 4. How to create and run the project in NetBeans

1. **Install** a JDK (8 or newer) and NetBeans. Extract the NetBeans zip fully to a permanent folder before launching it.
2. **File → New Project → Java with Ant → Java Application → Next.**
3. Project Name: `MediFlow`. **Untick "Create Main Class"** (we bring our own). Finish.
4. Copy the 16 `.java` files from this project's `src/` folder into the new project's `src` folder on disk (e.g. `Documents\NetBeansProjects\MediFlow\src\`). Files must sit directly in `src` (default package) – there are no `package` lines.
5. Back in NetBeans the files appear under **Source Packages → `<default package>`**. If they do not, right-click the project → **Reload**/close and reopen the project.
6. Set the main class: right-click project → **Properties → Run → Main Class → Browse → Main**.
7. *(Optional, for demos)* Same Run page → **Arguments:** `--demo` loads 6 sample patients and 7 appointments.
8. **Run:** press **F6** (or the green ▶ button). Type into the **Output** window; press ENTER after each entry.
9. **Clean and Build** (Shift+F11) creates `dist/MediFlow.jar`; run it with `java -jar dist/MediFlow.jar`.

### Without NetBeans (terminal)
```
cd MediFlow
mkdir out
javac -d out src/*.java
java -cp out Main            # normal start
java -cp out Main --demo     # with sample data
```

### Uploading to GitHub (coursework submission)
1. Create an empty repository on github.com (e.g. `mediflow`).
2. In the project folder create a `.gitignore` containing:
   ```
   build/
   dist/
   nbproject/private/
   out/
   ```
3. Commands:
   ```
   git init
   git add .
   git commit -m "Clinic appointment management system"
   git branch -M main
   git remote add origin https://github.com/<your-username>/mediflow.git
   git push -u origin main
   ```
4. Copy the repository URL and paste it into the LMS submission box. For a group, add every member as a collaborator and make several commits each (the viva may ask who wrote what).

---

## 5. Sample program executions

Run with `java Main --demo`.

**Menu**
```
========================================
                MEDIFLOW
Smart Healthcare. Smoother Appointments.
========================================

1. Register New Patient
2. Book Appointment
...
10. Exit
```

**3 – View Waiting List (demo data)**
```
Pos  Appt ID  Patient ID Patient Name          Date        Time   Reason                  Priority
1    A003     P003       Ruwan Fernando        2026-12-05  08:15  Chest pain              EMERGENCY
2    A005     P005       amal jayasinghe       2026-12-03  14:30  Severe accident injury  EMERGENCY
3    A002     P002       Kamala Silva          2026-12-04  10:00  High fever              URGENT
4    A007     P006       Chathuri Weerasinghe  2026-12-04  15:45  Asthma attack           URGENT
5    A001     P001       Nimal Perera          2026-12-05  09:30  Routine check-up        NORMAL
6    A004     P004       Anusha de Mel         2026-12-06  11:00  Blood pressure test     NORMAL
7    A006     P002       Kamala Silva          2026-12-08  09:00  Follow-up visit         NORMAL
```
Emergency first, then Urgent, then Normal; inside each group the earlier booking (A003 before A005, A002 before A007, A001 → A004 → A006) is first.

**7 → 2 – Binary Search for P004**
```
Binary Search steps:
  Step 1: low=1, high=6, middle=3 -> P003  target is larger, search the RIGHT half
  Step 2: low=4, high=6, middle=5 -> P005  target is smaller, search the LEFT half
  Step 3: low=4, high=4, middle=4 -> P004  MATCH
  Comparisons made: 3 (list size: 6)
```
The same search with **Linear Search** needs 4 comparisons; on 1,000 patients the difference would be up to 1,000 vs about 10.

**8 → 1 – Bubble Sort by name (original order untouched)**
```
P005  amal jayasinghe  /  P004  Anusha de Mel  /  P006  Chathuri Weerasinghe
P002  Kamala Silva     /  P001  Nimal Perera   /  P003  Ruwan Fernando
Bubble Sort made 15 comparisons, 11 swaps in 5 pass(es).
```
(sorting ignores upper/lower case, so `amal` comes before `Anusha`)

**8 → 2 – Insertion Sort by next appointment (a new patient has no appointment)**
```
1  P005  amal jayasinghe       A005  2026-12-03  14:30  Emergency
2  P002  Kamala Silva          A002  2026-12-04  10:00  Urgent     (her earlier of two appointments)
...
7  P007  Zed Newcomer          -- no active appointment --
```

**9 – Undo (cancel, then undo restores the original queue position)**
```
Undo history (newest first):
  1. Cancelled appointment A001 for Nimal Perera  <-- will be undone next
[SUCCESS] Undo successful: appointment A001 was restored to the waiting list (queue position 5).
```

---

## 6. Test cases with expected results

All of these were run through the compiled program with scripted keyboard input (JDK 21). Result column = what the program actually did.

| # | Test | Steps | Expected | Result |
|---|---|---|---|---|
| 1 | Register patients | Option 1 with valid data | Unique ID P001, P002… and confirmation | PASS |
| 2 | Duplicate patient | Register same name + contact again | Error, nothing added | PASS |
| 3 | Invalid inputs | Empty name, `123`, date of birth `2999-01-01`, `abc`, `1800-05-05`, gender `x`, contact `12345` | Each rejected, prompt repeats | PASS |
| 4 | Book – unknown patient | Patient `P009` / `X1` | Error, no appointment | PASS |
| 5 | Book – bad date/time/priority | `2026-02-30`, `2026-13-01`, `25:00`, `9:5`, priority `0`, `4`, `x` | Each rejected | PASS |
| 6 | Same patient, same slot | Book twice at same date/time | Error on second | PASS |
| 7 | Priority order | Demo data (3 priorities mixed) | Emergency → Urgent → Normal | PASS |
| 8 | FIFO for equal priority | 3 Normal bookings (P001, P002, P003) | Served P001, P002, P003 | PASS |
| 9 | Emergency first | Emergency booked last | Served before earlier Urgent/Normal | PASS |
| 10 | Urgent before Normal | Urgent booked after Normal | Served before Normal | PASS |
| 11 | Serve | Option 4 repeatedly | Highest priority removed; details shown | PASS |
| 12 | Serve on empty list | Option 4 with no waiting patients | Warning, no crash | PASS |
| 13 | Cancel | Cancel A002, answer `y` | Removed from list, list recalculated | PASS |
| 14 | Cancel – decline | Answer `n` | Appointment unchanged | PASS |
| 15 | Cancel served appt | Cancel A003 after it was served | Error: already served | PASS |
| 16 | Cancel twice / unknown | A001 twice; `A999`; `ABC` | Already-cancelled warning; not-found; format error | PASS |
| 17 | Search by ID (linear/binary) | `P004`, `p4` | Found, steps and comparison count shown | PASS |
| 18 | Search – missing ID | `P009` | "No patient found" | PASS |
| 19 | Name search, mixed case | `NIMAL`, `kAmAlA siLVA`, `AMAL` | Matches found regardless of case | PASS |
| 20 | Name search – no match | `xyz` | Warning | PASS |
| 21 | Sort by name | Option 8 → 1 | A–Z, case-insensitive; original order intact | PASS |
| 22 | Sort by date/time | Option 8 → 2 | Earliest first; patient with 2 appts uses earliest; no-appt patients last | PASS |
| 23 | Undo booking | Book, then undo | Appointment removed | PASS |
| 24 | Undo registration | Register, then undo | Patient removed | PASS |
| 25 | Undo cancellation | Cancel A001, undo | Back at queue position 5 (same place as before) | PASS |
| 26 | LIFO | Register → book → undo → undo | Booking undone first, then registration | PASS |
| 27 | Undo after serving | Serve, then option 9 | "Nothing to undo" (history cleared) | PASS |
| 28 | Undo on empty history | Option 9 at start | Warning | PASS |
| 29 | Empty system | Options 2,3,4,6,7,8 with no data | Warnings, no crash | PASS |
| 30 | Invalid menu choice | `abc`, `11`, empty line | Error, menu again | PASS |
| 31 | Exit confirmation | `10` → `n` (stays), `10` → `y` (exits) | Works | PASS |
| 32 | Input stream ends | Close input mid-entry | Clean exit, no exception | PASS |

Tests were run through the console, not as JUnit tests. Re-run any of them yourself with `java Main --demo`.

---

## 7. Algorithm complexity (n = number of items)

| Operation | Best | Average | Worst | Space | Notes |
|---|---|---|---|---|---|
| Priority queue `enqueue` (sorted linked list) | O(1) | O(n) | O(n) | O(1) | best = new item goes to the front |
| Priority queue `dequeue` / `peek` | O(1) | O(1) | O(1) | O(1) | always the head |
| Priority queue `remove` (cancel) / `positionOf` | O(1) | O(n) | O(n) | O(1) | linked list must be walked |
| Linear search (ID or name) | O(1) | O(n) | O(n) | O(1) | name search is always O(n) (all matches) |
| Binary search (ID) | O(1) | O(log n) | O(log n) | O(1) | needs sorted data |
| Bubble sort (with early exit) | O(n) | O(n²) | O(n²) | O(1) | stable |
| Insertion sort | O(n) | O(n²) | O(n²) | O(1) | stable; fast on nearly-sorted data |
| Stack `push` / `pop` / `peek` | O(1) | O(1) | O(1) | O(1) | linked list, top pointer |
| Linked list `insert` (tail pointer) | O(1) | O(1) | O(1) | O(1) | |
| Linked list `delete` / `findById` | O(1) | O(n) | O(n) | O(1) | |
| Copying list to array (`toArray`) | O(n) | O(n) | O(n) | O(n) | needed so sorting never alters the original |

### Why each structure/algorithm was chosen

- **Linked list for patients** – patients are only added at the end and rarely removed, no size limit and no array resizing; tail pointer makes registration O(1).
- **Sorted linked-list priority queue** – the waiting list must be *displayed* in service order and items must be *cancelled* from the middle. A sorted list gives O(1) serving and trivial in-order display. (A binary heap would give O(log n) insertion, but cannot show the list in order without copying and sorting it.)
- **Stack** – undo must reverse the *most recent* action first, which is exactly LIFO.
- **Linear search** – works on unsorted data and for partial, case-insensitive name matches that can return several results.
- **Binary search** – patient IDs are issued in increasing order, so the list is already sorted by ID; binary search is far faster for large lists.
- **Bubble sort** – simple to explain; used for the name sort. **Insertion sort** – also simple and efficient when data is already partly ordered; used for the date/time sort.

---

## 8. The two proposed new functionalities in detail

### New Feature 1 – Emergency Priority Scheduling

**Idea:** the next patient is always the most urgent one; patients of equal urgency are served first-come-first-served.

**Data:** every `Appointment` has `priority` (1 Emergency, 2 Urgent, 3 Normal) and `sequenceNumber` (1, 2, 3 … in booking order, never reused).

**Rule** (`PriorityQueue.comesBefore(a, b)`):
```java
if (a.getPriority() != b.getPriority()) return a.getPriority() < b.getPriority();
return a.getSequenceNumber() < b.getSequenceNumber();
```

**Insertion (`enqueue`)** walks from the head and stops at the first node that must come *after* the new appointment, then links the new node in. Because the list is always sorted, the head is always the next patient:
- `dequeue()` = remove head → O(1)
- `display()` = walk the list → already in service order
- cancel = `remove(id)` → unlink node, list stays sorted
- undo-cancel = `enqueue` again with the *original* sequence number → returns to its old position

Example: queue `[E1, U1, N1]`; new Emergency E2 → inserted after E1 and before U1: `[E1, E2, U1, N1]`.

### New Feature 2 – Fast Patient Search and Smart Sorting

**Search (menu 7)**
1. *Linear search by ID* – checks patients one by one.
2. *Binary search by ID* – `low`, `high`, `mid`; compares the middle ID with the target and discards half of the list each step. It works because the patient array is ascending by ID (IDs are issued in increasing order and patients are appended at the end).
3. *Name search* – linear search on `fullName.toLowerCase().contains(keyword.toLowerCase())`. It is case-insensitive, accepts part of a name, and returns every match. Binary search is not suitable here because names are not unique and partial matches are not ordered.

Each search prints its steps (up to 20 patients) and the comparison count so the algorithm can be demonstrated live.

**Sort (menu 8)**
1. *By name A–Z* – **Bubble Sort**, comparing names ignoring case (ID breaks ties).
2. *By appointment date/time* – **Insertion Sort** over `PatientSchedule` objects. Rules:
   - A patient with several waiting appointments is represented by the **earliest** one (next active appointment).
   - Patients with **no** waiting appointment are listed **last**, in registration order.
   - Date and time are compared as the text `yyyy-MM-dd HH:mm`, which sorts correctly because every part has a fixed width.

Both sorts work on a **copy** (`toArray()`), so the registration order in the linked list is never changed. No `Arrays.sort` / `Collections.sort` is used.

### Bonus – Undo (Stack / LIFO)
- Registering, booking and cancelling each `push` an `UndoAction` onto the stack.
- Undo shows the history (newest first), asks for confirmation, then `pop`s the newest entry – the *last* action done is the *first* undone.
- Register undo → patient removed. Booking undo → appointment removed from queue and registry. Cancel undo → appointment restored to the queue in its original position.
- **Safety rule:** serving a patient cannot be reversed and may invalidate older entries, so serving **clears the history**. Undo also re-checks that the action is still valid; if not, it refuses and discards the entry.

---

## 9. Design decisions and assumptions (be ready to explain these)

- IDs (P001…, A001…) are never reused, even after an undo, so an ID can never refer to two different records.
- A duplicate patient = same name (ignoring case) **and** same contact number.
- Contact numbers: exactly 10 digits starting with 0 (Sri Lankan format). Date of birth: `yyyy-MM-dd`, real date, not in the future, at most 120 years ago (age is calculated from it).
- Dates: `yyyy-MM-dd`, real calendar date, years 2000–2100 (leap years handled). Time: 24-hour `HH:mm`. Past dates are *not* rejected, so demo data works at any time – add a check in `Validator.isValidDate` if your lecturer wants it.
- A patient cannot have two waiting appointments at the identical date and time.
- Used from `java.lang`/`java.util` only: `String` methods, `Scanner` (keyboard), `Integer.parseInt`. No collections, `PriorityQueue`, `Stack`, `ArrayList` or sorting helpers.
- Plain arrays appear only as temporary copies for searching/sorting; they are justified because binary search and sorting need index access.

---

## 10. Viva questions and answers

**Data structures**

1. *Which data structures did you use and where?* Linked list (patients, all-appointment registry), priority queue (waiting list), stack (undo). Arrays only as temporary copies for search/sort.
2. *Why a linked list for patients and not an array?* No fixed size or resizing, O(1) insertion at the end using the tail pointer, deletion without shifting elements. Weakness: no direct index access, so I copy to an array for binary search and sorting.
3. *How does your priority queue work?* A linked list kept sorted by (priority, arrival sequence). `enqueue` inserts at the correct place; the head is always the next patient.
4. *How do you guarantee FIFO for equal priorities?* Each appointment gets an increasing sequence number when booked; the comparison uses it when priorities are equal, and a new item is placed after all existing items of the same priority.
5. *Why not a heap?* A heap gives O(log n) insertion, but the waiting list must be shown in order and cancelled from the middle. In a heap, display needs a copy and repeated removals (O(n log n)), and cancel needs a search plus re-heapify. Our list is small, so simplicity wins. I can explain how a heap would be implemented.
6. *Complexity of enqueue and dequeue?* enqueue O(n) worst/average, O(1) best; dequeue O(1).
7. *What is LIFO and where do you use it?* Last In, First Out. Undo pops the most recent action first: if I register, book, then cancel, undo reverses cancel, then booking, then registration.
8. *How does `pop` work in your stack?* Take the data from `top`, move `top` to `top.next`, decrease size – O(1).
9. *Why does serving clear the undo history?* A served patient cannot be safely "un-served", and older entries might refer to that appointment. Clearing avoids unsafe or inconsistent undo.
10. *What is the purpose of `AppointmentRegistry`?* The queue only holds waiting appointments. The registry knows all appointments so I can tell "not found" from "already served" or "already cancelled".
11. *Why is the `tail` pointer useful?* It makes insertion at the end O(1) instead of walking the whole list.

**Algorithms**

12. *Explain linear search and its complexity.* Check each element in turn. Best O(1), average and worst O(n). Works on unsorted data.
13. *Explain binary search and its requirement.* Compare with the middle element and discard half each time. It needs sorted data. Best O(1), average/worst O(log n).
14. *Why is the patient list sorted by ID for binary search?* IDs are generated in increasing order and patients are appended at the end, so the list is always ascending by ID.
15. *Why linear search for names?* Names are not unique, the user may type only part of a name, and the search is case-insensitive, so every patient must be checked.
16. *How does bubble sort work?* Repeated passes compare neighbours and swap if out of order; the largest unsorted value bubbles to the end each pass. I stop early if a pass makes no swap. Best O(n), average/worst O(n²).
17. *How does insertion sort work?* Take the next element, shift larger sorted elements right, and insert it in the gap. Best O(n), average/worst O(n²).
18. *Why bubble sort for names and insertion sort for dates?* The coursework asked for two different sorts. Both are easy to explain. Insertion sort is a good fit for date/time because the data is often nearly ordered.
19. *What does "stable" mean and are your sorts stable?* Equal items keep their original relative order. Both sorts only swap/shift when the left item is strictly greater, so yes. That is why no-appointment patients stay in registration order.
20. *How do you avoid destroying the original patient order?* Sorting is done on an array copy made by `toArray()`.
21. *Could you use a better sort?* Yes – merge sort or quick sort run in O(n log n). I used the simpler ones because the module asks for them and clinic lists are small.
22. *How do you compare dates and times without a date library?* Dates are validated by my own code and joined as `yyyy-MM-dd HH:mm`; because each part is fixed-width and zero-padded, text comparison gives chronological order.

**System / design**

23. *How is validation done?* `Validator` has pure true/false rules; `InputHelper` loops until input is valid; the manager re-checks and throws `IllegalArgumentException`/`IllegalStateException`, which the UI catches.
24. *How do you handle a patient with several appointments when sorting by date?* The earliest waiting appointment is used.
25. *What happens to a cancelled appointment on undo?* Status goes back to Waiting and it is enqueued again with its original sequence number, so it returns to the same position.
26. *Which OOP principles did you use?* Encapsulation (private fields, getters), single responsibility per class, abstraction (the UI never touches the nodes), and separation of UI from logic.
27. *What would you improve?* Replace the sorted list with a heap, store data in files/a database, add doctors and time-slot conflicts, reject past dates.
28. *Why is `Patient` immutable-style (final fields)?* Registered details do not change in this system, which prevents accidental modification.
