package models;

// Owned by the Admin module (Request Type Management). Replace with the teammate's class if it exists.
public class RequestType {
    private int id;
    private String name;

    public RequestType(int id, String name) {
        this.id = id;
        this.name = name;
    }

    public int getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    @Override
    public String toString() {
        return name;
    }
}