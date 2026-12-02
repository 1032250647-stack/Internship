
import java.io.Serializable;
import java.util.Collection;
import java.util.HashMap;
public class Repository<T> implements Serializable{
    private HashMap<Integer, T> data = new HashMap<>();
    public void add(int id, T item) {
        if (data.containsKey(id)) {
            System.out.println("ID already exists!");
            return;
        }
        data.put(id, item);
        System.out.println("Record added successfully.");
    }
    public T find(int id) {
        return data.get(id);
    }
    public void remove(int id) {
        data.remove(id);
    }
    public Collection<T> getAll() {
        return data.values();
    }
}

