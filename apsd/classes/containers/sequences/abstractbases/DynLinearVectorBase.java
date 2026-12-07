package apsd.classes.containers.sequences.abstractbases;

import apsd.classes.utilities.Natural;
import apsd.interfaces.containers.base.TraversableContainer;
import apsd.interfaces.containers.sequences.DynVector;

/** Object: Abstract dynamic linear vector base implementation. */
abstract public class DynLinearVectorBase<T extends DynVector<T, Data>, Data> extends LinearVectorBase<T, Data> implements DynVector<T, Data> {

  /** Numero di elementi effettivi (la capacità è arr.length). */
  protected long size = 0L;

  public DynLinearVectorBase() { super(); }

  /** Vettore vuoto con capacità iniziale inicapacity. */
  public DynLinearVectorBase(Natural inicapacity) { super(inicapacity); }

  public DynLinearVectorBase(TraversableContainer<?, Data> con) {
    super(con);
    // L'inizializzatore "size = 0L" viene eseguito DOPO super(...): va ripristinato.
    size = arr.length;
  }

  /** Alloca dim celle e le rende tutte valide (serve al costruttore da container). */
  @Override
  protected void ArrayAlloc(Natural dim) {
    super.ArrayAlloc(dim);
    size = dim.ToLong();
  }

  @Override
  public Natural Size() { return Natural.Of(size); }

  @Override
  public void Clear() {
    super.Clear();
    size = 0L;
  }

  @Override
  public void Realloc(Natural newsize) {
    long oldsize = size;
    super.Realloc(newsize);
    size = Math.min(oldsize, arr.length);
  }

  @Override
  public void Expand(Natural num) {
    if (num == null) { throw new NullPointerException("Natural number cannot be null!"); }
    long n = num.ToLong();
    if (size + n >= arr.length) Grow(num);
    size += n;
  }

  @Override
  public void Reduce(Natural num) {
    if (num == null) { throw new NullPointerException("Natural number cannot be null!"); }
    long n = num.ToLong();
    if (n > size) { throw new IllegalArgumentException("Cannot reduce by " + n + ": size is " + size + "!"); }
    for (long idx = size - n; idx < size; idx++) { arr[(int) idx] = null; }
    size -= n;
    Shrink();
  }

}