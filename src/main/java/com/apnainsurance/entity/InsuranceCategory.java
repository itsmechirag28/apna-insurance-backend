package com.apnainsurance.entity;

import java.util.Objects;

public class InsuranceCategory {

    private Integer categoryId;
    private String categoryName;

    public InsuranceCategory() {
    }

    public InsuranceCategory(Integer categoryId, String categoryName) {
        this.categoryId = categoryId;
        this.categoryName = categoryName;
    }

    public Integer getCategoryId() { return categoryId; }
    public void setCategoryId(Integer categoryId) { this.categoryId = categoryId; }
    public String getCategoryName() { return categoryName; }
    public void setCategoryName(String categoryName) { this.categoryName = categoryName; }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof InsuranceCategory that)) return false;
        return Objects.equals(categoryId, that.categoryId);
    }

    @Override
    public int hashCode() { return Objects.hash(categoryId); }

    @Override
    public String toString() {
        return "InsuranceCategory{categoryId=" + categoryId + ", categoryName='" + categoryName + "'}";
    }
}
