package com.example;

import java.util.*;

public class TemporalGraph {

    // Stores contacts according to time steps
    private Map<Integer, Map<Integer, List<Integer>>> graph =
            new TreeMap<>();

    // Stores complete interaction history
    private List<Interaction> interactions = new ArrayList<>();

    // Add an interaction between two people
    public void addContact(int time, int person1, int person2) {

        if (time < 0 || person1 < 0 || person2 < 0
                || person1 == person2) {
            return;
        }

        graph.putIfAbsent(time, new HashMap<>());

        graph.get(time).putIfAbsent(person1, new ArrayList<>());
        graph.get(time).putIfAbsent(person2, new ArrayList<>());

        // Avoid duplicate contacts at the same time
        if (!graph.get(time).get(person1).contains(person2)) {

            graph.get(time).get(person1).add(person2);
            graph.get(time).get(person2).add(person1);

            interactions.add(new Interaction(time, person1, person2));
        }
    }

    // Get contacts of a person at a particular time
    public List<Integer> getContacts(int time, int person) {

        return new ArrayList<>(
            graph.getOrDefault(time, Collections.emptyMap())
                 .getOrDefault(person, Collections.emptyList())
        );
    }

    // Get all people who interacted at a particular time
    public Set<Integer> getPeopleAtTime(int time) {

        return new HashSet<>(
            graph.getOrDefault(time, Collections.emptyMap()).keySet()
        );
    }

    // Get all interactions at a particular time
    public List<Interaction> getInteractionsAtTime(int time) {

        List<Interaction> result = new ArrayList<>();

        for (Interaction interaction : interactions) {
            if (interaction.getTime() == time) {
                result.add(interaction);
            }
        }

        return result;
    }

    // Get complete interaction history
    public List<Interaction> getAllInteractions() {
        return new ArrayList<>(interactions);
    }

    // Get all time steps
    public Set<Integer> getTimeSteps() {
        return new TreeSet<>(graph.keySet());
    }

    // Interaction record
    public static class Interaction {

        private int time;
        private int person1;
        private int person2;

        public Interaction(int time, int person1, int person2) {
            this.time = time;
            this.person1 = person1;
            this.person2 = person2;
        }

        public int getTime() {
            return time;
        }

        public int getPerson1() {
            return person1;
        }

        public int getPerson2() {
            return person2;
        }
    }
}
