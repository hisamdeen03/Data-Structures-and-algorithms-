import java.nio.file.Path;
import java.util.List;

public final class GridCareTest {
    private static int count=0;
    private static void check(boolean ok,String name) { count++; if (!ok) throw new AssertionError(name); System.out.println("PASS T"+String.format("%02d",count)+" "+name); }
    private static void error(Runnable r,String name) { try { r.run(); throw new AssertionError("Expected error: "+name); } catch (IllegalArgumentException|IllegalStateException expected) { check(true,name); } }
    public static void main(String[] args) throws Exception {
        GridCare.Network n=GridCare.Network.load(Path.of("network.csv"));
        check(n.locations()>=8,"at least eight named places");
        check(n.closures()==2,"ID digit 6 requires two closures");
        GridCare.Route d=GridCare.dijkstra(n,"Maradankadawala","Habarana").route();
        GridCare.Route b=GridCare.bellmanFord(n,"Maradankadawala","Habarana").route();
        check(d.minutes()==30 && d.places().equals(List.of("Maradankadawala","Nawakkulama","Ihalagama","Kekirawa Town","Palugaswewa","Habarana")),"Dijkstra route avoids closures");
        check(b.equals(d),"Bellman-Ford agrees with Dijkstra");
        GridCare.SystemModel s=new GridCare.SystemModel(n);
        s.report("F1","Habarana",3,100);
        s.report("F2","Ihalagama",1,25);
        s.report("F3","Nawakkulama",1,10);
        check(s.arrivalIds().equals(List.of("F1","F2","F3")),"FIFO receipt order");
        s.crew("C1","Maradankadawala"); s.crew("C2","Kekirawa Town");
        GridCare.Dispatch first=s.dispatch();
        check(first.faultId().equals("F2") && first.crewId().equals("C2"),"priority then nearest crew");
        check(s.dispatch().faultId().equals("F3"),"equal priority follows receipt order");
        s.undo();
        check(s.findFault("F3").status==GridCare.Status.PENDING && s.crews.get("C1").available,"undo restores fault and crew");
        check(s.dispatch().faultId().equals("F3"),"undone fault can dispatch again");
        error(s::dispatch,"no available crew");
        error(()->s.report("F4","Unknown",1,1),"unknown location");
        error(()->s.report("F1","Nawakkulama",1,1),"duplicate fault ID");
        error(()->s.report("F4","Nawakkulama",0,1),"invalid priority");
        GridCare.SystemModel empty=new GridCare.SystemModel(n);
        error(empty::dispatch,"empty fault queue");
        error(empty::undo,"empty undo history");
        System.out.println("ALL "+count+" TESTS PASSED");
    }
}
