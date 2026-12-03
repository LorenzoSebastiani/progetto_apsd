package apsd.interfaces.containers.sequences.ordered;

import apsd.classes.utilities.Natural;
import apsd.interfaces.containers.base.ordered.OrderedIterableContainer;
import apsd.interfaces.containers.sequences.Sequence;

// import apsd.classes.utilities.Natural;
// import apsd.interfaces.containers.base.ordered.OrderedIterableContainer;
// import apsd.interfaces.containers.iterators.ForwardIterator;
// import apsd.interfaces.containers.sequences.Sequence;

/** Interface: Sequence & OrderedIterableContainer. */
public interface OrderedSequence<T extends OrderedSequence<T, Data>, Data extends Comparable<? super Data>> extends Sequence<T, Data>, OrderedIterableContainer<T, Data> {
  // Must extend Sequence and OrderedIterableContainer.
  // T must have a recursive bound.
  // Data must extend Comparable.

  /* ************************************************************************ */
  /* Specific member functions of OrderedSequence                             */
  /* ************************************************************************ */

  // SearchPredecessor
  default Natural SearchPredecessor(Data dat) {
    Data prd = Predecessor(dat);
    return (prd == null) ? null : Search(prd);
  }


  // SearchSuccessor
  default Natural SearchSuccessor(Data dat) {
    Data suc = Successor(dat);
    return (suc == null) ? null : Search(suc);
  }

}
