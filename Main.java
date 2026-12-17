
import apsd.classes.containers.collections.abstractcollections.WOrderedSet;
import apsd.classes.containers.collections.abstractcollections.WSet;
import apsd.classes.containers.collections.concretecollections.LLList;
import apsd.classes.containers.collections.concretecollections.LLSortedChain;
import apsd.classes.containers.collections.concretecollections.VList;
import apsd.classes.containers.collections.concretecollections.VSortedChain;
import apsd.classes.containers.deqs.WQueue;
import apsd.classes.containers.deqs.WStack;
import apsd.classes.containers.sequences.CircularVector;
import apsd.classes.containers.sequences.DynCircularVector;
import apsd.classes.containers.sequences.DynVector;
import apsd.classes.containers.sequences.Vector;
import apsd.classes.utilities.Box;
import apsd.classes.utilities.MutableNatural;
import apsd.classes.utilities.Natural;
import apsd.interfaces.containers.base.TraversableContainer;
import apsd.interfaces.containers.iterators.BackwardIterator;
import apsd.interfaces.containers.iterators.MutableBackwardIterator;
import apsd.interfaces.containers.iterators.MutableForwardIterator;

public class Main {

  static void Print(String label, TraversableContainer<?, ?> con) {
    System.out.print(label + " [size " + con.Size() + "]: ");
    con.TraverseForward(dat -> { System.out.print(dat + " "); return false; });
    System.out.println();
  }

