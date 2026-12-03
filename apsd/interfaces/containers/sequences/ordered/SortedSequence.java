package apsd.interfaces.containers.sequences.ordered;

import apsd.classes.utilities.Natural;
import apsd.interfaces.containers.base.ordered.SortedIterableContainer;

// import apsd.classes.utilities.Natural;
// import apsd.interfaces.containers.base.ordered.SortedIterableContainer;

/** Interface: OrderedSequence & SortedIterableContainer. */
public interface SortedSequence<T extends SortedSequence<T, Data>, Data extends Comparable<? super Data>> extends OrderedSequence<T, Data>, SortedIterableContainer<T, Data> {
  // Must extend OrderedSequence and SortedIterableContainer.
  // T must have a recursive bound.
  // Data must extend Comparable.

  /* ************************************************************************ */
  /* Override specific member functions from MembershipContainer              */
  /* ************************************************************************ */

  // Exists
  @Override 
  default boolean Exists(Data dat) {
    return Search(dat) != null;
  }

  /* ************************************************************************ */
  /* Override specific member functions from OrderedContainer                 */
  /* ************************************************************************ */

  // Min
  @Override 
  default Data Min() {
    return IsEmpty() ? null : GetFirst();
  }
  // Max
  @Override 
  default Data Max() {
    return IsEmpty() ? null : GetLast();
  }
  // Predecessor
  @Override 
  default Data Predecessor(Data dat) {
    Natural pos = SearchPredecessor(dat);
    return (pos == null) ? null : GetAt(pos);
  }
  // Successor
  @Override 
  default Data Successor(Data dat) {
    Natural pos = SearchSuccessor(dat);
    return (pos == null) ? null : GetAt(pos);
  }

  /* ************************************************************************ */
  /* Override specific member functions from Sequence                         */
  /* ************************************************************************ */

  // Search
  @Override 
  default Natural Search(Data dat) {
    if (dat == null) return null;
    Natural prd = SearchPredecessor(dat);
    Natural pos = (prd == null) ? Natural.ZERO : prd.Increment();
    return (IsInBound(pos) && GetAt(pos).compareTo(dat) == 0) ? pos : null;
  }

  /* ************************************************************************ */
  /* Override specific member functions from OrderedSequence                  */
  /* ************************************************************************ */

  // SearchPredecessor
  @Override 
  default Natural SearchPredecessor(Data dat) {
    if( dat == null) return null;
    long lo = 0, hi = Size().ToLong();
    while(lo < hi) {
      long mid = lo + (hi - lo) / 2;
      if(GetAt(Natural.Of(mid)).compareTo(dat) < 0) lo = mid + 1; else hi = mid;
    }
    return (lo == 0) ? null : Natural.Of(lo - 1);
  }
  // SearchSuccessor
  @Override 
  default Natural SearchSuccessor(Data dat) {
    if (dat == null) return null;
    long size = Size().ToLong();
    long lo = 0, hi = size;
    while(lo < hi) {
      long mid = lo + (hi - lo) / 2;
      if(GetAt(Natural.Of(mid)).compareTo(dat) <= 0) lo = mid + 1; else hi = mid;
    }
    return (lo == size) ? null : Natural.Of(lo);
  }
}
