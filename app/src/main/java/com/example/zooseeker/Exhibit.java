package com.example.zooseeker;

import java.util.List;

public class Exhibit {
    public String id, kind, name;
    public List<String> tags;

    Exhibit(String id, String kind, String name, List<String> tags) {
        this.id = id;
        this.kind = kind;
        this.name = name;
        this.tags = tags;
    }
}
