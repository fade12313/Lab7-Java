/*
 * Лабораторна робота №7 — Робота з колекціями в Java
 * Залікова книжка: 5601
 *   C2 = 5601 % 2 = 1  -> інтерфейс колекції: Set
 *   C3 = 5601 % 3 = 0  -> внутрішня структура: масив із початковою кількістю
 *                         елементів 15 та збільшенням кількості на 30%
 *
 * Типом елементів колекції є узагальнений клас Coffee з лабораторної роботи №6.
 * Усі класи розміщені в одному файлі. Код відповідає Java Code Conventions
 * та задокументований Javadoc-коментарями.
 */

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.Iterator;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.Objects;
import java.util.Set;

/* ============================================================================
 *            УЗАГАЛЬНЕНИЙ КЛАС ТА ЙОГО НАЩАДКИ (З ЛАБ. РОБОТИ №6)
 * ========================================================================== */

/**
 * Абстрактний (узагальнений) клас, що описує сорт кави як товар.
 *
 * <p>Містить спільні характеристики: назву сорту, чисту вагу, ціну, обсяг разом
 * з упаковкою та якість. Перевизначає {@link #equals(Object)} і
 * {@link #hashCode()}, що є обов'язковою умовою коректної роботи елемента у
 * множині (Set), яка не допускає дублікатів.
 */
abstract class Coffee {

  /** Назва сорту кави. */
  private final String sort;

  /** Чиста вага кави в кілограмах. */
  private final double weightKg;

  /** Ціна одиниці товару в гривнях. */
  private final double price;

  /** Обсяг товару разом з упаковкою в літрах. */
  private final double volumeLiters;

  /** Якість кави за шкалою від 0 до 100. */
  private final int quality;

  /**
   * Створює об'єкт кави з перевіркою коректності параметрів.
   *
   * @param sort назва сорту; не може бути порожньою
   * @param weightKg чиста вага в кг; має бути додатною
   * @param price ціна в грн; не може бути від'ємною
   * @param volumeLiters обсяг з упаковкою в л; має бути додатним
   * @param quality якість у діапазоні [0; 100]
   * @throws IllegalArgumentException якщо будь-який параметр некоректний
   */
  protected Coffee(
      String sort, double weightKg, double price, double volumeLiters, int quality) {
    if (sort == null || sort.isBlank()) {
      throw new IllegalArgumentException("Назва сорту не може бути порожньою.");
    }
    if (weightKg <= 0) {
      throw new IllegalArgumentException("Вага має бути додатною: " + weightKg);
    }
    if (price < 0) {
      throw new IllegalArgumentException("Ціна не може бути від'ємною: " + price);
    }
    if (volumeLiters <= 0) {
      throw new IllegalArgumentException("Обсяг має бути додатним: " + volumeLiters);
    }
    if (quality < 0 || quality > 100) {
      throw new IllegalArgumentException("Якість має бути в діапазоні [0; 100]: " + quality);
    }
    this.sort = sort;
    this.weightKg = weightKg;
    this.price = price;
    this.volumeLiters = volumeLiters;
    this.quality = quality;
  }

  /**
   * Повертає опис фізичного стану кави. Поліморфний метод.
   *
   * @return текстовий опис фізичного стану
   */
  public abstract String getPhysicalState();

  /**
   * @return співвідношення ціни до ваги (грн/кг)
   */
  public double getPriceToWeightRatio() {
    return price / weightKg;
  }

  public String getSort() {
    return sort;
  }

  public double getWeightKg() {
    return weightKg;
  }

  public double getPrice() {
    return price;
  }

  public double getVolumeLiters() {
    return volumeLiters;
  }

  public int getQuality() {
    return quality;
  }

  /**
   * Два товари вважаються рівними, якщо збігаються всі їхні характеристики,
   * включно з фізичним станом. Використовується множиною для уникнення
   * дублікатів.
   *
   * @param o об'єкт для порівняння
   * @return {@code true}, якщо об'єкти рівні
   */
  @Override
  public boolean equals(Object o) {
    if (this == o) {
      return true;
    }
    if (!(o instanceof Coffee)) {
      return false;
    }
    Coffee other = (Coffee) o;
    return Double.compare(weightKg, other.weightKg) == 0
        && Double.compare(price, other.price) == 0
        && Double.compare(volumeLiters, other.volumeLiters) == 0
        && quality == other.quality
        && sort.equals(other.sort)
        && getPhysicalState().equals(other.getPhysicalState());
  }

