package tiendac;

import java.util.*;

public class Main {
    private static final Scanner sc = new Scanner(System.in);

    public static void main(String[] args){
        Logger log = AppLogger.getInstance();
        log.info("Iniciando Tienda CLI");

        Inventory inv = new Inventory(); inv.attach(new InventoryObserver());
        inv.addProduct(new SimpleProduct("SKU1","Mouse inalámbrico",120),5);
        inv.addProduct(new SimpleProduct("SKU2","Teclado mecánico",350),3);
        inv.addProduct(new SimpleProduct("SKU3","Audífonos Bluetooth",280),4);

        Cart cart = new Cart(); cart.attach(new CartObserver());
        CheckoutFacade fac = new CheckoutFacade(cart,inv,new DefaultPayment(),new SimpleReceipt(),new UUIDRepo());

        boolean run = true;
        while(run){
            System.out.println("\n==== TIENDA CLI ====");
            System.out.println("1) Listar productos");
            System.out.println("2) Agregar al carrito");
            System.out.println("3) Eliminar del carrito");
            System.out.println("4) Decorar producto");
            System.out.println("5) Ver carrito");
            System.out.println("6) Checkout");
            System.out.println("0) Salir");
            System.out.print("Seleccione: ");
            String op = sc.nextLine().trim();

            switch(op){
                case "1" -> inv.list().forEach(p ->
                    System.out.println(p.getSku()+" — "+p.getDescription()+
                        " — Q"+String.format(Locale.US,"%.2f",p.getCost())+
                        " — Stock:"+inv.qty(p.getSku()))
                );
                case "2" -> {
                    System.out.print("SKU: ");
                    String s = sc.nextLine().trim();
                    Product p = inv.get(s);
                    if(p!=null){ cart.add(p); log.info("Agregado: "+p.getDescription()); }
                    else System.out.println("SKU no encontrado");
                }
                case "3" -> {
                    if(cart.empty()){ System.out.println("Carrito vacío"); break; }
                    viewCart(cart);
                    System.out.print("Índice a eliminar: ");
                    try{
                        int i=Integer.parseInt(sc.nextLine())-1;
                        cart.rem(i);
                    }catch(Exception e){ System.out.println("Entrada inválida"); }
                }
                case "4" -> {
                    if(cart.empty()){ System.out.println("Carrito vacío"); break; }
                    viewCart(cart);
                    System.out.print("Ítem a decorar: ");
                    int i;
                    try { i=Integer.parseInt(sc.nextLine())-1; } catch(Exception e){ System.out.println("Entrada inválida"); break; }
                    if(i<0||i>=cart.get().size()){ System.out.println("Índice inválido"); break; }
                    Product sel = cart.get().get(i);
                    boolean deco = true;
                    while(deco){
                        System.out.println("\nDecoradores: 1) Envoltura (+Q5)  2) Garantía (+10%)  3) Descuento (%)  0) Terminar");
                        String d = sc.nextLine().trim();
                        switch(d){
                            case "1" -> sel = new GiftWrapDecorator(sel);
                            case "2" -> sel = new WarrantyDecorator(sel);
                            case "3" -> {
                                System.out.print("% descuento (0-100): ");
                                try{
                                    int pct = Integer.parseInt(sc.nextLine());
                                    sel = new DiscountDecorator(sel, pct/100.0);
                                }catch(Exception ex){ System.out.println("Valor inválido"); }
                            }
                            case "0" -> deco=false;
                            default -> System.out.println("Opción inválida");
                        }
                    }
                    if(cart.rem(i)) cart.add(sel);
                }
                case "5" -> viewCart(cart);
                case "6" -> fac.checkout();
                case "0" -> run=false;
                default -> System.out.println("Opción inválida");
            }
        }
        log.info("Aplicación finalizada");
    }

    private static void viewCart(Cart cart){
        System.out.println("\n--- Carrito ---");
        if(cart.empty()){ System.out.println("(vacío)"); return; }
        int i=1;
        for(Product p:cart.get()){
            System.out.println((i++)+") "+p.getDescription()+" — Q"+String.format(Locale.US,"%.2f",p.getCost()));
        }
        System.out.println("Total: Q"+String.format(Locale.US,"%.2f",cart.total()));
    }
}
