package tiendac;

import java.util.*;

class Cart implements Subject {
    private final List<Product> items = new ArrayList<>();
    private final List<Observer> observers = new ArrayList<>();

    public void add(Product p){ items.add(p); notifyObservers("cart_updated", total()); }
    public boolean rem(int i){ if(i<0||i>=items.size()) return false; items.remove(i); notifyObservers("cart_updated", total()); return true; }
    public List<Product> get(){ return Collections.unmodifiableList(items); }
    public double total(){ return Math.round(items.stream().mapToDouble(Product::getCost).sum()*100)/100.0; }
    public void clear(){ items.clear(); notifyObservers("cart_updated", 0.0); }
    public boolean empty(){ return items.isEmpty(); }

    public void attach(Observer o){ observers.add(o); }
    public void detach(Observer o){ observers.remove(o); }
    public void notifyObservers(String e,Object d){ for(Observer o:observers) o.update(e,d); }
}

class CartObserver implements Observer {
    public void update(String e,Object d){
        if("cart_updated".equals(e))
            System.out.println("Total del carrito: Q"+String.format(Locale.US,"%.2f",(double)d));
    }
}