  static public void main(String[] args) {

    System.out.println("APSD Libraries 2026!");

    // Test personali

    DynCircularVector<Long> vec = new DynCircularVector<>();
    for (long i = 1; i <= 5; i++) vec.InsertLast(i);
    vec.InsertFirst(0L);
    vec.InsertAt(99L, Natural.Of(3));
    Print("DynCircularVector", vec);
    System.out.println("AtNRemove(3) = " + vec.AtNRemove(Natural.Of(3)) + ", capacity = " + vec.Capacity());

    LLList<String> lst = new LLList<>();
    lst.InsertLast("b"); lst.InsertFirst("a"); lst.InsertLast("c");
    Print("LLList", lst);
    Print("LLList (SubSequence 1..2)", lst.SubSequence(Natural.ONE, Natural.Of(2)));

    VSortedChain<Integer> chn = new VSortedChain<>();
    for (int x : new int[] { 7, 3, 9, 3, 1 }) chn.Insert(x);
    Print("VSortedChain", chn);
    System.out.println("Predecessor(7) = " + chn.Predecessor(7) + ", Successor(7) = " + chn.Successor(7));

    WOrderedSet<Integer> set = new WOrderedSet<>(chn);
    Print("WOrderedSet (da chain, senza duplicati)", set);

    WStack<Integer> stk = new WStack<>(set);
    WQueue<Integer> que = new WQueue<>(set);
    System.out.println("Stack top = " + stk.Top() + ", Queue head = " + que.Head());

    // Altri test personali (con verifica automatica OK/FAIL)

    System.out.println();
    System.out.println("--- Altri test personali ---");

    // Vector: Swap, ShiftLeft/ShiftRight, Realloc
    Vector<Integer> fix = new Vector<>(Natural.Of(5));
    for (int i = 0; i < 5; i++) fix.SetAt(i * 10, Natural.Of(i));
    fix.Swap(Natural.ZERO, Natural.Of(4));
    Check("Vector Swap(0,4)", Str(fix), "40 10 20 30 0");
    fix.ShiftLeft(Natural.ONE, Natural.ONE);
    Check("Vector ShiftLeft(1,1)", Str(fix), "40 20 30 0 null");
    fix.ShiftRight(Natural.ZERO, Natural.Of(2));
    Check("Vector ShiftRight(0,2)", Str(fix), "null null 40 20 30");
    fix.Realloc(Natural.Of(7));
    Check("Vector Realloc(7)", Str(fix), "null null 40 20 30 null null");
    Check("Vector GetAt fuori range", Throws(() -> fix.GetAt(Natural.Of(7))), true);

    // CircularVector: costruzione da container e Realloc che srotola il buffer
    CircularVector<Integer> cir = new CircularVector<>(fix.SubSequence(Natural.Of(2), Natural.Of(4)));
    Check("CircularVector da SubSequence(2..4)", Str(cir), "40 20 30");
    cir.ShiftFirstLeft();
    Check("CircularVector ShiftFirstLeft", Str(cir), "20 30 null");
    cir.SetLast(50);
    Check("CircularVector SetLast + Size", Str(cir) + " | " + cir.Size(), "20 30 50 | 3");

    // DynVector: Expand/Reduce e crescita/riduzione della capacità
    DynVector<Integer> dyn = new DynVector<>();
    for (int i = 0; i < 20; i++) dyn.InsertLast(i);
    long capfull = dyn.Capacity().ToLong();
    Check("DynVector Size dopo 20 InsertLast", dyn.Size().ToLong(), 20L);
    Check("DynVector Capacity >= Size", capfull >= 20, true);
    dyn.Reduce(Natural.Of(18));
    Check("DynVector Reduce(18)", Str(dyn), "0 1");
    Check("DynVector Capacity ridotta", dyn.Capacity().ToLong() < capfull, true);
    dyn.Expand(Natural.Of(2));
    Check("DynVector Expand(2) aggiunge null", Str(dyn), "0 1 null null");
    Check("DynVector Reduce oltre Size", Throws(() -> dyn.Reduce(Natural.Of(10))), true);

    // VList: iteratori mutabili avanti/indietro e fold
    VList<Integer> vl = new VList<>();
    for (int i = 1; i <= 5; i++) vl.InsertLast(i);
    MutableForwardIterator<Integer> fit = vl.FIterator();
    while (fit.IsValid()) { fit.SetCurrent(fit.GetCurrent() * fit.GetCurrent()); fit.Next(); }
    Check("VList quadrati via FIterator", Str(vl), "1 4 9 16 25");
    StringBuilder rev = new StringBuilder();
    BackwardIterator<Integer> bit = vl.BIterator();
    while (bit.IsValid()) rev.append(bit.DataNPrev()).append(' ');
    Check("VList BIterator (al contrario)", rev.toString().trim(), "25 16 9 4 1");
    Check("VList FoldForward (somma)", vl.FoldForward((dat, acc) -> acc + dat, 0), 55);
    Check("VList FoldBackward (concat)", vl.FoldBackward((dat, acc) -> acc + dat + ",", ""), "25,16,9,4,1,");
    Check("VList Exists(16) / Exists(7)", vl.Exists(16) + " " + vl.Exists(7), "true false");

    // LLList: Filter, Remove, GetNSet, LastNRemove
    LLList<Integer> ll = new LLList<>(vl);
    ll.InsertAt(9, Natural.Of(2));
    Check("LLList InsertAt(9, 2)", Str(ll), "1 4 9 9 16 25");
    Check("LLList Multiplicity(9)", ll.Multiplicity(9).ToLong(), 2L);
    ll.Filter(x -> x % 2 == 1);
    Check("LLList Filter (solo dispari)", Str(ll), "1 9 9 25");
    Check("LLList GetNSetFirst(0)", ll.GetNSetFirst(0), 1);
    Check("LLList LastNRemove", ll.LastNRemove(), 25);
    Check("LLList Remove(9) toglie una occorrenza", ll.Remove(9) + " " + Str(ll), "true 0 9");
    Check("LLList IsEqual VList diversa", ll.IsEqual(vl), false);

    // LLSortedChain: Min/Max, NRemove, SearchPredecessor/Successor
    LLSortedChain<String> lsc = new LLSortedChain<>();
    for (String s : new String[] { "pera", "mela", "kiwi", "uva", "mela", "fico" }) lsc.Insert(s);
    Check("LLSortedChain ordinata", Str(lsc), "fico kiwi mela mela pera uva");
    Check("LLSortedChain Min/Max", lsc.Min() + " " + lsc.Max(), "fico uva");
    Check("LLSortedChain SearchSuccessor(kiwi)", lsc.SearchSuccessor("kiwi").ToLong(), 2L);
    Check("LLSortedChain Predecessor(lampone)", lsc.Predecessor("lampone"), "kiwi");
    Check("LLSortedChain MinNRemove", lsc.MinNRemove(), "fico");
    Check("LLSortedChain SuccessorNRemove(mela)", lsc.SuccessorNRemove("mela"), "pera");
    lsc.RemoveMax();
    Check("LLSortedChain dopo RemoveMax", Str(lsc), "kiwi mela mela");
    Check("LLSortedChain Predecessor(primo) = null", lsc.Predecessor("kiwi"), null);

    // WSet su VList: niente duplicati, operazioni insiemistiche
    WSet<Integer> pari = new WSet<>(new VList<>(), null);
    WSet<Integer> tre = new WSet<>();
    for (int i = 0; i <= 12; i += 2) pari.Insert(i);
    for (int i = 0; i <= 12; i += 3) tre.Insert(i);
    Check("WSet Insert duplicato rifiutato", pari.Insert(4), false);
    WSet<Integer> inter = new WSet<>(pari);
    inter.Intersection(tre);
    Check("WSet Intersection (multipli di 6)", Sorted(inter), "0 6 12");
    WSet<Integer> diff = new WSet<>(pari);
    diff.Difference(tre);
    Check("WSet Difference", Sorted(diff), "2 4 8 10");
    diff.Union(inter);
    Check("WSet Union torna ai pari", diff.IsEqual(pari), true);
    Check("WSet AllRemoved", diff.AllRemoved(pari) + " " + diff.IsEmpty(), "true true");

    // WOrderedSet: SomeInserted, Successor, RemoveMin
    WOrderedSet<Integer> os = new WOrderedSet<>(new LLSortedChain<Integer>(), null);
    Check("WOrderedSet SomeInserted (vuoto)", os.SomeInserted(new LLList<Integer>()), false);
    os.AllInserted(tre);
    Check("WOrderedSet da set non ordinato", Str(os), "0 3 6 9 12");
    Check("WOrderedSet Successor(4)/Predecessor(4)", os.Successor(4) + " " + os.Predecessor(4), "6 3");
    os.RemoveMin();
    os.RemoveSuccessor(6);
    Check("WOrderedSet RemoveMin + RemoveSuccessor(6)", Str(os), "3 6 12");

    // WStack / WQueue su LLList: LIFO/FIFO, SwapTop, liste vuote
    WStack<Character> pila = new WStack<>(new LLList<>());
    WQueue<Character> coda = new WQueue<>(new LLList<>());
    for (char c : "ciao".toCharArray()) { pila.Push(c); coda.Enqueue(c); }
    StringBuilder out = new StringBuilder();
    while (!pila.IsEmpty()) out.append(pila.TopNPop());
    out.append('|');
    while (!coda.IsEmpty()) out.append(coda.HeadNDequeue());
    Check("WStack/WQueue ordine LIFO|FIFO", out.toString(), "oaic|ciao");
    pila.Push('x'); pila.SwapTop('y');
    Check("WStack SwapTop", pila.Top(), 'y');
    pila.Pop();
    Check("WStack vuota: Top = null", pila.Top(), null);
    coda.Dequeue();
    Check("WQueue vuota: Dequeue non esplode", coda.IsEmpty(), true);

    // Terzo blocco di test personali

    System.out.println();
    System.out.println("--- Terzo blocco ---");

    // Regressione: Multiplicity e IsEqual "a multinsieme" (bug del ';' corretto)
    Vector<Integer> v3 = new Vector<>(Natural.Of(3));
    v3.SetAt(1, Natural.ZERO); v3.SetAt(1, Natural.ONE); v3.SetAt(2, Natural.Of(2));
    LLList<Integer> perm = new LLList<>(); perm.InsertLast(2); perm.InsertLast(1); perm.InsertLast(1);
    LLList<Integer> altro = new LLList<>(); altro.InsertLast(1); altro.InsertLast(2); altro.InsertLast(2);
    Check("Multiplicity(1) su Vector", v3.Multiplicity(1).ToLong(), 2L);
    Check("Multiplicity(7) assente", v3.Multiplicity(7).ToLong(), 0L);
    Check("Multiplicity(null) su Vector di null", new Vector<Integer>(Natural.Of(3)).Multiplicity(null).ToLong(), 3L);
    Check("IsEqual multinsieme: permutazione", v3.IsEqual((TraversableContainer<?, Integer>) perm), true);
    Check("IsEqual multinsieme: stessa size, elementi diversi", v3.IsEqual((TraversableContainer<?, Integer>) altro), false);
    Check("IsEqual sequenza: permutazione non uguale", v3.IsEqual(perm), false);

    // Vector: shift ai bordi, GetNSetAt, IsInBound
    Vector<Integer> bordi = new Vector<>(perm);
    bordi.ShiftFirstRight();
    Check("Vector ShiftFirstRight", Str(bordi), "null 2 1");
    Vector<Integer> bordi2 = new Vector<>(altro);
    bordi2.ShiftLastLeft();
    Check("Vector ShiftLastLeft", Str(bordi2), "1 2 null");
    Vector<Integer> bordi3 = new Vector<>(altro);
    bordi3.ShiftLastRight();
    Check("Vector ShiftLastRight", Str(bordi3), "1 2 null");
    Check("Vector vuoto: ShiftLastLeft non esplode", Throws(() -> new Vector<Integer>().ShiftLastLeft()), false);
    Check("Vector GetNSetAt", bordi3.GetNSetAt(8, Natural.ONE) + " " + Str(bordi3), "2 1 8 null");
    Check("Vector IsInBound(2)/(3)", bordi3.IsInBound(Natural.Of(2)) + " " + bordi3.IsInBound(Natural.Of(3)), "true false");

    // DynCircularVector: inserimenti e rimozioni alternati a cavallo del buffer
    DynCircularVector<Integer> dq = new DynCircularVector<>();
    for (int i = 1; i <= 4; i++) { dq.InsertLast(i); dq.InsertFirst(-i); }
    Check("DynCircularVector alternato", Str(dq), "-4 -3 -2 -1 1 2 3 4");
    dq.InsertAt(0, Natural.Of(4));
    Check("DynCircularVector InsertAt(0, 4)", Str(dq), "-4 -3 -2 -1 0 1 2 3 4");
    Check("DynCircularVector Search(0)", dq.Search(0), Natural.Of(4));
    dq.RemoveAt(Natural.ONE);
    Check("DynCircularVector RemoveAt(1)", Str(dq), "-4 -2 -1 0 1 2 3 4");
    Check("DynCircularVector FirstNRemove/LastNRemove", dq.FirstNRemove() + " " + dq.LastNRemove(), "-4 4");
    dq.Clear();
    dq.InsertFirst(42);
    Check("DynCircularVector riuso dopo Clear", Str(dq) + " | " + dq.Size(), "42 | 1");

    // LLList: iteratori mutabili, Reset, Next(n), ForEach
    LLList<Integer> itl = new LLList<>();
    for (int i = 1; i <= 6; i++) itl.InsertLast(i);
    MutableBackwardIterator<Integer> mbi = itl.BIterator();
    while (mbi.IsValid()) { mbi.SetCurrent(-mbi.GetCurrent()); mbi.Prev(); }
    Check("LLList BIterator SetCurrent (negati)", Str(itl), "-1 -2 -3 -4 -5 -6");
    MutableForwardIterator<Integer> mfi = itl.FIterator();
    mfi.Next(2);
    Check("LLList FIterator Next(2)", mfi.GetCurrent(), -3);
    mfi.Reset();
    Check("LLList FIterator Reset", mfi.GetCurrent(), -1);
    Check("LLList FIterator ForEachForward trova -4", mfi.ForEachForward(x -> x == -4), true);
    Check("LLList FIterator dopo ForEach punta a -5", mfi.GetCurrent(), -5);
    mfi.Next(2);
    Check("LLList FIterator esaurito", mfi.IsValid(), false);
    Check("LLList GetCurrent su iteratore esaurito lancia", Throws(() -> mfi.GetCurrent()), true);
    Check("LLList Next su iteratore esaurito lancia", Throws(() -> mfi.Next()), true);

    // VSortedChain: Search/Exists, RemovePredecessor, Filter, IsEqual con LLSortedChain
    VSortedChain<Integer> vsc = new VSortedChain<>();
    for (int x : new int[] { 50, 10, 40, 20, 30, 20 }) vsc.Insert(x);
    Check("VSortedChain Search(25) assente", vsc.Search(25), null);
    Check("VSortedChain Exists(40)", vsc.Exists(40), true);
    Check("VSortedChain SearchPredecessor(25)", vsc.SearchPredecessor(25), Natural.Of(2));
    vsc.RemovePredecessor(30);
    Check("VSortedChain RemovePredecessor(30)", Str(vsc), "10 20 30 40 50");
    vsc.Filter(x -> x != 40);
    Check("VSortedChain Filter (via il 40)", Str(vsc), "10 20 30 50");
    LLSortedChain<Integer> lsc2 = new LLSortedChain<>(vsc);
    Check("VSortedChain IsEqual LLSortedChain", vsc.IsEqual(lsc2), true);
    lsc2.Insert(35);
    Check("LLSortedChain Insert(35) in mezzo", Str(lsc2), "10 20 30 35 50");
    Check("VSortedChain IsEqual dopo modifica", vsc.IsEqual(lsc2), false);

    // WOrderedSet: Max, MaxNRemove, PredecessorNRemove, IsEqual fra implementazioni
    WOrderedSet<Integer> wo1 = new WOrderedSet<>(new VSortedChain<Integer>(), lsc2);
    WOrderedSet<Integer> wo2 = new WOrderedSet<>(new LLSortedChain<Integer>(), vsc);
    Check("WOrderedSet Insert(10) duplicato", wo1.Insert(10), false);
    Check("WOrderedSet Remove(99) assente", wo1.Remove(99), false);
    Check("WOrderedSet Max", wo1.Max(), 50);
    Check("WOrderedSet PredecessorNRemove(50)", wo1.PredecessorNRemove(50), 35);
    Check("WOrderedSet IsEqual (VSorted vs LLSorted)", wo1.IsEqual(wo2), true);
    Check("WOrderedSet MaxNRemove", wo2.MaxNRemove(), 50);
    Check("WOrderedSet IsEqual dopo MaxNRemove", wo1.IsEqual(wo2), false);
    WOrderedSet<Integer> vuoto = new WOrderedSet<>();
    Check("WOrderedSet vuoto: Min/Max = null", vuoto.Min() + " " + vuoto.Max(), "null null");

    // Elementi null nelle liste
    VList<String> conNull = new VList<>();
    conNull.InsertLast("a"); conNull.InsertLast(null); conNull.InsertLast("b"); conNull.InsertLast(null);
    Check("VList Exists(null)", conNull.Exists(null), true);
    Check("VList Search(null)", conNull.Search(null), Natural.ONE);
    Check("VList Multiplicity(null)", conNull.Multiplicity(null).ToLong(), 2L);
    conNull.RemoveOccurrences(null);
    Check("VList RemoveOccurrences(null)", Str(conNull), "a b");

    // WStack / WQueue costruiti da container
    WStack<Integer> adotta = new WStack<>(new VList<>(itl));                  // WStack(List): usa la lista com'è
    WStack<Integer> pila2 = new WStack<>((TraversableContainer<?, Integer>) itl); // WStack(con): Push di ogni elemento
    WQueue<Integer> coda2 = new WQueue<>(new LLList<Integer>(), itl);
    Check("WStack(List): Top = primo della lista", adotta.Top(), -1);
    Check("WStack da container: Top = ultimo inserito", pila2.Top(), -6);
    Check("WQueue da container: Head = primo", coda2.Head(), -1);
    Check("WStack/WQueue Size", pila2.Size() + " " + coda2.Size(), "6 6");
    pila2.Clear(); coda2.Clear();
    Check("WStack/WQueue IsEmpty dopo Clear", pila2.IsEmpty() && coda2.IsEmpty(), true);
    Check("WStack TopNSwap su vuota", pila2.TopNSwap(1), null);

    // Utility: Natural, MutableNatural, Box
    Check("Natural.Of(-1) lancia", Throws(() -> Natural.Of(-1)), true);
    Check("Natural.ZERO.Decrement() lancia", Throws(() -> Natural.ZERO.Decrement()), true);
    Natural tre3 = Natural.Of(3);
    Check("Natural Increment non muta l'originale", tre3.Increment() + " " + tre3, "4 3");
    Check("Natural compareTo/equals", (Natural.Of(2).compareTo(tre3) < 0) + " " + Natural.Of(3).equals(tre3), "true true");
    MutableNatural mn = new MutableNatural(5);
    Check("MutableNatural GetNIncrement restituisce il vecchio", mn.GetNIncrement() + " " + mn, "5 6");
    mn.Zero();
    Check("MutableNatural Decrement da zero lancia", Throws(mn::Decrement), true);
    Box<String> box = new Box<>();
    Check("Box vuoto IsNull", box.IsNull(), true);
    box.Set("ok");
    Check("Box Set/Get + copia", box.Get() + " " + new Box<>(box).Get(), "ok ok");

    // Quarto blocco di test personali

    System.out.println();
    System.out.println("--- Quarto blocco ---");

    // Liste: bordi di InsertAt/SetAt/RemoveAt/Swap, sequenze vuote
    BordiLista("VList", new VList<Integer>());
    BordiLista("LLList", new LLList<Integer>());

    // SubSequence ed Empty: indipendenza dall'originale e tipo conservato
    Vector<Integer> sei = new Vector<>(Natural.Of(6));
    for (int i = 0; i < 6; i++) sei.SetAt(i, Natural.Of(i));
    Vector<Integer> pezzo = sei.SubSequence(Natural.ZERO, Natural.Of(2));
    sei.SetAt(99, Natural.ZERO);
    Check("Vector SubSequence indipendente dall'originale", Str(pezzo), "0 1 2");
    Check("Vector SubSequence(2,2) un solo elemento", Str(sei.SubSequence(Natural.Of(2), Natural.Of(2))), "2");
    Check("Vector SubSequence(4,1) vuota", sei.SubSequence(Natural.Of(4), Natural.ONE).IsEmpty(), true);
    Check("Vector Empty non tocca l'originale", sei.Empty().IsEmpty() + " " + sei.Size(), "true 6");
    DynVector<Integer> dsub = new DynVector<>(sei).SubSequence(Natural.ONE, Natural.Of(3));
    dsub.InsertLast(4);
    Check("DynVector SubSequence resta dinamico", Str(dsub), "1 2 3 4");
    VSortedChain<Integer> ssub = new VSortedChain<>(sei).SubSequence(Natural.ONE, Natural.Of(3));
    ssub.Insert(0); ssub.Insert(4);
    Check("VSortedChain SubSequence resta ordinata", Str(ssub), "0 2 3 4 4");

    // DynVector: Realloc, InsertAt in mezzo, AtNRemove, Grow, riuso dopo Clear
    DynVector<String> dv = new DynVector<>();
    for (String s : new String[] { "a", "b", "d", "e" }) dv.InsertLast(s);
    dv.InsertAt("c", Natural.Of(2));
    Check("DynVector InsertAt in mezzo", Str(dv), "a b c d e");
    Check("DynVector AtNRemove(0)", dv.AtNRemove(Natural.ZERO) + " " + Str(dv), "a b c d e");
    dv.Realloc(Natural.Of(2));
    Check("DynVector Realloc(2) tronca", Str(dv) + " | " + dv.Size(), "b c | 2");
    dv.Grow(Natural.Of(10));
    Check("DynVector Grow(10): Size invariata, Capacity aumentata", dv.Size().ToLong() == 2 && dv.Capacity().ToLong() >= 12, true);
    dv.Clear();
    dv.InsertFirst("z");
    Check("DynVector riuso dopo Clear", Str(dv) + " | " + dv.Size(), "z | 1");

    // CircularVector: Swap a cavallo del buffer ruotato, Realloc dopo la rotazione
    CircularVector<Integer> cv = new CircularVector<>(Natural.Of(5));
    for (int i = 0; i < 5; i++) cv.SetAt(i, Natural.Of(i));
    cv.ShiftFirstLeft();
    Check("CircularVector ShiftFirstLeft", Str(cv), "1 2 3 4 null");
    cv.Swap(Natural.ZERO, Natural.Of(4));
    Check("CircularVector Swap(0,4)", Str(cv), "null 2 3 4 1");
    cv.Realloc(Natural.Of(3));
    Check("CircularVector Realloc(3) dopo rotazione", Str(cv), "null 2 3");
    cv.Realloc(Natural.ZERO);
    Check("CircularVector Realloc(0)", cv.IsEmpty(), true);

    // Fold e Traverse: contenitori vuoti e interruzione anticipata
    VList<Integer> cinque = new VList<>();
    for (int i = 1; i <= 5; i++) cinque.InsertLast(i);
    Check("FoldForward su vuoto = valore iniziale", new VList<Integer>().FoldForward((d, acc) -> acc + d, 7), 7);
    Check("Exists/Multiplicity su vuoto", new LLList<Integer>().Exists(1) + " " + new LLList<Integer>().Multiplicity(1), "false 0");
    StringBuilder visti = new StringBuilder();
    boolean stop = cinque.TraverseBackward(d -> { visti.append(d).append(' '); return d % 2 == 0; });
    Check("TraverseBackward si ferma al primo pari", stop + " " + visti.toString().trim(), "true 5 4");
    BackwardIterator<Integer> bi = cinque.BIterator();
    Check("BIterator ForEachBackward trova 2", bi.ForEachBackward(d -> d == 2), true);
    Check("BIterator dopo ForEach punta a 1", bi.GetCurrent(), 1);
    Check("TraverseForward senza match = false", cinque.TraverseForward(d -> d > 10), false);

    // Insiemi e collezioni: operazioni con se stessi e valori di ritorno
    WSet<Integer> vs = new WSet<>(new VList<Integer>(), cinque);
    WSet<Integer> ls = new WSet<>(new LLList<Integer>(), cinque);
    WOrderedSet<Integer> ws = new WOrderedSet<>(cinque);
    vs.Difference(vs); ls.Difference(ls); ws.Difference(ws);
    Check("Difference con se stesso svuota (VList/LLList/ordinato)", vs.IsEmpty() + " " + ls.IsEmpty() + " " + ws.IsEmpty(), "true true true");
    VList<Integer> unione = new VList<>(cinque);
    Check("VList Union con se stessa termina e non cambia", Terminates(() -> unione.Union(unione)) + " " + Str(unione), "true 1 2 3 4 5");
    WSet<Integer> inter2 = new WSet<>(cinque);
    inter2.Intersection(new WSet<Integer>());
    Check("Intersection con insieme vuoto svuota", inter2.IsEmpty(), true);
    WSet<Integer> rit = new WSet<>();
    Check("AllInserted con duplicati = false", rit.AllInserted(new VList<>(new Vector<>(perm))), false);
    Check("SomeRemoved parziale = true", rit.SomeRemoved(cinque), true);
    rit.Insert(3);
    Check("AllRemoved parziale = false", rit.AllRemoved(cinque), false);
    VSortedChain<Integer> m1 = new VSortedChain<>();
    for (int x : new int[] { 1, 1, 2, 3, 5 }) m1.Insert(x);
    LLSortedChain<Integer> m2 = new LLSortedChain<>();
    for (int x : new int[] { 1, 3, 4, 5 }) m2.Insert(x);
    m1.Intersection(m2);
    Check("SortedChain Intersection per fusione", Str(m1), "1 3 5");
    m1.Union(m2);
    Check("SortedChain Union resta ordinata (con duplicati)", Str(m1), "1 1 3 3 4 5 5");

    // Stress test casuali confrontati con le collezioni di java.util
    StressLista("VList", new VList<Integer>());
    StressLista("LLList", new LLList<Integer>());
    StressDynVector("DynVector", new DynVector<Integer>());
    StressDynVector("DynCircularVector", new DynCircularVector<Integer>());
    StressSortedChain("VSortedChain", new VSortedChain<Integer>());
    StressSortedChain("LLSortedChain", new LLSortedChain<Integer>());
    StressSet("WSet su VList", new WSet<>(new VList<Integer>(), null), false);
    StressSet("WSet su LLList", new WSet<>(new LLList<Integer>(), null), false);
    StressSet("WOrderedSet su VSortedChain", new WOrderedSet<>(new VSortedChain<Integer>(), null), true);
    StressSet("WOrderedSet su LLSortedChain", new WOrderedSet<>(new LLSortedChain<Integer>(), null), true);
    StressDeqs();

    System.out.println();
    System.out.println("Test personali: " + passed + " OK, " + failed + " FAIL");

  }

