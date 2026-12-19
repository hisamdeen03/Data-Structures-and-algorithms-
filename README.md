# GridCare outage dispatch prototype

Java 17 console prototype for the DSA assignment. The road graph and closures are defined in `network.csv`; all routing, demonstration, and trace commands read that file.

## Run

```powershell
javac -d out src/GridCare.java src/GridCareTest.java src/Benchmarks.java
java -cp out GridCare network.csv
java -cp out GridCareTest
java -cp out Benchmarks sort
java -cp out Benchmarks structures
java -cp out Benchmarks memory array 100000
```

The network file contains `location,name`, `road,from,to,minutes`, and `closed,from,to` rows. Roads are bidirectional. A closed road remains documented but is excluded from routing. The eight named places are in the Maradankadawala area. ID digit 6 requires two closed roads. Road links, hypothetical flood closures, and minutes are illustrative model assumptions; verify them locally before claiming real travel times or deploying a dispatcher.

The console accepts `help`, `report <id> <location> <priority 1..5> <customers>`, `crew <id> <base>`, `dispatch`, `undo`, `list`, `route <from> <to>`, `trace <from> <to>`, and `quit`. Priority 1 is most urgent. Equal priorities follow report arrival order. The nearest available crew is chosen by shortest travel time; ties use lexicographic crew ID. `undo` reverses the most recent dispatch if the fault and crew still have the expected states.

`report` appends to the FIFO arrival queue and inserts into a separate priority heap. Dispatch takes the highest-priority pending fault; the FIFO queue remains an audit view of receipt order. The prototype does not model concurrent callers, persistence, security, or live road updates.
