package com.walkspring.database;

import com.walkspring.entities.User;
import com.walkspring.enums.UserRole;
import com.walkspring.repositories.UserCrudRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Component;

@Component
public class DatabaseData implements CommandLineRunner {

    private final UserCrudRepository userCrudRepository;

    public DatabaseData(UserCrudRepository userCrudRepository) {
        this.userCrudRepository = userCrudRepository;
    }

    @Override
    public void run(String... args) throws Exception {
        BCryptPasswordEncoder passwordEncoder = new BCryptPasswordEncoder();


        User person01 = new User();
        person01.setUsername("john");
        person01.setEmail("shkb@gmail.com");
        person01.setUserRole(UserRole.ADMIN);
        person01.setEnabled(true);
        person01.setPassword(passwordEncoder.encode("12345"));          //am9objoxMjM0NQ==

        User person02 = new User();
        person02.setUsername("harry");
        person02.setEmail("sjkb@gmail.com");
        person02.setUserRole(UserRole.ADMIN);
        person02.setEnabled(true);
        person02.setPassword(passwordEncoder.encode("passwordForHarry"));   //aGFycnk6cGFzc3dvcmRGb3JIYXJyeQ==

        User person03 = new User();
        person03.setUsername("sally");
        person03.setEmail("shiib@gmail.com");
        person03.setUserRole(UserRole.ADMIN);
        person03.setEnabled(true);
        person03.setPassword(passwordEncoder.encode("i_ll_have_what_she_is_having"));   //c2FsbHk6aV9sbF9oYXZlX3doYXRfc2hlX2lzX2hhdmluZw==

        this.userCrudRepository.save(person01);
        this.userCrudRepository.save(person02);
        this.userCrudRepository.save(person03);

    }
}