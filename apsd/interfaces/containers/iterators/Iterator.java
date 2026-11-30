package apsd.interfaces.containers.iterators;

/** Interface: Iteratore arbitrario. */
public interface Iterator<Data> {

  /* ************************************************************************ */
  /* Specific member functions of Iterator                                    */
  /* ************************************************************************ */

  // IsValid
  boolean IsValid();
  // Reset
  void Reset();
  // GetCurrent
  /** @throws IllegalStateException se l'iteratore non è valido. */
  Data GetCurrent();

}
