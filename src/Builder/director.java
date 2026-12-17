package Builder;

public class director {

    public static void foodkit(KitBuilder b) {
        b.setname("Food Kit");
        b.setcategory("food");
        b.addsupply("Rice", 2);
        b.addsupply("Canned Beans", 4);
        b.addsupply("Water Bottle", 6);
        b.addsupply("Pasta", 2);
        b.setnotes("feeds a family of four for three days");
    }

    public static void hygienekit(KitBuilder b) {
        b.setname("Hygiene Kit");
        b.setcategory("hygiene");
        b.addsupply("Soap", 2);
        b.addsupply("Toothpaste", 1);
        b.addsupply("Sanitary Pads", 2);
        b.setnotes("basic personal care for one person");
    }

    public static void shelterkit(KitBuilder b) {
        b.setname("Shelter Kit");
        b.setcategory("shelter");
        b.addsupply("Blanket", 2);
        b.addsupply("Tarp", 1);
        b.addsupply("Sleeping Mat", 1);
        b.addsupply("Flashlight", 1);
        b.setnotes("emergency sleeping set for two people");
    }
}
