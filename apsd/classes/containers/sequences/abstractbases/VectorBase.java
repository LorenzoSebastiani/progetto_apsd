package apsd.classes.containers.sequences.abstractbases;

import apsd.classes.utilities.MutableNatural;
import apsd.classes.utilities.Natural;
import apsd.interfaces.containers.base.TraversableContainer;
import apsd.interfaces.containers.iterators.MutableBackwardIterator;
import apsd.interfaces.containers.iterators.MutableForwardIterator;
import apsd.interfaces.containers.sequences.Vector;

/** Object: Abstract vector base implementation. */
abstract public class VectorBase<T extends Vector<T, Data>, Data> implements Vector<T, Data> {

  protected Data[] arr = null;

  public VectorBase() { ArrayAlloc(Natural.ZERO); }

  public VectorBase(Natural inisize) {
    if (inisize == null) { throw new NullPointerException("Natural number cannot be null!"); }
    ArrayAlloc(inisize);
  }

  public VectorBase(TraversableContainer<?, Data> con) {
    if (con == null) { throw new NullPointerException("Container cannot be null!"); }
    ArrayAlloc(con.Size());
    final MutableNatural idx = new MutableNatural();
    con.TraverseForward(dat -> { SetAt(dat, idx.GetNIncrement()); return false; });
  }

  /** Alloca un nuovo array Java di dimensione dim (usato dai costruttori). */
  @SuppressWarnings("unchecked")
  protected void ArrayAlloc(Natural dim) {
    long size = dim.ToLong();
    if (size >= Integer.MAX_VALUE) { throw new ArithmeticException("Overflow: size cannot exceed Integer.MAX_VALUE!"); }
    arr = (Data[]) new Object[(int) size];
  }

  @Override
  public void Clear() { ArrayAlloc(Natural.ZERO); }

  @Override
  public Natural Capacity() { return Natural.Of(arr.length); }

  /** Iteratore per indice: Next(n) costa O(1), GetAt/SetAt delegano alla classe concreta. */
  protected class VectorFIterator implements MutableForwardIterator<Data> {

    protected long cur = 0L;

    @Override
    public boolean IsValid() { return cur < Size().ToLong(); }

    @Override
    public void Reset() { cur = 0L; }

    @Override
    public Data GetCurrent() {
      if (!IsValid()) { throw new IllegalStateException("Iterator terminated!"); }
      return GetAt(Natural.Of(cur));
    }

    @Override
    public void SetCurrent(Data dat) {
      if (!IsValid()) { throw new IllegalStateException("Iterator terminated!"); }
      SetAt(dat, Natural.Of(cur));
    }

    @Override
    public Data DataNNext() {
      Data dat = GetCurrent();
      cur++;
      return dat;
    }

    @Override
    public void Next(long num) {
      if (num > 0) cur = Math.min(cur + num, Size().ToLong());
    }

  }

  @Override
  public MutableForwardIterator<Data> FIterator() { return new VectorFIterator(); }

  protected class VectorBIterator implements MutableBackwardIterator<Data> {

    protected long cur = Size().ToLong() - 1;

    @Override
    public boolean IsValid() { return cur >= 0 && cur < Size().ToLong(); }

    @Override
    public void Reset() { cur = Size().ToLong() - 1; }

    @Override
    public Data GetCurrent() {
      if (!IsValid()) { throw new IllegalStateException("Iterator terminated!"); }
      return GetAt(Natural.Of(cur));
    }

    @Override
    public void SetCurrent(Data dat) {
      if (!IsValid()) { throw new IllegalStateException("Iterator terminated!"); }
      SetAt(dat, Natural.Of(cur));
    }

    @Override
    public Data DataNPrev() {
      Data dat = GetCurrent();
      cur--;
      return dat;
    }

    @Override
    public void Prev(long num) {
      if (num > 0) cur = Math.max(cur - num, -1L);
    }

  }

  @Override
  public MutableBackwardIterator<Data> BIterator() { return new VectorBIterator(); }

  /** Ridichiarato astratto: dipende dal layout (lineare o circolare). */
  @Override
  abstract public Data GetAt(Natural pos);

  @Override
  abstract public void SetAt(Data dat, Natural pos);

}