  static final int OPS = 3000;

  static void BordiLista(String nome, apsd.interfaces.containers.collections.List<?, Integer> lst) {
    lst.InsertAt(5, lst.Size());
    Check(nome + " InsertAt(Size) su vuota", Str(lst), "5");
    Check(nome + " InsertAt oltre Size lancia", Throws(() -> lst.InsertAt(0, Natural.Of(3))), true);
    lst.InsertLast(6); lst.InsertLast(7);
    lst.Swap(Natural.ZERO, Natural.Of(2));
    lst.Swap(Natural.ONE, Natural.ONE);
    Check(nome + " Swap(0,2) e Swap(1,1)", Str(lst), "7 6 5");
    Check(nome + " GetNSetLast", lst.GetNSetLast(9) + " " + Str(lst), "5 7 6 9");
    Check(nome + " SetAt fuori range lancia", Throws(() -> lst.SetAt(0, Natural.Of(3))), true);
    Check(nome + " RemoveAt fuori range lancia", Throws(() -> lst.RemoveAt(Natural.Of(3))), true);
    lst.Clear();
    Check(nome + " vuota: GetFirst/GetLast/LastNRemove lanciano",
        Throws(lst::GetFirst) && Throws(lst::GetLast) && Throws(lst::LastNRemove), true);
  }

