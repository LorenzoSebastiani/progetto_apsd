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
    long idx = ExcIfOutOfBound(pos);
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
    if (IsEmpty()) {
      throw new IndexOutOfBoundsException("Sequence is empty!");
    }
    return GetAt(Natural.Of(Size().ToLong() -1));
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
      idx.Increment();
      return false;
    });
    return pos.Get();
  }
  // IsInBound
  default boolean IsInBound(Natural num) {
    return (num != null) && (num.ToLong() < Size().ToLong());
  }
  // ExcIfOutOfBound
  default long ExcIfOutOfBound(Natural num) {
    if( num == null) throw new NullPointerException("Natural number cannot be null!");
    long idx = num.ToLong();
    if(idx >= Size().ToLong()) throw new IndexOutOfBoundsException("Index out of bounds: " + idx + "...");
    return idx;
  }
  // IsEqual
  default boolean IsEqual(Sequence<?, Data> seq ) {
    if(seq == null) return false;
    if(seq == this) return true;
    if(Size().compareTo(seq.Size()) != 0) return false;
    ForwardIterator<Data> itr = seq.FIterator();
    return !TraverseForward(dat -> {
      Data oth = itr.DataNNext();
      return !((dat == null) ? (oth == null) : dat.equals(oth));
    });
  }
  // SubSequence
  T SubSequence(Natural from, Natural to);

}
