package Builder;

public interface KitBuilder {

    void setname(String name);

    void setcategory(String category);

    void addsupply(String item, int quantity);

    void setnotes(String notes);
}
