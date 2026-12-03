package apsd.interfaces.containers.collections.ordered;

import apsd.classes.utilities.Natural;
import apsd.interfaces.containers.iterators.ForwardIterator;
import apsd.interfaces.containers.sequences.ordered.SortedRemovableAtSequence;

public interface SortedChain<T extends SortedChain<T, Data>, Data extends Comparable<? super Data>> extends OrderedChain<T, Data>, SortedRemovableAtSequence<T, Data> {

  /**
   * Intersezione per fusione (merge) in O(n + m): entrambe le catene sono ordinate,
   * quindi basta far avanzare un iteratore sull'altra catena mentre si filtra questa.
   */
  default void Intersection(SortedChain<?, Data> chn) {
    if (chn == null || chn == this) return;
    final ForwardIterator<Data> itr = chn.FIterator();
    Filter(dat -> {
      while (itr.IsValid() && itr.GetCurrent().compareTo(dat) < 0) itr.Next();
      if (itr.IsValid() && itr.GetCurrent().compareTo(dat) == 0) { itr.Next(); return true; }
      return false;
    });
  }

  /** Conflitto Chain / SortedSequence: si sceglie la ricerca binaria. */
  @Override
  default Natural Search(Data dat) { return SortedRemovableAtSequence.super.Search(dat); }

}