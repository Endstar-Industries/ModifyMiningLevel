package li.korewa.modifymininglevel.utils;

public abstract class Pair<A, B> {

    public abstract A key();
    public abstract B value();

    public static class IntInt extends Pair<Integer, Integer> {
        private int key;
        private int value;

        public Integer key() {
            return key;
        }

        public Integer value() {
            return value;
        }

        public int keyInt() {
            return key;
        }

        public int valueInt() {
            return value;
        }
    }

    public static class ObjectInt<A> extends Pair<A, Integer> {
        private A key;
        private int value;

        public ObjectInt(A key, int value) {
            this.key = key;
            this.value = value;
        }

        public A key() {
            return key;
        }

        public Integer value() {
            return value;
        }

        public int valueInt() {
            return value;
        }
    }

    public String toString() {
        return key().toString();
    }

}
