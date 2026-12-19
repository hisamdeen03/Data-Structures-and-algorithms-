# Where each figure and screenshot goes in the Word report

Open `Unit 19_Data Structures_Assignment_1001396_Seiyadu nijamdeen mohomad hisam deen.docx`. Use **Ctrl+F** in Word to find each exact sentence quoted below. Put the item immediately **after that paragraph** and before the next heading or paragraph. Add a short caption below each image.

The five SVG figures are **already embedded in the current Word report**. Check that each appears near its matching sentence; do not insert a second copy. The screenshots must be captured from your own actual program run and are **not yet in the report**.

## Five figures: check their positions

1. **`figures/01_adt_structures.svg` — seven data structures.** Under **Part 1 Task 1.1**, find: “These diagrams depict logical structure, not Java object memory layout.” Place/check Figure 1 immediately below that paragraph. Caption: **Figure 1. Examples of the seven abstract data types and their operations.**
2. **`figures/03_memory_call_stack.svg` — call stack.** Under **Part 1 Task 1.2**, find: “For main → SystemModel.dispatch → dijkstra → Network.neighbors, the conceptual stack while neighbors runs is:”. Place/check Figure 3 after the small call-stack diagram that follows that sentence. Caption: **Figure 3. Conceptual call stack during dispatch.**
3. **`figures/02_road_network.svg` — road map.** Under **Part 1 Task 1.4**, find: “The personalized location rule places this example around Maradankadawala, even though the client's fictional office in the scenario is in Western Province.” Place/check Figure 2 below that paragraph, before the road-network diagram or route discussion. Caption: **Figure 2. Illustrative road network, closures and modeled route.**
4. **`figures/05_shortest_path_traces.svg` — algorithm comparison.** Under **Part 1 Task 1.4**, find: “Both algorithms return the same 30-minute route.” Place/check Figure 5 below the paragraph starting with this sentence, after the two trace tables. Caption: **Figure 5. Dijkstra and Bellman–Ford route traces.**
5. **`figures/04_sort_results.svg` — sorting chart.** Under **Part 1 Task 1.3.2**, find: “These are observed medians on the available Java 25.0.4.1 runtime, not promises for another machine.” Place/check Figure 4 below that paragraph, near the sorting results table. Caption: **Figure 4. Measured insertion-sort and merge-sort times.**

## Screenshots: take them yourself, then insert them

First open PowerShell in this project folder and compile the program:

```powershell
javac -d out src/GridCare.java src/GridCareTest.java src/Benchmarks.java
```

Make the PowerShell window wide enough that output is readable. After each run, take a **real screenshot of the visible console** (Windows: **Win+Shift+S**), save it as a PNG, then in Word use **Insert > Pictures > This Device**. Do not use a diagram or a saved text log as a substitute for a screenshot.

1. **S1 — sorting results.** Run `java -cp out Benchmarks sort`. Capture the lines for 1,000, 10,000 and 100,000 records showing both sorting algorithms and their times. Under **Task 1.3.2**, put it directly below the sorting results table and before “These are observed medians on the available Java 25.0.4.1 runtime, not promises for another machine.” Caption: **Screenshot S1. Sorting benchmark console output.**
2. **S2 — automated tests.** Run `java -cp out GridCareTest`. Capture all 15 PASS lines and the final success line; use two screenshots if the window cannot show everything clearly. Under **Task 3.1**, find: “The saved results in results/tests.txt contain 15 PASS lines and a final success line.” Put the screenshot immediately after that paragraph and before the test results table. Caption: **Screenshot S2. Automated test run.**
3. **S3 — receipt order.** Run `java -cp out GridCare network.csv`. Enter these commands one at a time:
   ```text
   report F1 Habarana 3 100
   report F2 Ihalagama 1 25
   report F3 Nawakkulama 1 10
   list
   ```
   Capture the commands and the line **Arrival order: [F1, F2, F3]**. Under **Task 1.3.1**, find: “This demonstrates that receipt order and dispatch order serve different purposes.” Put the screenshot below that paragraph. Caption: **Screenshot S3. Reports retained in FIFO arrival order.**
4. **S4 — priority dispatch and undo.** Continue in the same console session. Enter:
   ```text
   crew C1 Maradankadawala
   crew C2 Kekirawa_Town
   dispatch
   list
   undo
   list
   ```
   Capture the dispatch result showing **F2** first and the undo/list result showing its state restored. If needed, use two screenshots to keep the text readable. Under **Task 3.1**, find the paragraph starting “The tests use exact assertions instead of merely checking that the program prints something.” Put these screenshots below that paragraph. Caption: **Screenshot S4. Priority dispatch and undo.**
5. **S5 — route trace.** In the same console enter `trace Maradankadawala Habarana`. Capture the Dijkstra and Bellman–Ford results; use two screenshots if necessary. Under **Task 1.4**, find: “Both algorithms return the same 30-minute route.” Put the screenshots after that paragraph, beside Figure 5. Caption: **Screenshot S5. Console route and trace results.**
6. **S6 — three storage structures.** Run `java -cp out Benchmarks structures`. Capture the results for array, linked list and stack at all three sizes. Under **Task 4.2**, find: “These single-run figures are in results/memory.csv, using Java 25.0.4.1.” Put the screenshot below that paragraph. The memory CSV is saved data, so show it separately only if the lecturer requests a screenshot of memory results. Caption: **Screenshot S6. Storage benchmark console output.**
7. **S7 — controlled errors.** Start a fresh `java -cp out GridCare network.csv` session. Enter `dispatch` before any reports, then `route Unknown Habarana`. Capture both error messages and show that the console remains active. Under **Task 3.1**, find the paragraph starting “Error behavior and scope.” Put it below that paragraph. Caption: **Screenshot S7. Invalid commands handled by the prototype.**

**Video:** Use `VIDEO_NARRATION.md` only as a guide. Record your own screen and voice. The video is a separate supporting item; it is not an image to paste into the Word report.

**Before submission:** Review the pictures in Word at readable size. The college brief asks for the completed Word document and a similarity report PDF through the LMS; it says not to submit the ZIP as a replacement.


