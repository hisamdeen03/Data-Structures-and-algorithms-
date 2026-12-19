import java.util.*;

/** Run in a quiet JVM; wall-clock numbers are environment-specific. */
public final class Benchmarks {
    static volatile long sink;
    static void insertionSort(int[] a) {
        for (int i=1;i<a.length;i++) { int key=a[i],j=i-1; while (j>=0 && a[j]>key) { a[j+1]=a[j]; j--; } a[j+1]=key; }
    }
    static void mergeSort(int[] a) { merge(a,new int[a.length],0,a.length); }
    static void merge(int[] a,int[] tmp,int lo,int hi) {
        if (hi-lo<=1) return; int mid=(lo+hi)>>>1;
        merge(a,tmp,lo,mid); merge(a,tmp,mid,hi);
        int i=lo,j=mid,k=lo;
        while (i<mid && j<hi) tmp[k++]=a[i]<=a[j]?a[i++]:a[j++];
        while (i<mid) tmp[k++]=a[i++]; while (j<hi) tmp[k++]=a[j++];
        System.arraycopy(tmp,lo,a,lo,hi-lo);
    }
    static long median(long[] a) { Arrays.sort(a); return a[a.length/2]; }
    static double ms(long nanos) { return nanos/1_000_000.0; }
    static void sort() {
        System.out.println("algorithm,records,median_ms,repeat_count,seed");
        for (int n:new int[]{1000,10000,100000}) {
            int[] source=new Random(20261210+n).ints(n,0,1_000_000).toArray();
            int[] expected=source.clone(); Arrays.sort(expected);
            for (String method:List.of("insertion","merge")) {
                for (int warm=0;warm<2;warm++) runSort(method,source,expected);
                long[] timings=new long[5];
                for (int i=0;i<timings.length;i++) timings[i]=runSort(method,source,expected);
                System.out.printf(Locale.ROOT,"%s,%d,%.3f,5,%d%n",method,n,ms(median(timings)),20261210+n);
            }
        }
    }
    static long runSort(String method,int[] source,int[] expected) {
        int[] a=source.clone(); long t=System.nanoTime();
        if (method.equals("insertion")) insertionSort(a); else mergeSort(a);
        long elapsed=System.nanoTime()-t;
        if (!Arrays.equals(a,expected)) throw new AssertionError("Incorrect sort"); sink=a[a.length-1]; return elapsed;
    }
    interface Store { void add(int id); boolean contains(int id); }
    static final class ArrayStore implements Store {
        int[] data; int length;
        ArrayStore(int size) { data=new int[size]; }
        public void add(int id) { data[length++]=id; }
        public boolean contains(int id) { for(int i=0;i<length;i++) if(data[i]==id)return true;return false; }
    }
    static final class LinkedStore implements Store {
        final LinkedList<Integer> data=new LinkedList<>();
        public void add(int id) { data.add(id); }
        public boolean contains(int id) { return data.contains(id); }
    }
    static final class StackStore implements Store {
        final ArrayDeque<Integer> data=new ArrayDeque<>();
        public void add(int id) { data.push(id); }
        public boolean contains(int id) { return data.contains(id); }
    }
    static Store create(String kind,int size) { return switch(kind) {
        case "array" -> new ArrayStore(size); case "linked" -> new LinkedStore(); default -> new StackStore();
    }; }
    static void structures() {
        System.out.println("structure,records,insert_median_ms,lookup_median_ms,approx_payload_bytes,lookups");
        for (int n:new int[]{1000,10000,100000}) for(String kind:List.of("array","linked","stack")) {
            for(int w=0;w<2;w++) runStore(kind,n);
            long[] adds=new long[5],lookups=new long[5];
            for(int rep=0;rep<5;rep++) { long[] times=runStore(kind,n); adds[rep]=times[0];lookups[rep]=times[1]; }
            String bytes=kind.equals("array")?Integer.toString(4*n):"JVM-dependent";
            System.out.printf(Locale.ROOT,"%s,%d,%.3f,%.3f,%s,300%n",kind,n,ms(median(adds)),ms(median(lookups)),bytes);
        }
    }
    static long usedMemory() {
        Runtime runtime=Runtime.getRuntime();
        for(int i=0;i<3;i++) { System.gc(); try { Thread.sleep(30); } catch(InterruptedException e) { Thread.currentThread().interrupt(); } }
        return runtime.totalMemory()-runtime.freeMemory();
    }
    static void memory(String kind,int n) {
        // Run one case per JVM; this is a coarse retained-heap observation, not object sizing.
        long before=usedMemory(); Store store=create(kind,n);
        for(int i=0;i<n;i++) store.add(i);
        long after=usedMemory();
        if(!store.contains(n-1))throw new AssertionError("Store lost last item");
        System.out.println(kind+","+n+","+Math.max(0,after-before));
    }
    static long[] runStore(String kind,int n) {
        Store store=create(kind,n); long begin=System.nanoTime();
        for(int i=0;i<n;i++)store.add(i); long mid=System.nanoTime();
        long found=0; for(int i=0;i<300;i++) if(store.contains((i*9973)%n))found++;
        long end=System.nanoTime(); if(found!=300)throw new AssertionError("Lookup failed"); sink=found;
        return new long[]{mid-begin,end-mid};
    }
    public static void main(String[] args) {
        if(args.length==3 && args[0].equals("memory")) { memory(args[1],Integer.parseInt(args[2])); return; }
        if (args.length!=1) throw new IllegalArgumentException("Use sort, structures, or memory KIND SIZE");
        switch(args[0]) { case "sort" -> sort(); case "structures" -> structures(); default -> throw new IllegalArgumentException(args[0]); }
    }
}
