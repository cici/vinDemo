package com.example.demo.activity;

import org.springframework.stereotype.Component;

@Component
public class GreetingActivityImpl implements GreetingActivity {

    @Override
    public String composeGreeting(String greeting, String name) {
        return greeting + " " + name + "!";
    }
}