  /**
   * @return хеш-код, узгоджений з {@link #equals(Object)}
   */
  @Override
  public int hashCode() {
    return Objects.hash(sort, weightKg, price, volumeLiters, quality, getPhysicalState());
  }

  /**
   * @return відформатований опис кави
   */
  @Override
  public String toString() {
    return String.format(
        "%-22s | %-26s | %5.2f кг | %7.2f грн | %5.2f л | якість %3d | %7.2f грн/кг",
        sort, getPhysicalState(), weightKg, price, volumeLiters, quality,
        getPriceToWeightRatio());
  }
}

/** Кава у зернах. */
class BeanCoffee extends Coffee {
  private final String roastLevel;

  public BeanCoffee(
      String sort, double weightKg, double price, double volumeLiters, int quality,
      String roastLevel) {
    super(sort, weightKg, price, volumeLiters, quality);
    this.roastLevel = (roastLevel == null) ? "невідоме" : roastLevel;
  }

  @Override
  public String getPhysicalState() {
    return "зерно (обсмаж.: " + roastLevel + ")";
  }
}

/** Мелена кава. */
class GroundCoffee extends Coffee {
  private final String grindSize;

  public GroundCoffee(
      String sort, double weightKg, double price, double volumeLiters, int quality,
      String grindSize) {
    super(sort, weightKg, price, volumeLiters, quality);
    this.grindSize = (grindSize == null) ? "середній" : grindSize;
  }

  @Override
  public String getPhysicalState() {
    return "мелена (помел: " + grindSize + ")";
  }
}

/** Розчинна кава в банках. */
class InstantJarCoffee extends Coffee {
  private final String jarMaterial;

  public InstantJarCoffee(
      String sort, double weightKg, double price, double volumeLiters, int quality,
      String jarMaterial) {
    super(sort, weightKg, price, volumeLiters, quality);
    this.jarMaterial = (jarMaterial == null) ? "скло" : jarMaterial;
  }

  @Override
  public String getPhysicalState() {
    return "розчинна в банці (" + jarMaterial + ")";
  }
}

/** Розчинна кава в пакетиках. */
class InstantPacketCoffee extends Coffee {
  private final int sachetCount;

  public InstantPacketCoffee(
      String sort, double weightKg, double price, double volumeLiters, int quality,
      int sachetCount) {
    super(sort, weightKg, price, volumeLiters, quality);
    if (sachetCount <= 0) {
      throw new IllegalArgumentException("Кількість пакетиків має бути додатною.");
    }
    this.sachetCount = sachetCount;
  }

  @Override
  public String getPhysicalState() {
    return "розчинна в пакетиках (" + sachetCount + " шт.)";
  }
}

/* ============================================================================
 *                  ВЛАСНА КОЛЕКЦІЯ: МНОЖИНА НА ОСНОВІ МАСИВУ
 * ========================================================================== */

/**
 * Типізована множина {@code ArraySet<E>}, реалізована на основі масиву.
 *
 * <p>Реалізує інтерфейс {@link java.util.Set} (варіант C2 = 1) та зберігає
 * елементи у внутрішньому масиві з початковою ємністю 15, що збільшується на
 * 30% при заповненні (варіант C3 = 0). Як і будь-яка множина, не допускає
 * дублікатів: рівність елементів визначається методом {@link Object#equals}.
 * Значення {@code null} не дозволяються.
 *
 * @param <E> тип елементів множини
 */
class ArraySet<E> implements Set<E> {

  /** Початкова ємність внутрішнього масиву. */
  private static final int INITIAL_CAPACITY = 15;

  /** Коефіцієнт збільшення ємності (на 30%). */
  private static final double GROWTH_FACTOR = 0.30;

  /** Внутрішній масив для зберігання елементів. */
  private Object[] elements;

  /** Поточна кількість елементів у множині. */
  private int size;

