package apsd.classes.containers.collections.concretecollections;

import apsd.classes.containers.collections.concretecollections.bases.VChainBase;
import apsd.classes.utilities.Natural;
import apsd.interfaces.containers.base.TraversableContainer;
import apsd.interfaces.containers.collections.ordered.SortedChain;

/** Object: Concrete set implementation via (dynamic circular) vector. */
public class VSortedChain<Data extends Comparable<? super Data>> extends VChainBase<VSortedChain<Data>, Data> implements SortedChain<VSortedChain<Data>, Data> {

  public VSortedChain() { super(); }

  /** Non si copia il contenitore così com'è: va ordinato, quindi si inserisce un dato alla volta. */
  public VSortedChain(TraversableContainer<?, Data> con) {
    super();
    if (con == null) { throw new NullPointerException("Container cannot be null!"); }
    con.TraverseForward(dat -> { Insert(dat); return false; });
  }

  @Override
  public VSortedChain<Data> Empty() { return new VSortedChain<>(); }

  /** Inserisce dopo l'ultimo elemento <= dat (posizione trovata con ricerca binaria). */
  @Override
  public boolean Insert(Data dat) {
    if (dat == null) return false;
    Natural pos = SearchSuccessor(dat);
    vec.InsertAt(dat, (pos == null) ? Size() : pos);
    return true;
  }

  /** Una sola ricerca binaria: se in posizione "lower bound" c'è già dat, non inserisce. */
  @Override
  public boolean InsertIfAbsent(Data dat) {
    if (dat == null) return false;
    Natural prd = SearchPredecessor(dat);
    Natural pos = (prd == null) ? Natural.ZERO : prd.Increment();
    if (IsInBound(pos) && vec.GetAt(pos).compareTo(dat) == 0) return false;
    vec.InsertAt(dat, pos);
    return true;
  }

  /** Le occorrenze sono contigue: si individua il blocco [lo, hi) e lo si elimina con un solo shift. */
  @Override
  public void RemoveOccurrences(Data dat) {
    if (dat == null) return;
    Natural prd = SearchPredecessor(dat);
    Natural suc = SearchSuccessor(dat);
    long lo = (prd == null) ? 0 : prd.ToLong() + 1;
    long hi = (suc == null) ? Size().ToLong() : suc.ToLong();
    if (lo >= hi) return;
    vec.ShiftLeft(Natural.Of(lo), Natural.Of(hi - lo));
    vec.Reduce(Natural.Of(hi - lo));
  }

}