package apsd.classes.containers.deqs;

import apsd.classes.containers.collections.concretecollections.VList;
import apsd.classes.utilities.Natural;
import apsd.interfaces.containers.base.TraversableContainer;
import apsd.interfaces.containers.collections.List;
import apsd.interfaces.containers.deqs.Queue;

/** Object: Wrapper queue implementation. */
public class WQueue<Data> implements Queue<WQueue<Data>, Data> {

  /* Si accoda in fondo (InsertLast) e si estrae dalla testa (RemoveFirst): entrambe O(1). */

  protected final List<?, Data> lst;

  public WQueue() { lst = new VList<>(); }

  public WQueue(List<?, Data> lst) {
    if (lst == null) { throw new NullPointerException("List cannot be null!"); }
    this.lst = lst;
  }

  public WQueue(TraversableContainer<?, Data> con) {
    this();
    if (con != null) con.TraverseForward(dat -> { Enqueue(dat); return false; });
  }

  public WQueue(List<?, Data> lst, TraversableContainer<?, Data> con) {
    this(lst);
    if (con != null) con.TraverseForward(dat -> { Enqueue(dat); return false; });
  }

  @Override
  public Natural Size() { return lst.Size(); }

  @Override
  public WQueue<Data> Empty() { return new WQueue<>(lst.Empty()); }

  @Override
  public void Clear() { lst.Clear(); }

  @Override
  public Data Head() { return lst.IsEmpty() ? null : lst.GetFirst(); }

  @Override
  public void Dequeue() { if (!lst.IsEmpty()) lst.RemoveFirst(); }

  @Override
  public Data HeadNDequeue() { return lst.IsEmpty() ? null : lst.FirstNRemove(); }

  @Override
  public void Enqueue(Data dat) { lst.InsertLast(dat); }

}