package apsd.interfaces.containers.sequences;

import apsd.classes.utilities.Box;
import apsd.classes.utilities.MutableNatural;
import apsd.classes.utilities.Natural;
import apsd.interfaces.containers.base.IterableContainer;
import apsd.interfaces.containers.iterators.ForwardIterator;

/** Interface: IterableContainer con supporto alla lettura e ricerca tramite posizione. */
public interface Sequence<T extends Sequence<T, Data>, Data> extends IterableContainer<T, Data> {
  // Must extend IterableContainer.
  // T must have a recursive bound.

  /* ************************************************************************ */
  /* Specific member functions of Sequence                                    */
  /* ************************************************************************ */

  // GetAt
  default Data GetAt(Natural pos) {
    long idx = ExcIfOutOFBound(pos);
    ForwardIterator<Data> itr = FIterator();
    itr.Next(idx);
    return itr.GetCurrent();
  }
  // GetFirst
  default Data GetFirst() {
    return GetAt(Natural.ZERO);
  }
  // GetLast
  default Data GetLast() {
    return GetAt(Natural.ZERO);
  }
  // Search
  default Natural Search(Data dat) {
    final MutableNatural idx = new MutableNatural();
    final Box<Natural> pos = new Box<>();
    TraverseForward(elm -> {
      if((elm == null) ? dat == null : elm.equals(dat)) {
        pos.Set(idx.ToNatural());
        return true;
      }
    });
    return pos.Get();
  }
  // IsInBound
  // ExcIfOutOfBound
  default long ExcIfOutOfBound(Natural num) {
    if( num == null) throw new NullPointerException("Natural number cannot be null!");
    long idx = num.ToLong();
    if(idx >= Size().ToLong()) throw new IndexOutOfBoundsException("Index out of bounds: " + idx + "...");
    return idx;
  }
  // IsEqual
  // SubSequence

}
