package zapsdtest.simpletest.apsd.classes.containers.extra;

import apsd.classes.containers.collections.abstractcollections.WOrderedSet;
import apsd.classes.containers.collections.abstractcollections.WSet;
import apsd.classes.containers.collections.concretecollections.LLList;
import apsd.classes.containers.collections.concretecollections.LLSortedChain;
import apsd.classes.containers.collections.concretecollections.VList;
import apsd.classes.containers.collections.concretecollections.VSortedChain;
import apsd.classes.containers.deqs.WQueue;
import apsd.classes.containers.deqs.WStack;
import apsd.classes.containers.sequences.CircularVector;
import apsd.classes.containers.sequences.DynCircularVector;
import apsd.classes.utilities.Natural;

import org.junit.jupiter.api.*;

import static org.junit.jupiter.api.Assertions.*;

/** Test personali aggiuntivi: casi limite non coperti dal simpletest fornito. */
@DisplayName("Extra Edge Cases")
public class ExtraEdgeCasesTest {

  private static <D> String Str(apsd.interfaces.containers.base.TraversableContainer<?, D> con) {
    StringBuilder sb = new StringBuilder();
    con.TraverseForward(dat -> { sb.append(dat).append(' '); return false; });
    return sb.toString().trim();
  }

  @Test
  @DisplayName("CircularVector: shift a cavallo della fine dell'array")
  public void CircularShiftWrap() {
    CircularVector<Long> vec = new CircularVector<>(Natural.Of(5));
    for (long i = 0; i < 5; i++) vec.SetAt(i, Natural.Of(i));
    vec.ShiftLeft(Natural.ZERO, Natural.Of(2));   // 2 3 4 null null (ruota start)
    assertEquals("2 3 4 null null", Str(vec));
    vec.ShiftRight(Natural.ONE, Natural.ONE);     // 2 null 3 4 null
    assertEquals("2 null 3 4 null", Str(vec));
    vec.Realloc(Natural.Of(3));                   // srotola il buffer
    assertEquals("2 null 3", Str(vec));
  }

  @Test
  @DisplayName("DynCircularVector: deque in testa e in coda")
  public void DynCircularDeque() {
    DynCircularVector<Long> vec = new DynCircularVector<>();
    for (long i = 0; i < 10; i++) { vec.InsertFirst(-i); vec.InsertLast(i); }
    assertEquals(20, vec.Size().ToLong());
    assertEquals(-9L, vec.GetFirst());
    assertEquals(9L, vec.GetLast());
    for (int i = 0; i < 19; i++) vec.RemoveFirst();
    assertEquals(9L, vec.GetFirst());
    assertTrue(vec.Capacity().ToLong() < 20, "La capacità deve ridursi");
    assertThrows(IndexOutOfBoundsException.class, () -> vec.GetAt(Natural.ONE));
  }

  @Test
  @DisplayName("Liste: SubSequence, IsEqual fra implementazioni diverse")
  public void ListsSubSequence() {
    VList<Long> vl = new VList<>();
    for (long i = 0; i < 6; i++) vl.InsertLast(i);
    LLList<Long> ll = new LLList<>(vl);
    assertTrue(vl.IsEqual(ll));
    assertEquals("1 2 3", Str(ll.SubSequence(Natural.ONE, Natural.Of(3))));
    assertTrue(ll.SubSequence(Natural.Of(4), Natural.Of(2)).IsEmpty());
    assertTrue(ll.SubSequence(Natural.ZERO, Natural.Of(10)).IsEmpty());
    ll.SetLast(9L);
    assertFalse(vl.IsEqual(ll));
  }

  @Test
  @DisplayName("SortedChain: duplicati, predecessori e successori")
  public void SortedChainOrder() {
    for (var chn : java.util.List.of(new VSortedChain<Long>(), new LLSortedChain<Long>())) {
      for (long x : new long[] { 5, 1, 3, 3, 9, 1 }) chn.Insert(x);
      assertEquals("1 1 3 3 5 9", Str(chn));
      assertEquals(Natural.Of(2), chn.Search(3L));
      assertEquals(3L, chn.Predecessor(5L));
      assertEquals(5L, chn.Successor(3L));
      assertNull(chn.Successor(9L));
      assertFalse(chn.InsertIfAbsent(3L));
      chn.RemoveOccurrences(3L);
      assertEquals("1 1 5 9", Str(chn));
      assertEquals(1L, chn.PredecessorNRemove(5L));
      assertEquals("1 5 9", Str(chn));
    }
  }

  @Test
  @DisplayName("Set e OrderedSet: operazioni insiemistiche")
  public void SetOperations() {
    WSet<Long> a = new WSet<>(new LLList<>(), null);
    WOrderedSet<Long> b = new WOrderedSet<>();
    for (long x : new long[] { 1, 2, 3, 4 }) a.Insert(x);
    for (long x : new long[] { 3, 4, 5 }) b.Insert(x);
    a.Union(b);
    assertEquals(5, a.Size().ToLong());
    a.Intersection(b);
    assertTrue(a.IsEqual(b));
    a.Difference(b);
    assertTrue(a.IsEmpty());
    assertEquals(3L, b.Min());
    assertEquals(5L, b.MaxNRemove());
    assertTrue(b.IsEqual(new WOrderedSet<>(new LLSortedChain<>(), b)));
  }

  @Test
  @DisplayName("Stack e Queue: ordine LIFO/FIFO e casi vuoti")
  public void Deqs() {
    WStack<String> st = new WStack<>(new LLList<>());
    WQueue<String> qu = new WQueue<>();
    for (String s : new String[] { "a", "b", "c" }) { st.Push(s); qu.Enqueue(s); }
    assertEquals("c", st.TopNSwap("z"));
    assertEquals("z", st.TopNPop());
    assertEquals("a", qu.HeadNDequeue());
    st.Clear(); qu.Clear();
    assertNull(st.TopNPop());
    assertNull(qu.Head());
  }

}