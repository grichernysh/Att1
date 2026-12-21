public class MyBidiMapTest {

    private static int passed = 0;
    private static int failed = 0;

    public static void main(String[] args) {
        testEmpty();
        testPutGetBothDirections();
        testUpdateExistingKeyRemovesOldBackward();
        testPutExistingValueRemovesOldForward();
        testRemoveByKey();
        testRemoveByValue();
        testSizeAndClear();
        testOrdering();
        testContains();

        System.out.println("\n==============================");
        System.out.println("Пройдено: " + passed + ", провалено: " + failed);
        if (failed > 0) System.exit(1);
    }

    static void testEmpty() {
        MyBidiMap<Integer, String> m = new MyBidiMap<>();
        check("empty: size==0", m.size() == 0);
        check("empty: isEmpty", m.isEmpty());
        check("empty: get==null", m.get(1) == null);
        check("empty: getKey==null", m.getKey("one") == null);
        check("empty: containsKey==false", !m.containsKey(1));
        check("empty: containsValue==false", !m.containsValue("one"));
    }

    static void testPutGetBothDirections() {
        MyBidiMap<Integer, String> m = new MyBidiMap<>();
        m.put(1, "one");
        m.put(2, "two");
        m.put(3, "three");
        check("get(1)==one", "one".equals(m.get(1)));
        check("getKey(one)==1", Integer.valueOf(1).equals(m.getKey("one")));
        check("get(2)==two", "two".equals(m.get(2)));
        check("getKey(two)==2", Integer.valueOf(2).equals(m.getKey("two")));
        check("size==3", m.size() == 3);
    }

    static void testUpdateExistingKeyRemovesOldBackward() {
        MyBidiMap<Integer, String> m = new MyBidiMap<>();
        m.put(1, "one");
        m.put(1, "ONE");
        check("update key: size==1", m.size() == 1);
        check("update key: get(1)==ONE", "ONE".equals(m.get(1)));
        check("update key: old value gone", m.getKey("one") == null);
        check("update key: new value present", Integer.valueOf(1).equals(m.getKey("ONE")));
    }

    static void testPutExistingValueRemovesOldForward() {
        MyBidiMap<Integer, String> m = new MyBidiMap<>();
        m.put(1, "one");
        m.put(2, "one");   // значение "one" уже занято
        check("value collision: size==1", m.size() == 1);
        check("value collision: key 1 gone", !m.containsKey(1));
        check("value collision: key 2 -> one", "one".equals(m.get(2)));
        check("value collision: getKey(one)==2", Integer.valueOf(2).equals(m.getKey("one")));
    }

    static void testRemoveByKey() {
        MyBidiMap<Integer, String> m = new MyBidiMap<>();
        m.put(1, "one");
        m.put(2, "two");
        String removed = m.remove(1);
        check("remove by key: returned one", "one".equals(removed));
        check("remove by key: size==1", m.size() == 1);
        check("remove by key: get(1)==null", m.get(1) == null);
        check("remove by key: getKey(one)==null", m.getKey("one") == null);
        check("remove by key: two still present", "two".equals(m.get(2)));
    }

    static void testRemoveByValue() {
        MyBidiMap<Integer, String> m = new MyBidiMap<>();
        m.put(1, "one");
        m.put(2, "two");
        Integer removed = m.removeValue("two");
        check("remove by value: returned 2", Integer.valueOf(2).equals(removed));
        check("remove by value: size==1", m.size() == 1);
        check("remove by value: get(2)==null", m.get(2) == null);
        check("remove by value: one still present", "one".equals(m.get(1)));
    }

    static void testSizeAndClear() {
        MyBidiMap<Integer, String> m = new MyBidiMap<>();
        m.put(1, "one");
        m.put(2, "two");
        m.clear();
        check("clear: size==0", m.size() == 0);
        check("clear: isEmpty", m.isEmpty());
        check("clear: get(1)==null", m.get(1) == null);
        check("clear: getKey(one)==null", m.getKey("one") == null);
    }

    static void testOrdering() {
        MyBidiMap<Integer, String> m = new MyBidiMap<>();
        m.put(3, "three");
        m.put(1, "one");
        m.put(2, "two");
        check("keys sorted", "[1, 2, 3]".equals(m.keySet().toString()));
        check("values sorted by value", "[one, three, two]".equals(m.valueSet().toString()));
        check("firstKey==1", Integer.valueOf(1).equals(m.firstKey()));
        check("lastKey==3", Integer.valueOf(3).equals(m.lastKey()));
    }

    static void testContains() {
        MyBidiMap<Integer, String> m = new MyBidiMap<>();
        m.put(1, "one");
        check("containsKey(1)", m.containsKey(1));
        check("containsKey(2)==false", !m.containsKey(2));
        check("containsValue(one)", m.containsValue("one"));
        check("containsValue(two)==false", !m.containsValue("two"));
    }

    static void check(String name, boolean condition) {
        if (condition) {
            passed++;
            System.out.println("[OK]   " + name);
        } else {
            failed++;
            System.out.println("[FAIL] " + name);
        }
    }
    static void testPutIfAbsent() {
        MyTreeMap<Integer, String> m = new MyTreeMap<>();
        m.putIfAbsent(1, "one");
        m.putIfAbsent(1, "ONE");
        check("putIfAbsent: first wins", "one".equals(m.get(1)));
        check("putIfAbsent: size==1", m.size() == 1);
    }

    static void testGetOrDefault() {
        MyTreeMap<Integer, String> m = new MyTreeMap<>();
        m.put(1, "one");
        check("getOrDefault existing", "one".equals(m.getOrDefault(1, "x")));
        check("getOrDefault missing", "x".equals(m.getOrDefault(2, "x")));
    }

    static void testReplace() {
        MyTreeMap<Integer, String> m = new MyTreeMap<>();
        m.put(1, "one");
        check("replace existing returns old", "one".equals(m.replace(1, "ONE")));
        check("replace existing new value", "ONE".equals(m.get(1)));
        check("replace missing returns null", m.replace(2, "two") == null);
        check("replace missing does not insert", m.size() == 1);
    }

    static void testReplaceConditional() {
        MyTreeMap<Integer, String> m = new MyTreeMap<>();
        m.put(1, "one");
        check("conditional replace true", m.replace(1, "one", "ONE"));
        check("conditional replace false", !m.replace(1, "wrong", "X"));
        check("conditional replace value", "ONE".equals(m.get(1)));
    }

    static void testLowerHigher() {
        MyTreeMap<Integer, String> m = new MyTreeMap<>();
        m.put(2, "two");
        m.put(5, "five");
        m.put(8, "eight");
        check("lowerKey(5)==2", Integer.valueOf(2).equals(m.lowerKey(5)));
        check("lowerKey(2)==null", m.lowerKey(2) == null);
        check("higherKey(5)==8", Integer.valueOf(8).equals(m.higherKey(5)));
        check("higherKey(8)==null", m.higherKey(8) == null);
    }

    static void testSubMap() {
        MyTreeMap<Integer, String> m = new MyTreeMap<>();
        for (int i = 1; i <= 5; i++) m.put(i, "v" + i);
        check("subMap[2,4)", "[2=v2, 3=v3]".equals(m.subMap(2, 4).toString()));
        check("headMap(3)", "[1=v1, 2=v2]".equals(m.headMap(3).toString()));
        check("tailMap(4)", "[4=v4, 5=v5]".equals(m.tailMap(4).toString()));
    }

    static void testIterable() {
        MyTreeMap<Integer, String> m = new MyTreeMap<>();
        m.put(1, "one");
        m.put(2, "two");
        StringBuilder sb = new StringBuilder();
        for (MyTreeMap.Entry<Integer, String> e : m) sb.append(e).append(";");
        check("iterable", "1=one;2=two;".equals(sb.toString()));
    }

    static void testEntryEqualsHashCode() {
        MyTreeMap.Entry<Integer, String> e1 = new MyTreeMap.Entry<>(1, "one");
        MyTreeMap.Entry<Integer, String> e2 = new MyTreeMap.Entry<>(1, "one");
        check("entry equals", e1.equals(e2));
        check("entry hashCode", e1.hashCode() == e2.hashCode());
    }
}