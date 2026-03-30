package com.labpro.controller.components;

public class Address {
    private String country;
    private String postalCode;
    private String city;
    private String street;

    public Address(){
        country = "No country";
        postalCode = "No postal code";
        city = "No city";
        street = "No street";
    }

    public Address(String co, String pos, String ci, String st){
        country = co;
        postalCode = pos;
        city = ci;
        street = st;
    }

    // Getter
    public String getCountry(){ return country; }
    public String getPostalCode(){ return postalCode; }
    public String getCity(){ return city; }
    public String getStreet(){ return street; }

    // Setter
    public void setCountry(String co){ country = co; }
    public void setPostalCode(String pos){ postalCode = pos; }
    public void setCity(String ci){ city = ci; }
    public void setStreet(String st){ street = st; }

    public void print(){
        System.out.println("=== Address ===");
        System.out.println("Country: " + country);
        System.out.println("Postal code: " + postalCode);
        System.out.println("City: " + city);
        System.out.println("Street: " + street);
    }

    public String toString(){
        return street + ", " + city + ", " + country + ", (" + postalCode + ")";
    }

    public boolean isDefault() {
        return "No country".equals(country) &&
                "No postal code".equals(postalCode) &&
                "No city".equals(city) &&
                "No street".equals(street);
    }

    public String addresssString(){
        return this.postalCode + ", " + this.country + ", " + this.city + ", " + this.street;
    }
}