  static String Ref(java.util.Collection<Integer> ref) {
    StringBuilder sb = new StringBuilder();
    for (Integer x : ref) sb.append(x).append(' ');
    return sb.toString().trim();
  }

  static void StressLista(String nome, apsd.interfaces.containers.collections.List<?, Integer> lst) {
    java.util.Random rnd = new java.util.Random(2026);
    java.util.ArrayList<Integer> ref = new java.util.ArrayList<>();
    int errori = 0;
    for (int op = 0; op < OPS; op++) {
      int sz = ref.size(), x = rnd.nextInt(100);
      switch (rnd.nextInt(5)) {
        case 0 -> { int p = rnd.nextInt(sz + 1); lst.InsertAt(x, Natural.Of(p)); ref.add(p, x); }
        case 1 -> { lst.InsertLast(x); ref.add(x); }
        case 2 -> { if (sz > 0) { int p = rnd.nextInt(sz); if (!ref.remove(p).equals(lst.AtNRemove(Natural.Of(p)))) errori++; } }
        case 3 -> { if (sz > 0) { int p = rnd.nextInt(sz); lst.SetAt(x, Natural.Of(p)); ref.set(p, x); } }
        default -> { if (lst.Remove(x) != ref.remove((Integer) x)) errori++; }
      }
      if (lst.Size().ToLong() != ref.size()) errori++;
    }
    Check("Stress " + nome + " vs ArrayList (" + OPS + " op)", errori + " " + Str(lst).equals(Ref(ref)), "0 true");
  }