  /**
   * Конструктор №1: створює порожню множину з початковою ємністю 15.
   */
  public ArraySet() {
    this.elements = new Object[INITIAL_CAPACITY];
    this.size = 0;
  }

  /**
   * Конструктор №2: створює множину з одним елементом узагальненого типу.
   *
   * @param element початковий елемент; не може бути {@code null}
   * @throws NullPointerException якщо елемент дорівнює {@code null}
   */
  public ArraySet(E element) {
    this();
    add(element);
  }

  /**
   * Конструктор №3: створює множину з елементів стандартної колекції.
   * Дублікати при цьому автоматично відкидаються.
   *
   * @param collection вихідна колекція; не може бути {@code null}
   * @throws NullPointerException якщо колекція або її елемент дорівнює {@code null}
   */
  public ArraySet(Collection<? extends E> collection) {
    this();
    Objects.requireNonNull(collection, "Колекція не може бути null.");
    addAll(collection);
  }

  /**
   * Гарантує наявність місця щонайменше для одного нового елемента,
   * збільшуючи масив на 30% за потреби.
   */
  private void ensureCapacity() {
    if (size == elements.length) {
      int growth = Math.max(1, (int) Math.ceil(elements.length * GROWTH_FACTOR));
      elements = Arrays.copyOf(elements, elements.length + growth);
    }
  }

  /**
   * Повертає поточну ємність внутрішнього масиву (для демонстрації зростання).
   *
   * @return розмір внутрішнього масиву
   */
  public int capacity() {
    return elements.length;
  }

  /**
   * Знаходить індекс елемента або -1, якщо його немає.
   *
   * @param o шуканий об'єкт
   * @return індекс елемента або -1
   */
  private int indexOf(Object o) {
    if (o == null) {
      return -1;
    }
    for (int i = 0; i < size; i++) {
      if (o.equals(elements[i])) {
        return i;
      }
    }
    return -1;
  }

  /**
   * Видаляє елемент за індексом зі зсувом наступних елементів уліво.
   *
   * @param index індекс елемента, що видаляється
   */
  private void removeAt(int index) {
    int shift = size - index - 1;
    if (shift > 0) {
      System.arraycopy(elements, index + 1, elements, index, shift);
    }
    elements[--size] = null;
  }

  @Override
  public int size() {
    return size;
  }

  @Override
  public boolean isEmpty() {
    return size == 0;
  }

  @Override
  public boolean contains(Object o) {
    return indexOf(o) >= 0;
  }

  /**
   * Додає елемент, якщо він ще відсутній у множині.
   *
   * @param e елемент; не може бути {@code null}
   * @return {@code true}, якщо множину було змінено
   * @throws NullPointerException якщо елемент дорівнює {@code null}
   */
  @Override
  public boolean add(E e) {
    Objects.requireNonNull(e, "Множина не допускає елементів null.");
    if (contains(e)) {
      return false;
    }
    ensureCapacity();
    elements[size++] = e;
    return true;
  }

  @Override
  public boolean remove(Object o) {
    int index = indexOf(o);
    if (index < 0) {
      return false;
    }
    removeAt(index);
    return true;
  }

  @Override
  public boolean containsAll(Collection<?> c) {
    Objects.requireNonNull(c);
    for (Object o : c) {
      if (!contains(o)) {
        return false;
      }
    }
    return true;
  }

  @Override
  public boolean addAll(Collection<? extends E> c) {
    Objects.requireNonNull(c);
    boolean changed = false;
    for (E e : c) {
      if (add(e)) {
        changed = true;
      }
    }
    return changed;
  }

  @Override
  public boolean retainAll(Collection<?> c) {
    Objects.requireNonNull(c);
    boolean changed = false;
    for (int i = size - 1; i >= 0; i--) {
      if (!c.contains(elements[i])) {
        removeAt(i);
        changed = true;
      }
    }
    return changed;
  }

  @Override
  public boolean removeAll(Collection<?> c) {
    Objects.requireNonNull(c);
    boolean changed = false;
    for (int i = size - 1; i >= 0; i--) {
      if (c.contains(elements[i])) {
        removeAt(i);
        changed = true;
      }
    }
    return changed;
  }

  @Override
  public void clear() {
    for (int i = 0; i < size; i++) {
      elements[i] = null;
    }
    size = 0;
  }

