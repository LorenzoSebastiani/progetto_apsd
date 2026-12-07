package apsd.classes.containers.collections.concretecollections;

import apsd.classes.containers.collections.concretecollections.bases.LLChainBase;
import apsd.classes.containers.collections.concretecollections.bases.LLNode;
import apsd.classes.utilities.Box;
import apsd.classes.utilities.Natural;
import apsd.interfaces.containers.base.TraversableContainer;
import apsd.interfaces.containers.collections.ordered.SortedChain;

/** Object: Concrete sorted chain implementation on linked-list. */
public class LLSortedChain<Data extends Comparable<? super Data>> extends LLChainBase<LLSortedChain<Data>, Data> implements SortedChain<LLSortedChain<Data>, Data> {

  /*
   * Su una lista GetAt costa O(n), quindi la ricerca binaria costerebbe O(n log n):
   * qui tutto è ridefinito con scansioni lineari che si fermano appena superano il dato.
   */

  public LLSortedChain() { super(); }

  /** Copia di una catena già ordinata: basta copiarla in ordine, O(n). */
  public LLSortedChain(LLSortedChain<Data> chn) { super(chn); }

  public LLSortedChain(TraversableContainer<?, Data> con) {
    super();
    if (con == null) { throw new NullPointerException("Container cannot be null!"); }
    con.TraverseForward(dat -> { Insert(dat); return false; });
  }

  /** Collega un nuovo nodo dopo prev (in testa se prev è null). */
  private void LinkAfter(LLNode<Data> prev, Data dat) {
    Box<LLNode<Data>> ref = (prev == null) ? headref : prev.GetNext();
    LLNode<Data> node = new LLNode<>(dat, ref.Get());
    ref.Set(node);
    if (tailref.Get() == prev) tailref.Set(node);
    size.Increment();
  }

  /** Scollega il nodo dopo prev (la testa se prev è null) e ne restituisce il dato. */
  private Data UnlinkNext(LLNode<Data> prev) {
    Box<LLNode<Data>> ref = (prev == null) ? headref : prev.GetNext();
    LLNode<Data> node = ref.Get();
    ref.Set(node.GetNext().Get());
    if (tailref.Get() == node) tailref.Set(prev);
    size.Decrement();
    return node.Get();
  }

  /** Nodo successivo a prev (la testa se prev è null). */
  private LLNode<Data> NextOf(LLNode<Data> prev) {
    return (prev == null) ? headref.Get() : prev.GetNext().Get();
  }

  @Override
  public LLSortedChain<Data> Empty() { return new LLSortedChain<>(); }

  /** Nodo del predecessore di dat: l'ultimo nodo con valore < dat (null se non esiste). */
  protected LLNode<Data> PredFind(Data dat) {
    LLNode<Data> prd = null;
    for (LLNode<Data> node = headref.Get(); node != null && node.Get().compareTo(dat) < 0; node = node.GetNext().Get()) {
      prd = node;
    }
    return prd;
  }

  /** Nodo che precede il nodo del predecessore di dat (null se il predecessore è in testa o non esiste). */
  protected LLNode<Data> PredPredFind(Data dat) {
    LLNode<Data> pp = null, prd = null;
    for (LLNode<Data> node = headref.Get(); node != null && node.Get().compareTo(dat) < 0; node = node.GetNext().Get()) {
      pp = prd;
      prd = node;
    }
    return pp;
  }

  /** Nodo che precede il successore di dat: l'ultimo nodo con valore <= dat (null se non esiste). */
  protected LLNode<Data> PredSuccFind(Data dat) {
    LLNode<Data> ps = null;
    for (LLNode<Data> node = headref.Get(); node != null && node.Get().compareTo(dat) <= 0; node = node.GetNext().Get()) {
      ps = node;
    }
    return ps;
  }

  /** In coda in O(1) se dat >= ultimo (caso tipico: copia di dati già ordinati). */
  @Override
  public boolean Insert(Data dat) {
    if (dat == null) return false;
    if (tailref.IsNull() || tailref.Get().Get().compareTo(dat) <= 0) {
      LinkAfter(tailref.Get(), dat);
    } else {
      LinkAfter(PredSuccFind(dat), dat);
    }
    return true;
  }

  @Override
  public boolean Remove(Data dat) {
    if (dat == null) return false;
    LLNode<Data> prd = PredFind(dat);
    LLNode<Data> cand = NextOf(prd);
    if (cand == null || cand.Get().compareTo(dat) != 0) return false;
    UnlinkNext(prd);
    return true;
  }

  @Override
  public Natural Search(Data dat) {
    if (dat == null) return null;
    long idx = 0;
    for (LLNode<Data> node = headref.Get(); node != null; node = node.GetNext().Get(), idx++) {
      int cmp = node.Get().compareTo(dat);
      if (cmp == 0) return Natural.Of(idx);
      if (cmp > 0) break;
    }
    return null;
  }

  @Override
  public Natural SearchPredecessor(Data dat) {
    if (dat == null) return null;
    long idx = 0;
    for (LLNode<Data> node = headref.Get(); node != null && node.Get().compareTo(dat) < 0; node = node.GetNext().Get()) { idx++; }
    return (idx == 0) ? null : Natural.Of(idx - 1);
  }

  @Override
  public Natural SearchSuccessor(Data dat) {
    if (dat == null) return null;
    long idx = 0;
    LLNode<Data> node = headref.Get();
    for (; node != null && node.Get().compareTo(dat) <= 0; node = node.GetNext().Get()) { idx++; }
    return (node == null) ? null : Natural.Of(idx);
  }

  @Override
  public Data Predecessor(Data dat) {
    if (dat == null) return null;
    LLNode<Data> prd = PredFind(dat);
    return (prd == null) ? null : prd.Get();
  }

  @Override
  public void RemovePredecessor(Data dat) { PredecessorNRemove(dat); }

  @Override
  public Data PredecessorNRemove(Data dat) {
    if (dat == null || headref.IsNull() || headref.Get().Get().compareTo(dat) >= 0) return null;
    return UnlinkNext(PredPredFind(dat));
  }

  @Override
  public Data Successor(Data dat) {
    if (dat == null) return null;
    LLNode<Data> suc = NextOf(PredSuccFind(dat));
    return (suc == null) ? null : suc.Get();
  }

  @Override
  public void RemoveSuccessor(Data dat) { SuccessorNRemove(dat); }

  @Override
  public Data SuccessorNRemove(Data dat) {
    if (dat == null) return null;
    LLNode<Data> ps = PredSuccFind(dat);
    return (NextOf(ps) == null) ? null : UnlinkNext(ps);
  }

  @Override
  public boolean InsertIfAbsent(Data dat) {
    if (dat == null) return false;
    LLNode<Data> prd = PredFind(dat);
    LLNode<Data> next = NextOf(prd);
    if (next != null && next.Get().compareTo(dat) == 0) return false;
    LinkAfter(prd, dat);
    return true;
  }

  /** Le occorrenze sono contigue subito dopo il predecessore. */
  @Override
  public void RemoveOccurrences(Data dat) {
    if (dat == null) return;
    LLNode<Data> prd = PredFind(dat);
    for (LLNode<Data> next = NextOf(prd); next != null && next.Get().compareTo(dat) == 0; next = NextOf(prd)) {
      UnlinkNext(prd);
    }
  }

}