package apsd.classes.containers.sequences.abstractbases;

import apsd.classes.utilities.Natural;
import apsd.interfaces.containers.base.TraversableContainer;
import apsd.interfaces.containers.sequences.Vector;

/** Object: Abstract (static) circular vector base implementation. */
abstract public class CircularVectorBase<T extends Vector<T, Data>, Data> extends VectorBase<T, Data> {

  /** Indice fisico dell'elemento in posizione logica 0. */
  protected long start = 0L;

  public CircularVectorBase() { super(); }

  public CircularVectorBase(Natural inisize) { super(inisize); }

  public CircularVectorBase(TraversableContainer<?, Data> con) { super(con); }

  @Override
  protected void ArrayAlloc(Natural dim) {
    super.ArrayAlloc(dim);
    start = 0L;
  }

  /** Indice fisico (nell'array) della posizione logica idx; gestisce anche indici negativi. */
  private int Phys(long idx) {
    long cap = arr.length;
    return (int) ((((start + idx) % cap) + cap) % cap);
  }

  /** Copia nell'ordine logico ("srotola" il buffer), poi start torna a 0. */
  @Override
  public void Realloc(Natural newsize) {
    if (newsize == null) { throw new NullPointerException("Natural number cannot be null!"); }
    Data[] old = arr;
    long oldstart = start;
    ArrayAlloc(newsize);
    int len = Math.min(old.length, arr.length);
    for (int idx = 0; idx < len; idx++) {
      arr[idx] = old[(int) ((oldstart + idx) % old.length)];
    }
  }

  @Override
  public Data GetAt(Natural pos) { return arr[Phys(ExcIfOutOfBound(pos))]; }

  @Override
  public void SetAt(Data dat, Natural pos) { arr[Phys(ExcIfOutOfBound(pos))] = dat; }

  /*
   * Grazie al buffer circolare si sposta sempre la parte più corta:
   * se il prefisso [0, pos) è più corto del suffisso, lo si sposta e si ruota start.
   */

  @Override
  public void ShiftLeft(Natural pos, Natural num) {
    if (pos == null || num == null) { throw new NullPointerException("Natural number cannot be null!"); }
    long size = Size().ToLong();
    long p = pos.ToLong();
    if (p >= size) return;
    long n = Math.min(num.ToLong(), size - p);
    if (n == 0) return;
    if (p < size - p - n) {
      for (long idx = p - 1; idx >= 0; idx--) { arr[Phys(idx + n)] = arr[Phys(idx)]; }
      for (long idx = 0; idx < n; idx++) { arr[Phys(idx)] = null; }
      start = Phys(n);
      for (long idx = size - n; idx < size; idx++) { arr[Phys(idx)] = null; }
    } else {
      for (long idx = p; idx < size - n; idx++) { arr[Phys(idx)] = arr[Phys(idx + n)]; }
      for (long idx = size - n; idx < size; idx++) { arr[Phys(idx)] = null; }
    }
  }

  @Override
  public void ShiftRight(Natural pos, Natural num) {
    if (pos == null || num == null) { throw new NullPointerException("Natural number cannot be null!"); }
    long size = Size().ToLong();
    long p = pos.ToLong();
    if (p >= size) return;
    long n = Math.min(num.ToLong(), size - p);
    if (n == 0) return;
    if (p < size - p - n) {
      for (long idx = 0; idx < p; idx++) { arr[Phys(idx - n)] = arr[Phys(idx)]; }
      start = Phys(-n);
      for (long idx = p; idx < p + n; idx++) { arr[Phys(idx)] = null; }
      for (long idx = size; idx < Math.min(size + n, arr.length); idx++) { arr[Phys(idx)] = null; }
    } else {
      for (long idx = size - 1; idx >= p + n; idx--) { arr[Phys(idx)] = arr[Phys(idx - n)]; }
      for (long idx = p; idx < p + n; idx++) { arr[Phys(idx)] = null; }
    }
  }

}