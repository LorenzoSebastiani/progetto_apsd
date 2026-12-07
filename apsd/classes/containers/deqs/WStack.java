package apsd.classes.containers.deqs;

import apsd.classes.containers.collections.concretecollections.VList;
import apsd.classes.utilities.Natural;
import apsd.interfaces.containers.base.TraversableContainer;
import apsd.interfaces.containers.collections.List;
import apsd.interfaces.containers.deqs.Stack;

/** Object: Wrapper stack implementation. */
public class WStack<Data> implements Stack<WStack<Data>, Data> {

  /*
   * La cima dello stack è la TESTA della lista: InsertFirst/RemoveFirst/GetFirst
   * sono O(1) sia sulla lista concatenata sia sul vettore circolare.
   */

  protected final List<?, Data> lst;

  public WStack() { lst = new VList<>(); }

  public WStack(List<?, Data> lst) {
    if (lst == null) { throw new NullPointerException("List cannot be null!"); }
    this.lst = lst;
  }

  public WStack(TraversableContainer<?, Data> con) {
    this();
    if (con != null) con.TraverseForward(dat -> { Push(dat); return false; });
  }

  public WStack(List<?, Data> lst, TraversableContainer<?, Data> con) {
    this(lst);
    if (con != null) con.TraverseForward(dat -> { Push(dat); return false; });
  }

  @Override
  public Natural Size() { return lst.Size(); }

  @Override
  public WStack<Data> Empty() { return new WStack<>(lst.Empty()); }

  @Override
  public void Clear() { lst.Clear(); }

  @Override
  public Data Top() { return lst.IsEmpty() ? null : lst.GetFirst(); }

  @Override
  public void Pop() { if (!lst.IsEmpty()) lst.RemoveFirst(); }

  @Override
  public Data TopNPop() { return lst.IsEmpty() ? null : lst.FirstNRemove(); }

  @Override
  public void SwapTop(Data dat) {
    if (lst.IsEmpty()) Push(dat); else lst.SetFirst(dat);
  }

  @Override
  public Data TopNSwap(Data dat) {
    if (lst.IsEmpty()) { Push(dat); return null; }
    return lst.GetNSetFirst(dat);
  }

  @Override
  public void Push(Data dat) { lst.InsertFirst(dat); }

}