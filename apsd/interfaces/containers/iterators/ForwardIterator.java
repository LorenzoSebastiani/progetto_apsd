package apsd.interfaces.containers.iterators;

import apsd.classes.utilities.Natural;
import apsd.interfaces.traits.Predicate;

/** Interface: Iteratore in avanti. */
public interface ForwardIterator<Data> extends Iterator<Data> {
  // Must extend Iterator.

  /* ************************************************************************ */
  /* Specific member functions of ForwardIterator                             */
  /* ************************************************************************ */

  // Next
  default void Next() {
    DataNNext();
  }

  default void Next(Natural num) {
    Next(num.ToLong());
  }

  default void Next(long num) {
    for (; num > 0; num--) {
      Next();
    }
  }
  // DataNNext
  Data DataNNext();
  // ForEachForward
  default boolean ForEachForward(Predicate<Data> fun) {
    if(fun != null) {
      while(IsValid()) {
        if(fun.Apply(DataNNext())) return true;
      }
    }

    return false;
  }

}
