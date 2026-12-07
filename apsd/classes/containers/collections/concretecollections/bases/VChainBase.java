package apsd.classes.containers.collections.concretecollections.bases;

import apsd.classes.containers.sequences.DynCircularVector;
import apsd.classes.utilities.Natural;
import apsd.interfaces.containers.base.TraversableContainer;
import apsd.interfaces.containers.collections.Chain;
import apsd.interfaces.containers.iterators.BackwardIterator;
import apsd.interfaces.containers.iterators.ForwardIterator;
import apsd.interfaces.containers.sequences.DynVector;
import apsd.interfaces.traits.Predicate;

/** Object: Abstract list base implementation on (dynamic circular) vector. */
abstract public class VChainBase<T extends Chain<T, Data>, Data> implements Chain<T, Data> {

  /** Vettore circolare: inserimenti e rimozioni in testa e in coda in O(1) ammortizzato. */
  protected DynVector<?, Data> vec = new DynCircularVector<>();

  public VChainBase() {}

  public VChainBase(TraversableContainer<?, Data> con) { vec = new DynCircularVector<>(con); }

  @Override
  public Natural Size() { return vec.Size(); }

  @Override
  public void Clear() { vec.Clear(); }

  @Override
  public ForwardIterator<Data> FIterator() { return vec.FIterator(); }

  @Override
  public BackwardIterator<Data> BIterator() { return vec.BIterator(); }

  @Override
  public Data GetAt(Natural pos) { return vec.GetAt(pos); }

  @Override
  public T SubSequence(Natural from, Natural to) {
    if (from == null || to == null) { throw new NullPointerException("Natural number cannot be null!"); }
    T chn = Empty();
    if (from.compareTo(to) > 0 || !IsInBound(to)) return chn;
    for (long idx = from.ToLong(); idx <= to.ToLong(); idx++) { chn.Insert(vec.GetAt(Natural.Of(idx))); }
    return chn;
  }

  @Override
  public Data AtNRemove(Natural pos) { return vec.AtNRemove(pos); }

  /** Compattazione in loco in O(n): si ricopiano in avanti i dati da tenere, poi si accorcia la coda. */
  @Override
  public boolean Filter(Predicate<Data> fun) {
    if (fun == null) return false;
    long size = vec.Size().ToLong();
    long wrt = 0;
    for (long rd = 0; rd < size; rd++) {
      Data dat = vec.GetAt(Natural.Of(rd));
      if (fun.Apply(dat)) {
        if (wrt != rd) vec.SetAt(dat, Natural.Of(wrt));
        wrt++;
      }
    }
    if (wrt == size) return false;
    vec.Reduce(Natural.Of(size - wrt));
    return true;
  }

}