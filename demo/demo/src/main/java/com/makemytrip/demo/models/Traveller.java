package com.makemytrip.demo.models;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class Traveller {
    private String firstName;
    private String lastName;
    private Integer age;
}
