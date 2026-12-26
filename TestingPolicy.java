package com.example;

import java.util.*;

public class TestingPolicy {

    private Set<Integer> testedPeople = new HashSet<>();

    // Select traced contacts for simulated testing
    public List<Integer> selectForTesting(
            List<Integer> tracedContacts) {

        List<Integer> selected = new ArrayList<>();

        for (int personId : tracedContacts) {

            if (testedPeople.add(personId)) {
                selected.add(personId);
            }
        }

        return selected;
    }

    // Check whether a person has already been tested
    public boolean isTested(int personId) {
        return testedPeople.contains(personId);
    }

    // Reset testing records
    public void reset() {
        testedPeople.clear();
    }
}