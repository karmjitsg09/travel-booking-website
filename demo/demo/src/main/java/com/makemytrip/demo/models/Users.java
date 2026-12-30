package com.makemytrip.demo.models;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Document(collection = "Users")
public class Users {
    @Id
    private String _id;
    private String firstname;
    private String lastname;

    @Indexed(unique = true)
    private String email;

    private String password;
    private String role;
    private String phoneNumber;
}
