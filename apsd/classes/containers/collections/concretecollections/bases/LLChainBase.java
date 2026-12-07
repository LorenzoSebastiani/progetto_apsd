package apsd.classes.containers.collections.concretecollections.bases;

import apsd.classes.containers.sequences.Vector;
import apsd.classes.utilities.Box;
import apsd.classes.utilities.MutableNatural;
import apsd.classes.utilities.Natural;
import apsd.interfaces.containers.base.TraversableContainer;
import apsd.interfaces.containers.collections.Chain;
import apsd.interfaces.containers.iterators.BackwardIterator;
import apsd.interfaces.containers.iterators.ForwardIterator;
import apsd.interfaces.containers.iterators.MutableBackwardIterator;
import apsd.interfaces.containers.iterators.MutableForwardIterator;
import apsd.interfaces.traits.Predicate;

/** Object: Abstract chain base implementation on linked-list. */
abstract public class LLChainBase<T extends Chain<T, Data>, Data> implements Chain<T, Data> {

  protected final MutableNatural size = new MutableNatural();
  protected final Box<LLNode<Data>> headref = new Box<>();
  protected final Box<LLNode<Data>> tailref = new Box<>();

  public LLChainBase() {}

  /** Copia in coda i dati di con, nello stesso ordine. */
  public LLChainBase(TraversableContainer<?, Data> con) {
    if (con == null) { throw new NullPointerException("Container cannot be null!"); }
    con.TraverseForward(dat -> {
      LLNode<Data> node = new LLNode<>(dat);
      if (tailref.IsNull()) headref.Set(node); else tailref.Get().SetNext(node);
      tailref.Set(node);
      size.Increment();
      return false;
    });
  }

  /** Stacca il nodo che segue prev (o la testa se prev è null), aggiornando coda e size. */
  private LLNode<Data> UnlinkAfter(LLNode<Data> prev) {
    Box<LLNode<Data>> ref = (prev == null) ? headref : prev.GetNext();
    LLNode<Data> node = ref.Get();
    ref.Set(node.GetNext().Get());
    if (tailref.Get() == node) tailref.Set(prev);
    size.Decrement();
    return node;
  }

  /** Iteratore sui riferimenti ai nodi: GetCurrent() restituisce il Box che punta al nodo corrente. */
  protected class ListFRefIterator implements MutableForwardIterator<Box<LLNode<Data>>> {

    protected Box<LLNode<Data>> cur = headref;

    public ListFRefIterator() {}

    @Override
    public boolean IsValid() { return !cur.IsNull(); }

    @Override
    public void Reset() { cur = headref; }

    @Override
    public Box<LLNode<Data>> GetCurrent() {
      if (!IsValid()) { throw new IllegalStateException("Iterator terminated!"); }
      return cur;
    }

    /** Fa puntare il riferimento corrente al nodo contenuto in ref (uso interno). */
    @Override
    public void SetCurrent(Box<LLNode<Data>> ref) {
      if (!IsValid()) { throw new IllegalStateException("Iterator terminated!"); }
      cur.Set(ref.Get());
    }

    @Override
    public Box<LLNode<Data>> DataNNext() {
      Box<LLNode<Data>> ref = GetCurrent();
      cur = cur.Get().GetNext();
      return ref;
    }

  }

  protected MutableForwardIterator<Box<LLNode<Data>>> FRefIterator() { return new ListFRefIterator(); }

  /** Lista singolarmente concatenata: per tornare indietro si memorizzano prima i riferimenti in un vettore. */
  protected class ListBRefIterator implements MutableBackwardIterator<Box<LLNode<Data>>> {

    protected final Vector<Box<LLNode<Data>>> refs = new Vector<>(size.ToNatural());
    protected long cur;

    public ListBRefIterator() {
      long idx = 0;
      for (Box<LLNode<Data>> ref = headref; !ref.IsNull(); ref = ref.Get().GetNext()) {
        refs.SetAt(ref, Natural.Of(idx++));
      }
      cur = idx - 1;
    }

    @Override
    public boolean IsValid() { return cur >= 0 && cur < refs.Size().ToLong(); }

    @Override
    public void Reset() { cur = refs.Size().ToLong() - 1; }

    @Override
    public Box<LLNode<Data>> GetCurrent() {
      if (!IsValid()) { throw new IllegalStateException("Iterator terminated!"); }
      return refs.GetAt(Natural.Of(cur));
    }

    @Override
    public void SetCurrent(Box<LLNode<Data>> ref) { GetCurrent().Set(ref.Get()); }

    @Override
    public Box<LLNode<Data>> DataNPrev() {
      Box<LLNode<Data>> ref = GetCurrent();
      cur--;
      return ref;
    }

