package apsd.interfaces.containers.sequences;

import apsd.classes.utilities.Natural;
import apsd.interfaces.containers.base.ReallocableContainer;


public interface Vector<T extends Vector<T, Data>, Data> extends ReallocableContainer<T>, MutableSequence<T, Data> {
  // Must extend ReallocableContainer and MutableSequence.
  // T must have a recursive bound.

  /* ************************************************************************ */
  /* Specific member functions of Vector                                      */
  /* ************************************************************************ */

  // ShiftLeft
  default void ShiftLeft(Natural srt, Natural end, Natural num) {
    if(srt == null || end == null || num == null) {
      throw new NullPointerException("Natural number cannot be null!");
    }
    long s = srt.ToLong();
    long e = Math.min(end.ToLong(), Size().ToLong());
    if(s >= e) return;
    long n = Math.min(num.ToLong(), e - s);
    for (long idx= s; idx < e -n; idx ++) {
      SetAt(GetAt(Natural.Of(idx +n)), Natural.Of(idx));
    }
    for(long idx = e -n; idx< e; idx++) {
      SetAt(null, Natural.Of(idx));
    }
  }

  default void ShiftLeft(Natural pos, Natural num) {
    ShiftLeft(pos, Size(), num);
  }

  default void ShiftLeft(Natural pos) {
    ShiftLeft(pos, Natural.ONE);
  }
  // ShiftFirstLeft
  default void ShiftFirstLeft() {
    ShiftLeft(Natural.ZERO);
  }
  // ShiftLastLeft
  default void ShiftLastLeft() {
    if(!IsEmpty()) {
      ShiftLeft(Natural.Of(Size().ToLong() - 1));
    }
  }
  // ShiftRight
  default void ShiftRight(Natural srt, Natural end, Natural num) {
    if(srt == null || end == null || num == null) {
      throw new NullPointerException("Natural number cannot be null!");
    }
    long s = srt.ToLong();
    long e = Math.min(end.ToLong(), Size().ToLong());
    if(s >= e) return;
    long n = Math.min(num.ToLong(), e - s);
    for(long idx = e -1; idx >= s + n; idx--) {
      SetAt(GetAt(Natural.Of(idx -n)), Natural.Of(idx));
    }
    for(long idx = s; idx < s + n; idx++) {
      SetAt(null, Natural.Of(idx));
    }
  }

  default void ShiftRight(Natural pos, Natural num) {
    ShiftRight(pos, Size(), num);
  }

  default void ShiftRight(Natural pos) {
    ShiftRight(pos, Natural.ONE);
  }
  // ShiftFirstRight
  default void ShiftFirstRight() {
    ShiftRight(Natural.ZERO);
  }
  // ShiftLastRight
  default void ShiftLastRight() {
    if(!IsEmpty()) {
      ShiftRight(Natural.Of(Size().ToLong() - 1));
    }
  }

  /* ************************************************************************ */
  /* Override specific member functions from Container                        */
  /* ************************************************************************ */

  // Size
  @Override 
  default Natural Size() {
    return ReallocableContainer.super.Size();
  }

  /* ************************************************************************ */
  /* Override specific member functions from Sequence                         */
  /* ************************************************************************ */

  // SubSequence
  @Override 
  default T SubSequence(Natural from, Natural to) {
    if(from == null || to == null) {
      throw new NullPointerException("Natural number cannot be null!");
    }
    T vec = Empty();
    if(from.compareTo(to) > 0 || !IsInBound(to)) return vec;
    long len = to.ToLong() - from.ToLong() + 1;
    vec.Realloc(Natural.Of(len));
    for(long idx = 0; idx < len; idx++) {
      vec.SetAt(GetAt(Natural.Of(from.ToLong() + idx)), Natural.Of(idx));
    }
    return vec;
  }

}