  static void StressDynVector(String nome, apsd.interfaces.containers.sequences.DynVector<?, Integer> vec) {
    java.util.Random rnd = new java.util.Random(2410);
    java.util.ArrayList<Integer> ref = new java.util.ArrayList<>();
    int errori = 0;
    for (int op = 0; op < OPS; op++) {
      int sz = ref.size(), x = rnd.nextInt(100);
      switch (rnd.nextInt(6)) {
        case 0 -> { vec.InsertFirst(x); ref.add(0, x); }
        case 1 -> { vec.InsertLast(x); ref.add(x); }
        case 2 -> { int p = rnd.nextInt(sz + 1); vec.InsertAt(x, Natural.Of(p)); ref.add(p, x); }
        case 3 -> { if (sz > 0) { if (!ref.remove(0).equals(vec.FirstNRemove())) errori++; } }
        case 4 -> { if (sz > 0) { int p = rnd.nextInt(sz); if (!ref.remove(p).equals(vec.AtNRemove(Natural.Of(p)))) errori++; } }
        default -> { if (sz > 0) { int p = rnd.nextInt(sz); if (!ref.get(p).equals(vec.GetAt(Natural.Of(p)))) errori++; } }
      }
      if (vec.Size().ToLong() != ref.size() || vec.Capacity().ToLong() < ref.size()) errori++;
    }
    Check("Stress " + nome + " vs ArrayList (" + OPS + " op)", errori + " " + Str(vec).equals(Ref(ref)), "0 true");
  }

