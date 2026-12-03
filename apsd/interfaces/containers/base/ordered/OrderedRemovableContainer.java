package apsd.interfaces.containers.base.ordered;

import apsd.interfaces.containers.base.RemovableContainer;

// import apsd.interfaces.containers.base.RemovableContainer;

/** Interface: OrderedContainer & RemovableContainer. */
public interface OrderedRemovableContainer<T extends OrderedRemovableContainer<T, Data>, Data extends Comparable<? super Data>> extends OrderedContainer<T, Data>, RemovableContainer<T, Data> {
  // Must extend OrderedContainer and RemovableContainer.
  // T must have a recursive bound.
  // Data must extend Comparable.

  /* ************************************************************************ */
  /* Specific member functions of OrderedRemovableContainer                   */
  /* ************************************************************************ */

  // RemoveMin
  default void RemoveMin() {
    MinNRemove();
  }
  // MinNRemove
  default Data MinNRemove() {
    Data dat = Min();
    if (dat != null) Remove(dat);
    return dat;
  }
  // RemoveMax
  default void RemoveMax() {
    MaxNRemove();
  }
  // MaxNRemove
  default Data MaxNRemove() {
    Data dat = Max();
    if (dat != null) Remove(dat);
    return dat;
  }
  // RemovePredecessor
  default void RemovePredecessor(Data dat) {
    PredecessorNRemove(dat);
  }
  // PredecessorNRemove
  default Data PredecessorNRemove(Data dat) {
    Data prd = Predecessor(dat);
    if (prd != null) Remove(prd);
    return prd;
  }
  // RemoveSuccessor
  default void RemoveSuccessor(Data dat) {
    SuccessorNRemove(dat);
  }
  // SuccessorNRemove
  default Data SuccessorNRemove(Data dat) {
    Data suc = Successor(dat);
    if (suc != null) Remove(suc);
    return suc;
  }
}
