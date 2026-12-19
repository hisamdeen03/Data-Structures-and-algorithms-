import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.*;

/** A small, single-threaded teaching prototype; times are nonnegative minutes. */
public final class GridCare {
    record Edge(String to, int minutes) {}
    record Route(int minutes, List<String> places) {
        static Route unreachable() { return new Route(Integer.MAX_VALUE, List.of()); }
        public String toString() { return places.isEmpty() ? "unreachable" : String.join(" -> ", places) + " (" + minutes + " min)"; }
    }
    static final class Network {
        private final Map<String, List<Edge>> roads = new LinkedHashMap<>();
        private final Set<String> closures = new HashSet<>();
        private static String key(String a, String b) { return a.compareTo(b) <= 0 ? a + "|" + b : b + "|" + a; }
        void location(String name) {
            if (name.isBlank() || roads.containsKey(name)) throw new IllegalArgumentException("Duplicate or empty location: " + name);
            roads.put(name, new ArrayList<>());
        }
        void road(String a, String b, int minutes) {
            require(a); require(b);
            if (a.equals(b) || minutes <= 0 || roads.get(a).stream().anyMatch(e -> e.to.equals(b)))
                throw new IllegalArgumentException("Invalid or duplicate road");
            roads.get(a).add(new Edge(b, minutes)); roads.get(b).add(new Edge(a, minutes));
        }
        void close(String a, String b) {
            require(a); require(b);
            if (roads.get(a).stream().noneMatch(e -> e.to.equals(b))) throw new IllegalArgumentException("Unknown road");
            if (!closures.add(key(a,b))) throw new IllegalArgumentException("Duplicate closure");
        }
        void require(String name) { if (!roads.containsKey(name)) throw new IllegalArgumentException("Unknown location: " + name); }
        boolean open(String a, String b) { return !closures.contains(key(a,b)); }
        int locations() { return roads.size(); }
        int closures() { return closures.size(); }
        List<Edge> neighbors(String a) { require(a); return roads.get(a); }
        static Network load(Path file) throws IOException {
            Network n = new Network(); List<String[]> roads = new ArrayList<>(), closed = new ArrayList<>();
            for (String line : Files.readAllLines(file)) {
                line = line.trim(); if (line.isEmpty() || line.startsWith("#")) continue;
                String[] cells = Arrays.stream(line.split(",", -1)).map(String::trim).toArray(String[]::new);
                switch (cells[0]) {
                    case "location" -> { if (cells.length != 2) throw new IllegalArgumentException(line); n.location(cells[1]); }
                    case "road" -> { if (cells.length != 4) throw new IllegalArgumentException(line); roads.add(cells); }
                    case "closed" -> { if (cells.length != 3) throw new IllegalArgumentException(line); closed.add(cells); }
                    default -> throw new IllegalArgumentException("Unknown network row: " + line);
                }
            }
            for (String[] r : roads) n.road(r[1], r[2], Integer.parseInt(r[3]));
            for (String[] r : closed) n.close(r[1], r[2]);
            if (n.locations() < 8) throw new IllegalArgumentException("At least eight locations required");
            return n;
        }
    }
    record Step(String selected, String distances) {}
    record Search(Route route, List<Step> steps) {}
    record Node(String name, int distance) {}
    static Search dijkstra(Network g, String start, String end) {
        g.require(start); g.require(end);
        Map<String,Integer> distance = new HashMap<>(); Map<String,String> previous = new HashMap<>();
        PriorityQueue<Node> q = new PriorityQueue<>(Comparator.comparingInt(Node::distance).thenComparing(Node::name));
        List<Step> steps = new ArrayList<>(); Set<String> visited = new HashSet<>();
        distance.put(start, 0); q.add(new Node(start,0));
        while (!q.isEmpty()) {
            Node node = q.poll(); if (!visited.add(node.name)) continue;
            for (Edge e : g.neighbors(node.name)) {
                if (!g.open(node.name,e.to) || visited.contains(e.to)) continue;
                int candidate = node.distance + e.minutes;
                if (candidate < distance.getOrDefault(e.to,Integer.MAX_VALUE)) {
                    distance.put(e.to,candidate); previous.put(e.to,node.name); q.add(new Node(e.to,candidate));
                }
            }
            steps.add(new Step(node.name, formatDistances(g,distance)));
            if (node.name.equals(end)) break;
        }
        if (!distance.containsKey(end)) return new Search(Route.unreachable(), steps);
        LinkedList<String> path = new LinkedList<>();
        for (String at=end; at!=null; at=previous.get(at)) path.addFirst(at);
        return new Search(new Route(distance.get(end),List.copyOf(path)),steps);
    }
    static Search bellmanFord(Network g, String start, String end) {
        g.require(start); g.require(end);
        Map<String,Integer> d = new HashMap<>(); Map<String,String> prev = new HashMap<>();
        d.put(start,0); List<Step> steps = new ArrayList<>();
        for (int pass=1; pass<g.locations(); pass++) {
            boolean changed=false;
            for (String u : g.roads.keySet()) for (Edge e : g.neighbors(u)) {
                if (!g.open(u,e.to) || !d.containsKey(u)) continue;
                int candidate=d.get(u)+e.minutes;
                if (candidate<d.getOrDefault(e.to,Integer.MAX_VALUE)) {
                    d.put(e.to,candidate); prev.put(e.to,u); changed=true;
                }
            }
            steps.add(new Step("pass " + pass,formatDistances(g,d)));
            if (!changed) break;
        }
        if (!d.containsKey(end)) return new Search(Route.unreachable(),steps);
        LinkedList<String> path = new LinkedList<>(); Set<String> seen = new HashSet<>();
        for (String at=end; at!=null; at=prev.get(at)) {
            if (!seen.add(at)) throw new IllegalStateException("Predecessor cycle"); path.addFirst(at);
        }
        return new Search(new Route(d.get(end),List.copyOf(path)),steps);
    }
    private static String formatDistances(Network g, Map<String,Integer> d) {
        StringJoiner j=new StringJoiner("; ");
        for (String name:g.roads.keySet()) j.add(name+"="+(d.containsKey(name)?d.get(name):"INF"));
        return j.toString();
    }
    enum Status { PENDING, ASSIGNED }
    static final class Fault {
        final String id, location; final int priority, customers; final long sequence;
        Status status=Status.PENDING; String crewId;
        Fault(String id,String location,int priority,int customers,long sequence) {
            this.id=id; this.location=location; this.priority=priority; this.customers=customers; this.sequence=sequence;
        }
        public String toString() { return id+" at "+location+" P"+priority+" customers="+customers+" "+status; }
    }
    static final class Crew {
        final String id, base; boolean available=true;
        Crew(String id,String base) { this.id=id; this.base=base; }
        public String toString() { return id+" at "+base+" "+(available?"available":"busy"); }
    }
    record Dispatch(String faultId,String crewId,Route route) {}
    static final class SystemModel {
        final Network network;
        final Map<String,Fault> faults=new HashMap<>();
        final Map<String,Crew> crews=new HashMap<>();
        final Queue<Fault> arrivals=new ArrayDeque<>();
        final PriorityQueue<Fault> pending=new PriorityQueue<>(Comparator.comparingInt((Fault f)->f.priority).thenComparingLong(f->f.sequence));
        final Deque<Dispatch> history=new ArrayDeque<>();
        long nextSequence=0;
        SystemModel(Network n) { network=n; }
        Fault report(String id,String location,int priority,int customers) {
            network.require(location);
            if (id.isBlank() || faults.containsKey(id) || priority<1 || priority>5 || customers<0)
                throw new IllegalArgumentException("Invalid or duplicate fault");
            Fault f=new Fault(id,location,priority,customers,nextSequence++);
            faults.put(id,f); arrivals.add(f); pending.add(f); return f;
        }
        Crew crew(String id,String base) {
            network.require(base);
            if (id.isBlank() || crews.containsKey(id)) throw new IllegalArgumentException("Invalid or duplicate crew");
            Crew c=new Crew(id,base); crews.put(id,c); return c;
        }
        Dispatch dispatch() {
            if (pending.isEmpty()) throw new IllegalStateException("Empty fault queue");
            Fault f=pending.peek(); Crew best=null; Route route=Route.unreachable();
            for (Crew c:crews.values()) if (c.available) {
                Route r=dijkstra(network,c.base,f.location).route;
                if (!r.places.isEmpty() && (best==null || r.minutes<route.minutes ||
                    (r.minutes==route.minutes && c.id.compareTo(best.id)<0))) { best=c; route=r; }
            }
            if (best==null) throw new IllegalStateException("No available crew can reach the fault");
            pending.remove(); f.status=Status.ASSIGNED; f.crewId=best.id; best.available=false;
            Dispatch action=new Dispatch(f.id,best.id,route); history.push(action); return action;
        }
        Dispatch undo() {
            if (history.isEmpty()) throw new IllegalStateException("No dispatch to undo");
            Dispatch action=history.peek(); Fault f=faults.get(action.faultId); Crew c=crews.get(action.crewId);
            if (f.status!=Status.ASSIGNED || !action.crewId.equals(f.crewId) || c.available)
                throw new IllegalStateException("Dispatch state changed; cannot undo");
            history.pop(); f.status=Status.PENDING; f.crewId=null; c.available=true; pending.add(f); return action;
        }
        Fault findFault(String id) { return faults.get(id); }
        List<String> arrivalIds() { return arrivals.stream().map(f->f.id).toList(); }
    }
    public static void main(String[] args) throws Exception {
        Network n=Network.load(Path.of(args.length>0?args[0]:"network.csv")); SystemModel s=new SystemModel(n);
        System.out.println("GridCare: "+n.locations()+" locations, "+n.closures()+" closed roads. Type help.");
        try (Scanner input=new Scanner(System.in)) {
            while (true) {
                System.out.print("> "); if (!input.hasNextLine()) break;
                String[] a=input.nextLine().trim().split("\\s+",-1);
                try {
                    switch (a[0].toLowerCase(Locale.ROOT)) {
                        case "quit", "exit" -> { return; }
                        case "help" -> System.out.println("report ID LOCATION PRIORITY CUSTOMERS | crew ID BASE | dispatch | undo | list | route FROM TO | trace FROM TO | quit\nQuote multiword locations with underscores, e.g. Colombo_Fort.");
                        case "report" -> { arity(a,5); System.out.println(s.report(a[1],place(a[2]),Integer.parseInt(a[3]),Integer.parseInt(a[4]))); }
                        case "crew" -> { arity(a,3); System.out.println(s.crew(a[1],place(a[2]))); }
                        case "dispatch" -> { arity(a,1); System.out.println(s.dispatch()); }
                        case "undo" -> { arity(a,1); System.out.println("Undid "+s.undo()); }
                        case "list" -> { arity(a,1); System.out.println("Arrival order: "+s.arrivalIds()); s.faults.values().stream().sorted(Comparator.comparingLong(f->f.sequence)).forEach(System.out::println); s.crews.values().stream().sorted(Comparator.comparing(c->c.id)).forEach(System.out::println); }
                        case "route" -> { arity(a,3); System.out.println(dijkstra(n,place(a[1]),place(a[2])).route); }
                        case "trace" -> { arity(a,3); for (String method:List.of("Dijkstra","Bellman-Ford")) { Search r=method.equals("Dijkstra")?dijkstra(n,place(a[1]),place(a[2])):bellmanFord(n,place(a[1]),place(a[2])); System.out.println(method+": "+r.route); r.steps.forEach(System.out::println); } }
                        default -> System.out.println("Unknown command; type help");
                    }
                } catch (IllegalArgumentException|IllegalStateException e) { System.out.println("Error: "+e.getMessage()); }
            }
        }
    }
    private static String place(String token) { return token.replace('_',' '); }
    private static void arity(String[] args,int required) { if (args.length!=required) throw new IllegalArgumentException("Expected "+(required-1)+" arguments"); }
}
