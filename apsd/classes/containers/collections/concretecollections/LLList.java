package apsd.classes.containers.collections.concretecollections;

import apsd.classes.containers.collections.concretecollections.bases.LLChainBase;
import apsd.classes.containers.collections.concretecollections.bases.LLNode;
import apsd.classes.utilities.Natural;
import apsd.interfaces.containers.base.TraversableContainer;
import apsd.interfaces.containers.collections.List;
import apsd.interfaces.containers.iterators.MutableBackwardIterator;
import apsd.interfaces.containers.iterators.MutableForwardIterator;

/** Object: Concrete list implementation on linked-list. */
public class LLList<Data> extends LLChainBase<LLList<Data>, Data> implements List<LLList<Data>, Data> {

  public LLList() { super(); }

  public LLList(TraversableContainer<?, Data> con) { super(con); }

  /** Nodo in posizione idx (idx già controllato). */
  private LLNode<Data> NodeAt(long idx) {
    LLNode<Data> node = headref.Get();
    for (; idx > 0; idx--) { node = node.GetNext().Get(); }
    return node;
  }

  @Override
  public LLList<Data> Empty() { return new LLList<>(); }

  @Override
  public MutableForwardIterator<Data> FIterator() { return new ListFIterator(); }

  @Override
  public MutableBackwardIterator<Data> BIterator() { return new ListBIterator(); }

  @Override
  public void SetAt(Data dat, Natural pos) { NodeAt(ExcIfOutOfBound(pos)).Set(dat); }

  @Override
  public void SetFirst(Data dat) {
    if (headref.IsNull()) { throw new IndexOutOfBoundsException("Sequence is empty!"); }
    headref.Get().Set(dat);
  }

  @Override
  public void SetLast(Data dat) {
    if (tailref.IsNull()) { throw new IndexOutOfBoundsException("Sequence is empty!"); }
    tailref.Get().Set(dat);
  }

  @Override
  public void InsertAt(Data dat, Natural pos) {
    if (pos == null) { throw new NullPointerException("Natural number cannot be null!"); }
    long idx = pos.ToLong();
    if (idx > size.ToLong()) { throw new IndexOutOfBoundsException("Index out of bounds: " + idx + "; Size: " + size + "!"); }
    if (idx == 0) { InsertFirst(dat); return; }
    if (idx == size.ToLong()) { InsertLast(dat); return; }
    LLNode<Data> prev = NodeAt(idx - 1);
    prev.SetNext(new LLNode<>(dat, prev.GetNext().Get()));
    size.Increment();
  }

  @Override
  public void InsertFirst(Data dat) {
    LLNode<Data> node = new LLNode<>(dat, headref.Get());
    headref.Set(node);
    if (tailref.IsNull()) tailref.Set(node);
    size.Increment();
  }

  @Override
  public void InsertLast(Data dat) {
    LLNode<Data> node = new LLNode<>(dat);
    if (tailref.IsNull()) headref.Set(node); else tailref.Get().SetNext(node);
    tailref.Set(node);
    size.Increment();
  }

}