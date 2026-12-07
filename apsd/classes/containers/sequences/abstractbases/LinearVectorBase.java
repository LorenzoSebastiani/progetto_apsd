package apsd.classes.containers.sequences.abstractbases;

import apsd.classes.utilities.Natural;
import apsd.interfaces.containers.base.TraversableContainer;
import apsd.interfaces.containers.sequences.Vector;

/** Object: Abstract (static) linear vector base implementation. */
abstract public class LinearVectorBase<T extends Vector<T, Data>, Data> extends VectorBase<T, Data> {

  public LinearVectorBase() { super(); }

  public LinearVectorBase(Natural inisize) { super(inisize); }

  public LinearVectorBase(TraversableContainer<?, Data> con) { super(con); }

  /** Nuovo array e copia dei primi min(vecchia, nuova) elementi. */
  @Override
  public void Realloc(Natural newsize) {
    if (newsize == null) { throw new NullPointerException("Natural number cannot be null!"); }
    Data[] old = arr;
    ArrayAlloc(newsize);
    int len = Math.min(old.length, arr.length);
    System.arraycopy(old, 0, arr, 0, len);
  }

  @Override
  public Data GetAt(Natural pos) { return arr[(int) ExcIfOutOfBound(pos)]; }

  @Override
  public void SetAt(Data dat, Natural pos) { arr[(int) ExcIfOutOfBound(pos)] = dat; }

}