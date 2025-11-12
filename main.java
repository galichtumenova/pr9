import java.util.ArrayList;
import java.util.List;

class RoomBookingSystem {
    public boolean bookRoom(String guestName, String roomType) {
        System.out.println("[RoomBooking] Номер типа '" + roomType + "' забронирован для " + guestName + ".");
        return true;
    }
    public void cancelBooking(String guestName) {
        System.out.println("[RoomBooking] Бронирование для " + guestName + " отменено.");
    }
}

class RestaurantSystem {
    public boolean bookTable(String guestName, int tableSize) {
        System.out.println("[Restaurant] Столик на " + tableSize + " человек забронирован для " + guestName + ".");
        return true;
    }
    public void orderFood(String guestName, String... dishes) {
        System.out.print("[Restaurant] Заказ еды для " + guestName + ": ");
        for (String d : dishes) System.out.print(d + " ");
        System.out.println();
    }
    public void callTaxi(String guestName) {
        System.out.println("[Restaurant] Такси вызвано для " + guestName + ".");
    }
}

class EventManagementSystem {
    public boolean bookEventHall(String eventName, int participants) {
        System.out.println("[EventManagement] Зал забронирован для '" + eventName + "' (" + participants + " чел.)");
        return true;
    }
    public void orderEquipment(String eventName, String... equipment) {
        System.out.print("[EventManagement] Оборудование для '" + eventName + "': ");
        for (String e : equipment) System.out.print(e + " ");
        System.out.println();
    }
}

class CleaningService {
    public void scheduleCleaning(String roomNumber) {
        System.out.println("[Cleaning] Уборка запланирована для номера " + roomNumber + ".");
    }
    public void requestImmediateCleaning(String roomNumber) {
        System.out.println("[Cleaning] Срочная уборка выполнена в номере " + roomNumber + ".");
    }
}

class HotelFacade {
    private RoomBookingSystem room = new RoomBookingSystem();
    private RestaurantSystem rest = new RestaurantSystem();
    private EventManagementSystem event = new EventManagementSystem();
    private CleaningService clean = new CleaningService();

    public void bookRoomWithServices(String guest, String type, String roomNum, String... dishes) {
        if (room.bookRoom(guest, type)) {
            rest.orderFood(guest, dishes);
            clean.scheduleCleaning(roomNum);
        }
    }
    public void organizeEvent(String eventName, int people, String type, String... eq) {
        event.bookEventHall(eventName, people);
        event.orderEquipment(eventName, eq);
        room.bookRoom("Гости " + eventName, type);
    }
    public void bookRestaurantAndTaxi(String guest, int size) {
        if (rest.bookTable(guest, size)) rest.callTaxi(guest);
    }
    public void cancelRoomBooking(String guest) {
        room.cancelBooking(guest);
    }
    public void requestCleaning(String roomNum) {
        clean.requestImmediateCleaning(roomNum);
    }
}

abstract class OrganizationComponent {
    protected String name;
    public OrganizationComponent(String name) { this.name = name; }
    public void add(OrganizationComponent c) {}
    public void remove(OrganizationComponent c) {}
    public abstract void display(String indent);
    public abstract double getBudget();
    public abstract int getEmployeeCount();
}

class Employee extends OrganizationComponent {
    private String position;
    private double salary;
    public Employee(String name, String position, double salary) {
        super(name); this.position = position; this.salary = salary;
    }
    @Override public void display(String indent) {
        System.out.println(indent + "- " + name + " (" + position + "), зарплата " + salary);
    }
    @Override public double getBudget() { return salary; }
    @Override public int getEmployeeCount() { return 1; }
}

class Department extends OrganizationComponent {
    private List<OrganizationComponent> list = new ArrayList<>();
    public Department(String name) { super(name); }
    @Override public void add(OrganizationComponent c) { list.add(c); }
    @Override public void display(String indent) {
        System.out.println(indent + "[Отдел: " + name + "]");
        for (OrganizationComponent c : list) c.display(indent + "  ");
    }
    @Override public double getBudget() {
        double s = 0; for (OrganizationComponent c : list) s += c.getBudget(); return s;
    }
    @Override public int getEmployeeCount() {
        int n = 0; for (OrganizationComponent c : list) n += c.getEmployeeCount(); return n;
    }
}

public class Main {
    public static void main(String[] args) {
        HotelFacade hotel = new HotelFacade();
        System.out.println("\nФАСАД "); 
        hotel.bookRoomWithServices("Алия", "Люкс", "301", "Паста", "Салат");
        hotel.organizeEvent("IT Конференция", 50, "Стандарт", "Проектор", "Микрофон");
        hotel.bookRestaurantAndTaxi("Галия", 4);
        hotel.cancelRoomBooking("Алия");
        hotel.requestCleaning("301");

        System.out.println("\nКОМПОНОВЩИК ");
        Department head = new Department("Главный офис");
        Department it = new Department("IT");
        Department hr = new Department("HR");
        it.add(new Employee("Алия", "Разработчик", 350000));
        it.add(new Employee("Галия", "Тестировщик", 300000));
        hr.add(new Employee("Роман", "HR менеджер", 250000));
        head.add(it);
        head.add(hr);
        head.display("");
        System.out.println("Бюджет: " + head.getBudget());
        System.out.println("Сотрудников: " + head.getEmployeeCount());
    }
}
