package com.example.demo;

import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

@Component
public class DataLoader implements CommandLineRunner {

    private final SlotRepository repo;

    public DataLoader(SlotRepository repo) {
        this.repo = repo;
    }

    @Override
    public void run(String... args) {
        if (repo.count() == 0) {
            for (int i = 1; i <= 120; i++) {
                Slot s = new Slot();
                s.setSlotNumber(i);
                s.setBooked(false);
                repo.save(s);
            }
        }
    }
}