  @Override
  public Iterator<E> iterator() {
    return new ArraySetIterator();
  }

  @Override
  public Object[] toArray() {
    return Arrays.copyOf(elements, size);
  }

  @Override
  @SuppressWarnings("unchecked")
  public <T> T[] toArray(T[] a) {
    Objects.requireNonNull(a);
    if (a.length < size) {
      return (T[]) Arrays.copyOf(elements, size, a.getClass());
    }
    System.arraycopy(elements, 0, a, 0, size);
    if (a.length > size) {
      a[size] = null;
    }
    return a;
  }

  /**
   * Дві множини рівні, якщо мають однаковий розмір і містять однакові елементи.
   *
   * @param o об'єкт для порівняння
   * @return {@code true}, якщо множини рівні
   */
  @Override
  public boolean equals(Object o) {
    if (this == o) {
      return true;
    }
    if (!(o instanceof Set)) {
      return false;
    }
    Set<?> other = (Set<?>) o;
    return other.size() == size && containsAll(other);
  }

  /**
   * @return сума хеш-кодів елементів (відповідно до контракту {@link Set})
   */
  @Override
  public int hashCode() {
    int h = 0;
    for (int i = 0; i < size; i++) {
      h += elements[i].hashCode();
    }
    return h;
  }

  @Override
  public String toString() {
    StringBuilder sb = new StringBuilder("ArraySet[").append(size).append(" елем.]");
    return sb.toString();
  }

  /**
   * Ітератор по елементах множини з підтримкою операції видалення.
   */
  private final class ArraySetIterator implements Iterator<E> {

    /** Індекс наступного елемента. */
    private int cursor = 0;

    /** Індекс останнього повернутого елемента (-1, якщо немає). */
    private int lastReturned = -1;

    @Override
    public boolean hasNext() {
      return cursor < size;
    }

    @Override
    @SuppressWarnings("unchecked")
    public E next() {
      if (cursor >= size) {
        throw new NoSuchElementException("Елементів більше немає.");
      }
      lastReturned = cursor;
      return (E) elements[cursor++];
    }

    @Override
    public void remove() {
      if (lastReturned < 0) {
        throw new IllegalStateException("Спершу слід викликати next().");
      }
      removeAt(lastReturned);
      cursor = lastReturned;
      lastReturned = -1;
    }
  }
}

/* ============================================================================
 *                          ВИКОНАВЧИЙ КЛАС
 * ========================================================================== */

/**
 * Виконавчий клас лабораторної роботи №7.
 *
 * <p>Усі початкові дані задаються у методі {@link #execute()}, який демонструє
 * три конструктори власної колекції {@link ArraySet} та роботу всіх методів
 * інтерфейсу {@link Set}.
 */
public class Lab7 {

  /** Закритий конструктор: клас використовується лише як точка входу. */
  private Lab7() {}

  /** Виводить заголовок розділу. */
  private static void section(String title) {
    System.out.println("\n--- " + title + " ---");
  }

  /** Виводить усі елементи множини. */
  private static void printSet(Set<Coffee> set) {
    if (set.isEmpty()) {
      System.out.println("  (порожня)");
      return;
    }
    int i = 1;
    for (Coffee c : set) {
      System.out.printf("  %2d. %s%n", i++, c);
    }
  }

