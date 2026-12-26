package com.example;

import java.util.*;

public class Simulation {

    private List<Person> people = new ArrayList<>();

    private TemporalGraph graph = new TemporalGraph();
    private UnionFind unionFind;
    private ContactTracing contactTracing = new ContactTracing();
    private DFSProcessor dfsProcessor = new DFSProcessor();

    private TestingPolicy testingPolicy = new TestingPolicy();
    private int currentTime = 0;

    // Lockdown variables
    private boolean lockdown = false;
    private double lockdownStrength = 0.50;
    private Random random = new Random();

    // Create the population
    public Simulation(int populationSize) {

        for (int i = 0; i < populationSize; i++) {
            people.add(new Person(i, "Person " + (i + 1)));
        }

        unionFind = new UnionFind(populationSize);
    }

    // Enable or disable lockdown
    public void setLockdown(boolean active, double strength) {

        lockdown = active;

        if (strength < 0) {
            strength = 0;
        }

        if (strength > 1) {
            strength = 1;
        }

        lockdownStrength = strength;
    }

    // Record contact between two people
    public void addContact(int time, int person1, int person2) {

        if (lockdown && random.nextDouble() < lockdownStrength) {
            return;
        }

        graph.addContact(time, person1, person2);
        unionFind.union(person1, person2);
    }

    // Infect a selected person
    public void infectPerson(int personId) {
        people.get(personId).setStatus("Infected");
    }

    // Simulate infection spread at a particular time
    public List<Integer> spreadInfection(int time) {

        List<Integer> newlyInfected = new ArrayList<>();
        Set<Integer> infectedPeople = new HashSet<>();

        for (Person person : people) {
            if (person.getStatus().equals("Infected")) {
                infectedPeople.add(person.getId());
            }
        }

        for (int id : infectedPeople) {

            for (int contact : graph.getContacts(time, id)) {

                Person person = people.get(contact);

                if (person.getStatus().equals("Healthy")) {
                    person.setStatus("Infected");
                    newlyInfected.add(contact);
                }
            }
        }

        currentTime = time;
        return newlyInfected;
    }

    // Trace contacts using Queue
    public List<Integer> traceContacts(int personId, int time) {
        return contactTracing.traceContacts(graph, personId, time);
    }

    // Explore contacts using DFS
    public List<Integer> exploreContacts(int personId, int time) {
        return dfsProcessor.processContacts(graph, personId, time);
    }

    // Check whether two people belong to the same group
    public boolean areConnected(int person1, int person2) {
        return unionFind.find(person1) == unionFind.find(person2);
    }

    public List<Person> getPeople() {
        return people;
    }

    public int getCurrentTime() {
        return currentTime;
    }

    // Select traced contacts for simulated testing
    public List<Integer> testContacts(int personId, int time) {

        List<Integer> traced = traceContacts(personId, time);

        return testingPolicy.selectForTesting(traced);
    }

    // Check whether a person has been selected for testing
    public boolean isPersonTested(int personId) {
        return testingPolicy.isTested(personId);
    }

    // Get all recorded interactions
    public List<TemporalGraph.Interaction> getAllInteractions() {
        return graph.getAllInteractions();
    }
}