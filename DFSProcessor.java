package com.example;

import java.util.*;

public class DFSProcessor {

    private Set<Integer> visited = new HashSet<>();
    private List<Integer> processed = new ArrayList<>();

    public List<Integer> processContacts(TemporalGraph graph,
                                        int startPerson, int time) {

        visited.clear();
        processed.clear();

        dfs(graph, startPerson, time);

        return new ArrayList<>(processed);
    }

    private void dfs(TemporalGraph graph, int person, int time) {

        visited.add(person);
        processed.add(person);

        for (int contact : graph.getContacts(time, person)) {

            if (!visited.contains(contact)) {
                dfs(graph, contact, time);
            }
        }
    }
}