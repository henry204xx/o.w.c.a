package com.labpro.controller.components;

public class CustomsInformation {
    private String taxCode;
    private String taxDocument; // filename (.pdf)

    public CustomsInformation(){
        taxCode = "No tax code";
        taxDocument = "No tax document";
    }

    public CustomsInformation(String tc, String td){
        taxCode = tc;
        taxDocument = td;
    }

    // Getter
    public String getTaxCode(){ return taxCode; }
    public String getTaxDocument(){ return taxDocument; }

    // Setter
    public void setTaxCode(String tc){ taxCode = tc; }
    public void setTaxDocument(String td){ taxDocument = td; }

    // Print
    public void print(){
        System.out.println("=== Custom Information ===");
        System.out.println("Tax Code: " + taxCode);
        System.out.println("Tax Document: " + taxDocument);
    }

    public boolean isDefault() {
        return "No tax code".equals(taxCode) &&
                "No tax document".equals(taxDocument);
    }
}
