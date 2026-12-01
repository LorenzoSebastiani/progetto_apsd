package apsd.interfaces.containers.collections;

import apsd.interfaces.containers.base.TraversableContainer;

// import apsd.interfaces.containers.base.TraversableContainer;

public interface Set<T extends Set<T, Data>, Data> extends Collection<T, Data> {
  // Must extend Collection.
  // T must have a recursive bound.

  /* ************************************************************************ */
  /* Specific member functions of Set                                         */
  /* ************************************************************************ */

  // IsEqual
  default boolean IsEqual(Set<?, Data> set) {
    if(set == null) return false;
    if(set == this) return true;
    if(Size().compareTo(set.Size()) != 0) return false;
    return !set.TraverseForward(dat -> !Exists(dat));
  }

  /* ************************************************************************ */
  /* Override specific member functions from TraversableContainer             */
  /* ************************************************************************ */

  // IsEqual
  @Override
  default boolean IsEqual(TraversableContainer<?, Data> con) {
    if (con == null) return false;
    if (con == this) return true;
    if (Size().compareTo(con.Size()) != 0) return false;
    return !con.TraverseForward(dat -> !Exists(dat)) && !TraverseForward(dat -> !con.Exists(dat));
  }

  /* ************************************************************************ */
  /* Override specific member functions from Collection                       */
  /* ************************************************************************ */

  // Intersection
  @Override 
  default void Intersection(Collection<?, Data> col) {
    if (col == null || col == this) return;
    if(col.IsEmpty()) {
      Clear();
      return;
    }
    Filter(col::Exists);
  }
}