    @Override
    public void Prev(long num) {
      if (num > 0) cur = Math.max(cur - num, -1L);
    }

  }

  protected MutableBackwardIterator<Box<LLNode<Data>>> BRefIterator() { return new ListBRefIterator(); }

  @Override
  public Natural Size() { return size.ToNatural(); }

  @Override
  public void Clear() {
    headref.Set(null);
    tailref.Set(null);
    size.Zero();
  }

  /** Una sola passata (Search + AtNRemove ne farebbero due). */
  @Override
  public boolean Remove(Data dat) {
    LLNode<Data> prev = null;
    for (LLNode<Data> node = headref.Get(); node != null; prev = node, node = node.GetNext().Get()) {
      Data elm = node.Get();
      if ((elm == null) ? (dat == null) : elm.equals(dat)) {
        UnlinkAfter(prev);
        return true;
      }
    }
    return false;
  }

  /** Iteratore sui dati costruito sopra quello sui riferimenti. */
  protected class ListFIterator implements MutableForwardIterator<Data> {

    protected final MutableForwardIterator<Box<LLNode<Data>>> itr = FRefIterator();

    public ListFIterator() {}

    @Override
    public boolean IsValid() { return itr.IsValid(); }

    @Override
    public void Reset() { itr.Reset(); }

    @Override
    public Data GetCurrent() { return itr.GetCurrent().Get().Get(); }

    @Override
    public void SetCurrent(Data dat) { itr.GetCurrent().Get().Set(dat); }

    @Override
    public Data DataNNext() { return itr.DataNNext().Get().Get(); }

  }

  @Override
  public ForwardIterator<Data> FIterator() { return new ListFIterator(); }

  protected class ListBIterator implements MutableBackwardIterator<Data> {

    protected final MutableBackwardIterator<Box<LLNode<Data>>> itr = BRefIterator();

    public ListBIterator() {}

    @Override
    public boolean IsValid() { return itr.IsValid(); }

    @Override
    public void Reset() { itr.Reset(); }

    @Override
    public Data GetCurrent() { return itr.GetCurrent().Get().Get(); }

    @Override
    public void SetCurrent(Data dat) { itr.GetCurrent().Get().Set(dat); }

    @Override
    public Data DataNPrev() { return itr.DataNPrev().Get().Get(); }

    @Override
    public void Prev(long num) { itr.Prev(num); }

  }

  @Override
  public BackwardIterator<Data> BIterator() { return new ListBIterator(); }

  @Override
  public Data GetFirst() {
    if (headref.IsNull()) { throw new IndexOutOfBoundsException("Sequence is empty!"); }
    return headref.Get().Get();
  }

  @Override
  public Data GetLast() {
    if (tailref.IsNull()) { throw new IndexOutOfBoundsException("Sequence is empty!"); }
    return tailref.Get().Get();
  }

  @Override
  public T SubSequence(Natural from, Natural to) {
    if (from == null || to == null) { throw new NullPointerException("Natural number cannot be null!"); }
    T chn = Empty();
    if (from.compareTo(to) > 0 || !IsInBound(to)) return chn;
    ForwardIterator<Data> itr = FIterator();
    itr.Next(from);
    for (long idx = from.ToLong(); idx <= to.ToLong(); idx++) { chn.Insert(itr.DataNNext()); }
    return chn;
  }

  @Override
  public Data AtNRemove(Natural pos) {
    long idx = ExcIfOutOfBound(pos);
    LLNode<Data> prev = null;
    if (idx > 0) {
      prev = headref.Get();
      for (long cnt = 1; cnt < idx; cnt++) { prev = prev.GetNext().Get(); }
    }
    return UnlinkAfter(prev).Get();
  }

  @Override
  public Data FirstNRemove() {
    if (headref.IsNull()) { throw new IndexOutOfBoundsException("Sequence is empty!"); }
    return UnlinkAfter(null).Get();
  }

  @Override
  public Data LastNRemove() {
    if (tailref.IsNull()) { throw new IndexOutOfBoundsException("Sequence is empty!"); }
    return AtNRemove(Natural.Of(size.ToLong() - 1));
  }

  /** Una sola passata, scollegando i nodi da scartare. */
  @Override
  public boolean Filter(Predicate<Data> fun) {
    if (fun == null) return false;
    boolean removed = false;
    LLNode<Data> prev = null;
    LLNode<Data> node = headref.Get();
    while (node != null) {
      LLNode<Data> next = node.GetNext().Get();
      if (fun.Apply(node.Get())) {
        prev = node;
      } else {
        UnlinkAfter(prev);
        removed = true;
      }
      node = next;
    }
    return removed;
  }

}