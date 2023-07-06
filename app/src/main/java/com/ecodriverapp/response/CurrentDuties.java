package com.ecodriverapp.response;

import org.simpleframework.xml.ElementList;
import org.simpleframework.xml.Root;

import java.util.List;

/**
 * Created by saura on 07-02-2017.
 */
@Root(name = "CurrentDuties", strict = false)
public class CurrentDuties {

    @ElementList(name = "Duty", required = false)
    private List<Duty> duties;

    public List<Duty> getDuties() {
        return duties;
    }

    public void setDuties(List<Duty> duties) {
        this.duties = duties;
    }
}