  static void StressSortedChain(String nome, apsd.interfaces.containers.collections.ordered.SortedChain<?, Integer> chn) {
    java.util.Random rnd = new java.util.Random(17);
    java.util.ArrayList<Integer> ref = new java.util.ArrayList<>();
    int errori = 0;
    for (int op = 0; op < OPS; op++) {
      int x = rnd.nextInt(60);
      switch (rnd.nextInt(4)) {
        case 0, 1 -> { chn.Insert(x); ref.add(x); java.util.Collections.sort(ref); }
        case 2 -> { if (chn.Remove(x) != ref.remove((Integer) x)) errori++; }
        default -> {
          if (chn.Exists(x) != ref.contains(x)) errori++;
          Integer min = ref.isEmpty() ? null : ref.get(0), max = ref.isEmpty() ? null : ref.get(ref.size() - 1);
          if (!java.util.Objects.equals(chn.Min(), min) || !java.util.Objects.equals(chn.Max(), max)) errori++;
        }
      }
    }
    Check("Stress " + nome + " vs ArrayList ordinata (" + OPS + " op)", errori + " " + Str(chn).equals(Ref(ref)), "0 true");
  }

  static void StressSet(String nome, apsd.interfaces.containers.collections.Set<?, Integer> set, boolean ordinato) {
    java.util.Random rnd = new java.util.Random(99);
    java.util.TreeSet<Integer> ref = new java.util.TreeSet<>();
    int errori = 0;
    for (int op = 0; op < OPS; op++) {
      int x = rnd.nextInt(80);
      switch (rnd.nextInt(3)) {
        case 0 -> { if (set.Insert(x) != ref.add(x)) errori++; }
        case 1 -> { if (set.Remove(x) != ref.remove(x)) errori++; }
        default -> { if (set.Exists(x) != ref.contains(x)) errori++; }
      }
      if (set.Size().ToLong() != ref.size()) errori++;
    }
    String contenuto = ordinato ? Str(set) : Sorted(set);
    Check("Stress " + nome + " vs TreeSet (" + OPS + " op)", errori + " " + contenuto.equals(Ref(ref)), "0 true");
  }

