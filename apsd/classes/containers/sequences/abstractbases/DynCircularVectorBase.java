package apsd.classes.containers.sequences.abstractbases;

import apsd.classes.utilities.Natural;
import apsd.interfaces.containers.base.TraversableContainer;
import apsd.interfaces.containers.sequences.DynVector;

/** Object: Abstract dynamic circular vector base implementation. */
abstract public class DynCircularVectorBase<T extends DynVector<T, Data>, Data> extends CircularVectorBase<T, Data> implements DynVector<T, Data> {

  protected long size = 0L;

  public DynCircularVectorBase() { super(); }

  public DynCircularVectorBase(Natural inicapacity) { super(inicapacity); }

  public DynCircularVectorBase(TraversableContainer<?, Data> con) {
    super(con);
    size = arr.length; // l'inizializzatore azzera size dopo super(...)
  }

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
    for (long idx = size - n; idx < size; idx++) { SetAt(null, Natural.Of(idx)); }
    size -= n;
    Shrink();
  }

}