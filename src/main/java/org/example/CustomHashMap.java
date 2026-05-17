package org.example;
//примечания написаны для меня.
//есть хэшмап.
//в ней 16 бакетов изначально
//в каждый бакет попадают ноды с одинаковым индексом
// но одинаковый индекс может получиться у разных ключей с разным хэешем, это называется коллизией
// при колве узлов> 75% бакетов происходит расширение х2 с пересчетом индексов, при этом из-за коллизии бакетов мб заполнено меньше 75%

public class CustomHashMap<Key, Value> {
    private static final int DEFAULT_CAPACITY =16;   // базовая у настоящей хэшмапы
    private static final float LOAD_FACTOR = 0.75f; // как у наст. хм.
    private int size=0;  // текущий размер, у настоящей х2 при заполнении 75%
    private Node<Key,Value> [] buckets;    //массив нодохранилище

    //вложенный класс нод
     static class Node<Key, Value>{
          final Key key;
          Value value;
          Node <Key,Value> next;

         Node(Key key, Value value) {
             this.key = key;
             this.value = value;
         }

     }
     // конструктор с приведением тк массив параметризованный нельзя напрямую сделать. создаем мапу с базовым размером массива бакет
    public CustomHashMap() {
        buckets = (Node<Key, Value>[]) new Node[DEFAULT_CAPACITY];
    }

    //получаем индекс
    private int getIndex(Key key) {
        int hash;
        if (key == null) {
            hash = 0;
        } else {
            hash = key.hashCode();
        }

        int index = hash % buckets.length;  // получение индекса, как я поняла, до 8 версии java примерно так было
        if (index < 0) {                    //тк хэшкод мб отрицательным, а индекс нет, нужно убрать потенциальный минус
            index = -index;
        }
        return index;
    }

    //новый индекс для ресайза
    private int getIndexForResize(Key key, int length) {
        int hash;
        if (key == null) {
            hash = 0;
        } else {
            hash = key.hashCode();
        }
        int index = hash % length;
        if (index < 0) {
            index = -index;
        }
        return index;
    }

    private void resize() {
        int newCapacity = buckets.length * 2;
        Node<Key, Value>[] newBuckets = (Node<Key, Value>[]) new Node[newCapacity];  //новый массив бакетов

        for (int i = 0; i < buckets.length; i++) {
            Node<Key, Value> current = buckets[i];
            while (current != null) {
                Node<Key, Value> nextNode = current.next;         // сохраняем ссылку на след нод
                int newIndex = getIndexForResize(current.key, newCapacity);  //новый индекс
                current.next = newBuckets[newIndex];    //прилепляем текущему узлу ссылку на следующий в корзине. если она пуста, будет налл. если нет, то на то, что было 1ым
                newBuckets[newIndex] = current;     // делаем текущий узел первым
                current = nextNode;                 //берем след узел из старой корзины(если он был)
            }
        }
        buckets = newBuckets;
    }

    //в настоящем хэшмап можно ключ нал, поэтому:
    private boolean keysEqual(Key key1, Key key2) {
        if (key1 == null) {
            return key2 == null;
        } else {
            return key1.equals(key2);
        }
    }

    public void put(Key key, Value value) {
        int index = getIndex(key);
        Node<Key, Value> firstNode = buckets[index];  // нужна будет ссылка при доб еще узлов
        Node<Key, Value> current = firstNode;
        // если такой ключ уже есть
        while (current != null) {  // пока не дошли до последнего нода, у которого некст будет налл

            if (keysEqual(key, current.key)) {
                current.value = value; // обновляем значение
                return;
            }
            current = current.next;
        }

        // если ключа нет(дошло до налл) добавляем в начало
        Node<Key, Value> newNode = new Node<>(key, value);
        newNode.next = firstNode;  //ссылка на предыдущий первый
        buckets[index] = newNode; //записали наш новый узел
        size++;

        if (size > buckets.length * LOAD_FACTOR) {  //если дошло до лимита, ресайз
            resize();
        }
    }

    public Value get(Key key) {
        int index = getIndex(key);                  // считаем индекс
        Node<Key, Value> current = buckets[index];  //получаем узлы из бакета
        while (current != null) {
            if (keysEqual(key, current.key)) {
                return current.value;
            }
            current = current.next;   //ну опять идем до последнего
        }
        return null;  //если нету значит нету
    }

    public Value remove(Key key) {
        int index = getIndex(key);
        Node<Key, Value> current = buckets[index];
        Node<Key, Value> prev = null;              // тут будет храниться ссылка на предыдущ. узел, чтобы при удалении слепить цепочку
        while (current != null) {                  //пока не дойдем до конца
            if (keysEqual(key, current.key)) {
                // удаляем узел
                if (prev == null) {               // если прев=налл, то искомый- первый. переставляем ссылку. если некст налл, то корзина станет пустой
                    buckets[index] = current.next;
                } else {
                    prev.next = current.next;    //если не первый, переставляем ссылку
                }
                size--;
                return current.value;           // возвращаем знач удаленного (как обычная мапа)
            }
            prev = current;                     //переход к след узлу при несовп ключа
            current = current.next;
        }
        return null;
    }

    // на удивление простенький))))
    public int size() { return size; }


}



