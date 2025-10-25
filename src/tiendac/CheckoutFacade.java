package tiendac;

import java.time.LocalDateTime;
import java.util.*;

interface PaymentGateway { boolean charge(double a); }
interface ReceiptGenerator { String generate(List<Product> items,double total); }
interface OrderRepository { String nextId(); }

class DefaultPayment implements PaymentGateway {
    public boolean charge(double a){
        AppLogger.getInstance().info("Cobrando Q"+String.format(Locale.US,"%.2f",a));
        return a>0;
    }
}

class SimpleReceipt implements ReceiptGenerator {
    public String generate(List<Product> items,double total){
        StringBuilder s=new StringBuilder("===== RECIBO =====\n");
        int i=1;
        for(Product p:items)
            s.append(i++).append(") ").append(p.getDescription())
             .append(" — Q").append(String.format(Locale.US,"%.2f",p.getCost())).append("\n");
        s.append("Total: Q").append(String.format(Locale.US,"%.2f",total)).append("\n")
         .append("Fecha: ").append(LocalDateTime.now()).append("\n")
         .append("==================\n");
        return s.toString();
    }
}

class UUIDRepo implements OrderRepository {
    public String nextId(){ return "ORD-"+UUID.randomUUID().toString().substring(0,8).toUpperCase(); }
}

class CheckoutFacade {
    private final Cart cart;
    private final Inventory inv;
    private final PaymentGateway pay;
    private final ReceiptGenerator rec;
    private final OrderRepository repo;

    public CheckoutFacade(Cart c,Inventory i,PaymentGateway p,ReceiptGenerator r,OrderRepository o){
        cart=c; inv=i; pay=p; rec=r; repo=o;
    }

    public void review(){
        System.out.println("\n--- Resumen del carrito ---");
        int i=1;
        for(Product p:cart.get())
            System.out.println((i++)+") "+p.getDescription()+" — Q"+String.format(Locale.US,"%.2f",p.getCost()));
        System.out.println("Total: Q"+String.format(Locale.US,"%.2f",cart.total()));
    }

    public boolean checkout(){
        review();
        if(cart.empty()){ AppLogger.getInstance().warn("Carrito vacío"); return false; }

        // Validar stock
        Map<String,Integer> need = new HashMap<>();
        for(Product p:cart.get()) need.merge(p.getSku(),1,Integer::sum);
        for(var e:need.entrySet()){
            if(inv.qty(e.getKey())<e.getValue()){
                AppLogger.getInstance().warn("Sin stock de "+e.getKey());
                return false;
            }
        }
        for(var e:need.entrySet()) inv.dec(e.getKey(), e.getValue());

        boolean ok=pay.charge(cart.total());
        if(!ok){ AppLogger.getInstance().error("Pago rechazado"); return false; }

        String id = repo.nextId();
        AppLogger.getInstance().info("Orden confirmada: "+id);
        System.out.println(rec.generate(cart.get(),cart.total()));
        cart.clear();
        AppLogger.getInstance().info("Checkout completado");
        return true;
    }
}