  static void StressDeqs() {
    java.util.Random rnd = new java.util.Random(7);
    WStack<Integer> st = new WStack<>(new LLList<>());
    WQueue<Integer> qu = new WQueue<>();
    java.util.ArrayDeque<Integer> rst = new java.util.ArrayDeque<>(), rqu = new java.util.ArrayDeque<>();
    int errori = 0;
    for (int op = 0; op < OPS; op++) {
      int x = rnd.nextInt(1000);
      if (rnd.nextInt(3) > 0) { st.Push(x); rst.push(x); qu.Enqueue(x); rqu.addLast(x); }
      else {
        if (!java.util.Objects.equals(st.TopNPop(), rst.pollFirst())) errori++;
        if (!java.util.Objects.equals(qu.HeadNDequeue(), rqu.pollFirst())) errori++;
      }
      if (st.Size().ToLong() != rst.size() || qu.Size().ToLong() != rqu.size()) errori++;
    }
    Check("Stress WStack/WQueue vs ArrayDeque (" + OPS + " op)", errori, 0);
  }

  /** true se l'operazione termina entro 2 secondi (per scovare cicli infiniti). */
  static boolean Terminates(Runnable fun) {
    Thread thr = new Thread(fun);
    thr.setDaemon(true);
    thr.start();
    try { thr.join(2000); } catch (InterruptedException exc) { return false; }
    return !thr.isAlive();
  }

  static int passed = 0, failed = 0;

  static void Check(String label, Object actual, Object expected) {
    boolean ok = (actual == null) ? expected == null : actual.equals(expected);
    if (ok) passed++; else failed++;
    System.out.println((ok ? "  OK   " : "  FAIL ") + label + (ok ? "" : "  -> ottenuto: " + actual + ", atteso: " + expected));
  }

  static boolean Throws(Runnable fun) {
    try { fun.run(); return false; } catch (RuntimeException exc) { return true; }
  }

  static String Str(TraversableContainer<?, ?> con) {
    StringBuilder sb = new StringBuilder();
    con.TraverseForward(dat -> { sb.append(dat).append(' '); return false; });
    return sb.toString().trim();
  }

  /** Stampa ordinata, per confrontare insiemi non ordinati. */
  static String Sorted(TraversableContainer<?, Integer> con) {
    return Str(new VSortedChain<>(con));
  }

}