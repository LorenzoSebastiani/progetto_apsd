package apsd.interfaces.containers.sequences;

import apsd.classes.utilities.Natural;
import apsd.interfaces.containers.base.ResizableContainer;

public interface DynVector<T extends DynVector<T, Data>, Data> extends ResizableContainer<T>, InsertableAtSequence<T, Data>, RemovableAtSequence<T, Data>, Vector<T, Data> {
  // Must extend ResizableContainer, InsertableAtSequence, RemovableAtSequence, and Vector.
  // T must have a recursive bound.

  /* ************************************************************************ */
  /* Override specific member functions from InsertableAtSequence             */
  /* ************************************************************************ */

  // InsertAt
  @Override 
  default void InsertAt(Data dat, Natural pos) {
    if(pos == null) {
      throw new NullPointerException("Natural number cannot be null!");
    }
    long idx = pos.ToLong();
    if(idx > Size().ToLong()) {
      throw new IndexOutOfBoundsException("Index is out of bounds: " + idx + "; Size: " + Size() + "!");
    }
    Expand();
    ShiftRight(pos);
    SetAt(dat, pos);
  }

  /* ************************************************************************ */
  /* Override specific member functions from RemovableAtSequence              */
  /* ************************************************************************ */

  // AtNRemove
  @Override 
  default Data AtNRemove(Natural pos) {
    Data dat = GetAt(pos);
    ShiftLeft(pos);
    Reduce();
    return dat;
  }

  /* ************************************************************************ */
  /* Override specific member functions from Container                        */
  /* ************************************************************************ */

  // Size
  @Override 
  Natural Size();

  /* ************************************************************************ */
  /* Override specific member functions from Sequence                         */
  /* ************************************************************************ */

  // SubSequence
  @Override
  default T SubSequence(Natural from, Natural to) {
    if (from == null || to == null) { throw new NullPointerException("Natural number cannot be null!"); }
    T vec = Empty();
    if (from.compareTo(to) > 0 || !IsInBound(to)) return vec;
    long len = to.ToLong() - from.ToLong() + 1;
    vec.Expand(Natural.Of(len));
    for (long idx = 0; idx < len; idx++) {
      vec.SetAt(GetAt(Natural.Of(from.ToLong() + idx)), Natural.Of(idx));
    }
    return vec;
  }
}
