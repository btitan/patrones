package tiendac;

public interface Product {
    String getSku();
    String getDescription();
    double getCost();
}

class SimpleProduct implements Product {
    private final String sku, desc;
    private final double cost;

    public SimpleProduct(String s,String d,double c){
        sku=s; desc=d; cost=c;
    }

    public String getSku(){return sku;}
    public String getDescription(){return desc;}
    public double getCost(){return cost;}
}

abstract class ProductDecorator implements Product {
    protected final Product wrappee;
    protected ProductDecorator(Product p){ wrappee = p; }
    public String getSku(){ return wrappee.getSku(); }
}

class GiftWrapDecorator extends ProductDecorator {
    public GiftWrapDecorator(Product p){ super(p); }
    public String getDescription(){ return wrappee.getDescription()+" + Envoltura"; }
    public double getCost(){ return wrappee.getCost()+5.0; }
}

class WarrantyDecorator extends ProductDecorator {
    public WarrantyDecorator(Product p){ super(p); }
    public String getDescription(){ return wrappee.getDescription()+" + Garantía"; }
    public double getCost(){ return Math.round(wrappee.getCost()*1.10*100)/100.0; }
}

class DiscountDecorator extends ProductDecorator {
    private final double pct;
    public DiscountDecorator(Product p,double pct){ super(p); this.pct=Math.max(0,Math.min(1,pct)); }
    public String getDescription(){ return wrappee.getDescription()+" - Descuento "+(int)(pct*100)+"%"; }
    public double getCost(){ return Math.round(wrappee.getCost()*(1-pct)*100)/100.0; }
}
