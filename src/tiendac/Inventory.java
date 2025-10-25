package tiendac;

import java.util.*;

class Inventory implements Subject {
    private final Map<String,Integer> stock = new HashMap<>();
    private final Map<String,Product> catalog = new LinkedHashMap<>();
    private final List<Observer> observers = new ArrayList<>();

    public void addProduct(Product p, int qty){
        catalog.put(p.getSku(), p);
        stock.put(p.getSku(), qty);
    }

    public Product get(String sku){ return catalog.get(sku); }
    public Collection<Product> list(){ return catalog.values(); }
    public int qty(String s){ return stock.getOrDefault(s,0); }

    public boolean dec(String s,int q){
        int c = stock.getOrDefault(s,0);
        if(c<q) return false;
        stock.put(s,c-q);
        notifyObservers("inventory_changed", Map.of("sku", s, "qty", stock.get(s)));
        if(stock.get(s)==0) notifyObservers("inventory_zero",s);
        return true;
    }

    public void attach(Observer o){ observers.add(o); }
    public void detach(Observer o){ observers.remove(o); }
    public void notifyObservers(String e,Object d){ for(Observer o:observers) o.update(e,d); }
}

class InventoryObserver implements Observer {
    public void update(String e,Object d){
        if("inventory_zero".equals(e))
            AppLogger.getInstance().warn("Inventario agotado: "+d);
        if("inventory_changed".equals(e)){
            Map<?,?> m = (Map<?,?>) d;
            AppLogger.getInstance().info("Stock "+m.get("sku")+": "+m.get("qty"));
        }
    }
}
