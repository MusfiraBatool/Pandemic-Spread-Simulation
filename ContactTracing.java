package com.example;

import java.util.*;

public class ContactTracing {

    private Queue<Integer> queue = new LinkedList<>();
    private Set<Integer> visited = new HashSet<>();

    public List<Integer> traceContacts(TemporalGraph graph,
                                       int startPerson, int time) {

        List<Integer> traced = new ArrayList<>();
        queue.clear();
        visited.clear();

        queue.add(startPerson);
        visited.add(startPerson);

        while (!queue.isEmpty()) {
            int person = queue.poll();
            traced.add(person);

            for (int contact : graph.getContacts(time, person)) {
                if (!visited.contains(contact)) {
                    visited.add(contact);
                    queue.add(contact);
                }
            }
        }

        return traced;
    }
}