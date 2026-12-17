package Builder;

public class KitSummaryBuilder implements KitBuilder {//da bas string el kit feha eh

    private String name = "";
    private String category = "";
    private String items = "";
    private String notes = "";

    public void setname(String name) {
        this.name = name;
    }

    public void setcategory(String category) {
        this.category = category;
    }

    public void addsupply(String item, int quantity) {
        if (!items.isEmpty()) {
            items = items + ", ";
        }
        items = items + quantity + " x " + item;
    }

    public void setnotes(String notes) {
        this.notes = notes;
    }

    public String build() {
        return name + " (" + category + "): " + items + " | notes: " + notes;
    }
}
