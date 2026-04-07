package com.citybus.dto;

import jakarta.validation.constraints.NotBlank;

public class FieldDictionaryRequest {
    @NotBlank
    private String category;
    @NotBlank
    private String dictKey;
    @NotBlank
    private String dictValue;
    @NotBlank
    private String version;

    public String getCategory() {
        return category;
    }

    public void setCategory(String category) {
        this.category = category;
    }

    public String getDictKey() {
        return dictKey;
    }

    public void setDictKey(String dictKey) {
        this.dictKey = dictKey;
    }

    public String getDictValue() {
        return dictValue;
    }

    public void setDictValue(String dictValue) {
        this.dictValue = dictValue;
    }

    public String getVersion() {
        return version;
    }

    public void setVersion(String version) {
        this.version = version;
    }
}
