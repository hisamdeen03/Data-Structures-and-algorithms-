# FIFO demonstration recording script

Record your own screen and voice. The program and the script are supplied; the required recording is your personal submission item.

1. Start recording with the console visible. Say: “This is the GridCare outage prototype. A FIFO queue handles reports in first-in-first-out order, so the earliest report stays at the front.”
2. Run `java -cp out GridCare network.csv`. Say: “The network has eight named locations around Maradankadawala and two illustrative flooded links because my student ID ends in six.”
3. Enter:

   ```text
   report F1 Habarana 3 100
   report F2 Ihalagama 1 25
   report F3 Nawakkulama 1 10
   list
   ```

   Say: “The arrival queue displays F1, F2, F3, in exactly the order I entered them. If I remove from a pure FIFO queue, F1 goes first, then F2, then F3. Adding a new report would place it at the back.”
4. Enter `crew C1 Maradankadawala` and `crew C2 Kekirawa_Town`, then `dispatch`. Say: “Real dispatch also has an urgent-fault requirement. A separate priority queue selects F2 first because priority one outranks priority three. The receipt queue has not lost its FIFO order. Dijkstra chooses the nearest available crew for that selected fault.”
5. Enter `list`, `undo`, and `list`. Say: “The last dispatch is placed on a separate LIFO undo stack. Undo restores the fault to pending and the crew to available. The queue, heap, and stack each solve a different requirement.”
6. Stop recording. Check that your voice, the console text, and the entire sequence are audible and readable. Submit the actual video file through your course submission system.

Suggested recording length: 2–3 minutes. Speak naturally and show your own understanding rather than reading every line word for word.
