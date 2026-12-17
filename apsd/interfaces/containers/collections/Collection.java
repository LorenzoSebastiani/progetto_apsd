package apsd.interfaces.containers.collections;

import apsd.classes.utilities.Box;
import apsd.interfaces.containers.base.ClearableContainer;
import apsd.interfaces.containers.base.InsertableContainer;
import apsd.interfaces.containers.base.IterableContainer;
import apsd.interfaces.containers.base.RemovableContainer;
import apsd.interfaces.traits.Predicate;

public interface Collection<T extends Collection<T, Data>, Data> extends ClearableContainer<T>, InsertableContainer<T, Data>, RemovableContainer<T, Data>, IterableContainer<T, Data> {
  // Must extend ClearableContainer, InsertableContainer, RemovableContainer, and IterableContainer.
  // T must have a recursive bound.

  /* ************************************************************************ */
  /* Specific member functions of Collection                                  */
  /* ************************************************************************ */

  // InsertIfAbsent
  default boolean InsertIfAbsent(Data dat) {
    return !Exists(dat) && Insert(dat);
  }
  // RemoveOccurrences
  default void RemoveOccurrences(Data dat) {
    Filter(elm -> !((elm == null) ? (dat == null) : elm.equals(dat)));
  }
  // Filter
  default boolean Filter(Predicate<Data> fun) {
    if(fun == null) return false;
    final Box<Data> bad = new Box<>();
    boolean removed = false;
    while(TraverseForward(dat -> {
      if(!fun.Apply(dat)) {
        bad.Set(dat);
        return true;
      }
      return false;
    })) {
      Remove(bad.Get());
      removed = true;
    }
    return removed;
  }
  // Union
  default void Union(Collection<?, Data> col) {
    if(col == null || col == this) return; // A ∪ A = A (e si evita un ciclo infinito)
    col.TraverseForward(dat -> {
      Insert(dat);
      return false;
    });
  }
  // Difference
  default void Difference(Collection<?, Data> col) {
    if(col == null) return;
    if(col == this) { Clear(); return; } // A \ A = ∅ (rimuovere mentre si scorre salterebbe elementi)
    col.TraverseForward(dat -> {
      Remove(dat);
      return false;
    });
  }
  // Intersection
  default void Intersection(Collection<?, Data> col) {
    if (col == null || col == this) return;
    Filter(col::Exists);
  }

  /* ************************************************************************ */
  /* Override specific member functions from ClearableContainer               */
  /* ************************************************************************ */

  // Clear
  @Override 
  default void Clear () {
    Filter(dat -> false);
  }
}
