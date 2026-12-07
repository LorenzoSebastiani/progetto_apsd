
import apsd.classes.containers.collections.abstractcollections.WOrderedSet;
import apsd.classes.containers.collections.concretecollections.LLList;
import apsd.classes.containers.collections.concretecollections.VSortedChain;
import apsd.classes.containers.deqs.WQueue;
import apsd.classes.containers.deqs.WStack;
import apsd.classes.containers.sequences.DynCircularVector;
import apsd.classes.utilities.Natural;
import apsd.interfaces.containers.base.TraversableContainer;

public class Main {

  static void Print(String label, TraversableContainer<?, ?> con) {
    System.out.print(label + " [size " + con.Size() + "]: ");
    con.TraverseForward(dat -> { System.out.print(dat + " "); return false; });
    System.out.println();
  }

  static public void main(String[] args) {

    System.out.println("APSD Libraries 2026!");

    // Test personali

    DynCircularVector<Long> vec = new DynCircularVector<>();
    for (long i = 1; i <= 5; i++) vec.InsertLast(i);
    vec.InsertFirst(0L);
    vec.InsertAt(99L, Natural.Of(3));
    Print("DynCircularVector", vec);
    System.out.println("AtNRemove(3) = " + vec.AtNRemove(Natural.Of(3)) + ", capacity = " + vec.Capacity());

    LLList<String> lst = new LLList<>();
    lst.InsertLast("b"); lst.InsertFirst("a"); lst.InsertLast("c");
    Print("LLList", lst);
    Print("LLList (SubSequence 1..2)", lst.SubSequence(Natural.ONE, Natural.Of(2)));

    VSortedChain<Integer> chn = new VSortedChain<>();
    for (int x : new int[] { 7, 3, 9, 3, 1 }) chn.Insert(x);
    Print("VSortedChain", chn);
    System.out.println("Predecessor(7) = " + chn.Predecessor(7) + ", Successor(7) = " + chn.Successor(7));

    WOrderedSet<Integer> set = new WOrderedSet<>(chn);
    Print("WOrderedSet (da chain, senza duplicati)", set);

    WStack<Integer> stk = new WStack<>(set);
    WQueue<Integer> que = new WQueue<>(set);
    System.out.println("Stack top = " + stk.Top() + ", Queue head = " + que.Head());

  }

}