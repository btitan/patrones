package tiendac;

public interface Observer {
    void update(String event, Object data);
}

public interface Subject {
    void attach(Observer o);
    void detach(Observer o);
    void notifyObservers(String e, Object d);
}
