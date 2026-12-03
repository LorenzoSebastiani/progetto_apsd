package apsd.interfaces.containers.base.ordered;

import apsd.interfaces.containers.base.TraversableContainer;

/** Interface: OrderedContainer & TraversableContainer. */
public interface OrderedTraversableContainer<T extends OrderedTraversableContainer<T, Data>, Data extends Comparable<? super Data>> extends OrderedContainer<T, Data>, TraversableContainer<T, Data> {
  // Must extend OrderedContainer and TraversableContainer.
  // T must have a recursive bound.
  // Data must extend Comparable.

  /* ************************************************************************ */
  /* Specific member functions of OrderedTraversableContainer                 */
  /* ************************************************************************ */

  // Min
  @Override 
  default Data Min() {
    return FoldForward((dat, acc) -> (dat != null && (acc == null || dat.compareTo(acc) < 0)) ? dat : acc, (Data) null);
  }
  // Max
  @Override 
  default Data Max() {
    return FoldForward((dat, acc) -> (dat != null && (acc == null || dat.compareTo(acc) > 0)) ? dat : acc, (Data) null);
  }
  // Predecessor
  @Override 
  default Data Predecessor(Data dat) {
    if( dat == null) return null;
    return FoldForward((elm, acc) -> (elm != null && elm.compareTo(dat) < 0 && (acc == null || elm.compareTo(acc) > 0)) ? elm : acc, (Data) null);
  }
  // Successor
  @Override
  default Data Successor(Data dat) {
    if( dat == null) return null;
    return FoldForward((elm, acc) -> (elm != null && elm.compareTo(dat) > 0 && (acc == null || elm.compareTo(acc) < 0)) ? elm : acc, (Data) null);
  }

}
