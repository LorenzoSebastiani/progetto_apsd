package apsd.classes.containers.collections.abstractcollections.bases;

import apsd.classes.utilities.Natural;
import apsd.interfaces.containers.base.TraversableContainer;
import apsd.interfaces.containers.collections.Chain;
import apsd.interfaces.containers.collections.Collection;
import apsd.interfaces.containers.collections.Set;
import apsd.interfaces.containers.iterators.BackwardIterator;
import apsd.interfaces.containers.iterators.ForwardIterator;
import apsd.interfaces.traits.Predicate;

/** Object: Abstract wrapper set base implementation via chain. */
abstract public class WSetBase<T extends Set<T, Data>, Data, Chn extends Chain<?, Data>> implements Set<T, Data> {

  protected Chn chn;

  public WSetBase() { ChainAlloc(); }

  public WSetBase(TraversableContainer<?, Data> con) {
    ChainAlloc();
    AllInserted(con);
  }

  public WSetBase(Chn chn, TraversableContainer<?, Data> con) {
    if (chn == null) { throw new NullPointerException("Chain cannot be null!"); }
    this.chn = chn;
    AllInserted(con);
  }

  /** Crea la catena concreta vuota e la assegna a chn (usato dai costruttori). */
  abstract protected void ChainAlloc();

  @Override
  public Natural Size() { return chn.Size(); }

  @Override
  public void Clear() { chn.Clear(); }

  /** Niente duplicati: l'insieme inserisce solo se il dato è assente. */
  @Override
  public boolean Insert(Data dat) { return chn.InsertIfAbsent(dat); }

  @Override
  public boolean Remove(Data dat) { return chn.Remove(dat); }

  /* Iteratori non mutabili: modificare un dato potrebbe creare duplicati. */

  @Override
  public ForwardIterator<Data> FIterator() { return chn.FIterator(); }

  @Override
  public BackwardIterator<Data> BIterator() { return chn.BIterator(); }

  @Override
  public boolean Filter(Predicate<Data> fun) { return chn.Filter(fun); }

  @Override
  public void Intersection(Collection<?, Data> col) {
    if (col == null || col == this) return;
    chn.Filter(col::Exists);
  }

}