  /**
   * Виконує основну логіку лабораторної роботи відповідно до варіанта
   * (C2 = 1 -> Set, C3 = 0 -> масив, поч. 15, +30%).
   */
  public static void execute() {
    System.out.println("=== Лабораторна робота №7. Колекція ArraySet<Coffee> ===");
    System.out.println("(C2 = 1 -> Set; C3 = 0 -> масив, початкова ємність 15, +30%)");

    // Початкові дані.
    Coffee arabica = new BeanCoffee("Arabica Brazil", 1.0, 420.0, 2.5, 92, "середнє");
    Coffee robusta = new GroundCoffee("Robusta Vietnam", 0.5, 180.0, 1.2, 70, "тонкий");
    Coffee gold = new InstantJarCoffee("Gold Premium", 0.2, 260.0, 0.9, 85, "скло");
    Coffee mix = new InstantPacketCoffee("3-in-1 Mix", 0.4, 95.0, 1.0, 55, 20);
    Coffee ethiopia = new BeanCoffee("Ethiopia", 1.0, 650.0, 2.5, 98, "світле");

    // 1. Конструктор №1 — порожня множина.
    section("Конструктор №1: порожня множина");
    ArraySet<Coffee> set1 = new ArraySet<>();
    set1.add(arabica);
    set1.add(robusta);
    set1.add(gold);
    System.out.println("Після додавання 3 елементів:");
    printSet(set1);
    boolean addedAgain = set1.add(arabica); // дублікат
    System.out.println("Повторне додавання Arabica повернуло: " + addedAgain
        + " (дублікати заборонені), розмір = " + set1.size());

    // 2. Конструктор №2 — з одним об'єктом узагальненого класу.
    section("Конструктор №2: множина з одного об'єкта");
    ArraySet<Coffee> set2 = new ArraySet<>(ethiopia);
    printSet(set2);

    // 3. Конструктор №3 — зі стандартної колекції.
    section("Конструктор №3: множина зі стандартної колекції (List)");
    List<Coffee> source = new ArrayList<>();
    source.add(arabica);
    source.add(robusta);
    source.add(mix);
    source.add(arabica); // дублікат у джерелі — буде відкинутий
    ArraySet<Coffee> set3 = new ArraySet<>(source);
    System.out.println("Джерело містило " + source.size()
        + " елементи (з дублікатом), у множині: " + set3.size());
    printSet(set3);

    // 4. Демонстрація методів інтерфейсу Set.
    section("Методи інтерфейсу Set");
    System.out.println("set1.contains(gold) = " + set1.contains(gold));
    System.out.println("set1.remove(gold)   = " + set1.remove(gold));
    System.out.println("set1.contains(gold) = " + set1.contains(gold));
    System.out.println("set1 після видалення:");
    printSet(set1);

    System.out.println("set1.containsAll(set3) = " + set1.containsAll(set3));
    set1.addAll(set3);
    System.out.println("Після set1.addAll(set3), розмір = " + set1.size() + ":");
    printSet(set1);

    ArraySet<Coffee> retainTarget = new ArraySet<>();
    retainTarget.add(arabica);
    retainTarget.add(mix);
    set1.retainAll(retainTarget);
    System.out.println("Після set1.retainAll({Arabica, Mix}):");
    printSet(set1);

    // 5. Ітератор та видалення під час ітерації.
    section("Ітератор: видалення меленої кави під час обходу");
    ArraySet<Coffee> set4 = new ArraySet<>(List.of(arabica, robusta, gold, mix));
    Iterator<Coffee> it = set4.iterator();
    while (it.hasNext()) {
      Coffee c = it.next();
      if (c.getPhysicalState().startsWith("мелена")) {
        it.remove();
      }
    }
    printSet(set4);

    // 6. Демонстрація зростання внутрішнього масиву на 30%.
    section("Зростання внутрішнього масиву (поч. 15, +30%)");
    ArraySet<Coffee> big = new ArraySet<>();
    System.out.println("Початкова ємність: " + big.capacity());
    for (int i = 1; i <= 20; i++) {
      big.add(new BeanCoffee("Sort-" + i, 1.0, 100.0 + i, 2.0, 50 + (i % 50), "середнє"));
      if (i == 15 || i == 16 || i == 20) {
        System.out.printf("  розмір = %2d, ємність = %2d%n", big.size(), big.capacity());
      }
    }

    // 7. toArray та обробка винятків.
    section("toArray() та обробка винятків");
    Object[] arr = set4.toArray();
    System.out.println("toArray().length = " + arr.length);
    try {
      set4.add(null);
    } catch (NullPointerException e) {
      System.out.println("Перехоплено виняток при add(null): " + e.getMessage());
    }

    System.out.println("\n=== Роботу програми завершено успішно ===");
  }

  /**
   * Точка входу. Загортає виклик {@link #execute()} у блок обробки винятків.
   *
   * @param args аргументи командного рядка (не використовуються)
   */
  public static void main(String[] args) {
    try {
      execute();
    } catch (Exception e) {
      System.err.println("Помилка: " + e.getMessage());
      e.printStackTrace();
    }
  }
}
