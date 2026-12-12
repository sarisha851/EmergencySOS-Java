package org.example;

public class Contact {

    private int contactId;
    private String name;
    private String phone;
    private String relationship;

    public Contact(int contactId, String name,
                   String phone, String relationship) {
        this.contactId = contactId;
        this.name = name;
        this.phone = phone;
        this.relationship = relationship;
    }

    public Contact(String name, String phone, String relationship) {
        this(0, name, phone, relationship);
    }

    public int getContactId() {
        return contactId;
    }

    public String getName() {
        return name;
    }

    public String getPhone() {
        return phone;
    }

    public String getRelationship() {
        return relationship;
    }

    public void setName(String name) {
        this.name = name;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }

    public void setRelationship(String relationship) {
        this.relationship = relationship;
    }

    @Override
    public String toString() {
        return "ID: " + contactId +
                " | Name: " + name +
                " | Phone: " + phone +
                " | Relationship: " + relationship;
    }
}
