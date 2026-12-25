package com.example.demo.service;

import com.example.demo.exception.InvalidIdException;
import com.example.demo.exception.UserNotFoundException;
import com.example.demo.repository.UserRepository;
import com.example.demo.repository.UserRepositoryJdbc;
import com.example.demo.entity.User;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Slf4j
@Service
@RequiredArgsConstructor
public class UserService {
    private final UserRepositoryJdbc userRepositoryJdbc;
    private final UserRepository userRepository;

    //    JPA
    //Посмотреть как можно сделать более красиво
    //сделал через метод orElseThrow, он возвращает значение, если оно не нул, иначе exceptionSupplier.get()
    public User getByIdJpa(Long id) {
        if (id == null) {
            throw new InvalidIdException("Id must not be null when search by id");
        }
        Optional<User> userCandidate = userRepository.findById(id);
        return userCandidate.orElseThrow(() -> new UserNotFoundException("User with id = %s was not found".formatted(id)));
//        if (userCandidate.isEmpty()) {
//            throw new RuntimeException();
//        }
//        return userCandidate.get();
    }

    // первая реализация возможна благодаря JpaRepository<User, Long>
    public List<User> getAllJpa() {
        return userRepository.findAll();
    }

//    public List<User> getAllJpa() {
//        List<User> list = new ArrayList<>();
//        for (User user : userRepository.findAll()) {
//            list.add(user);
//        }
//        return list;
//    }

    public void createJpa(User user) {
        if (user.getId() == null) {
            userRepository.save(user);
            log.info("Created user {}", user);
        } else {
            throw new InvalidIdException("User id must be null when creating");
        }
    }

    public User updateJpa(User user) {
        if (user.getId() == null) {
            throw new InvalidIdException("User id must not be null when updating");
        }
        User existingUser = userRepository.findById(user.getId())
                .orElseThrow(() -> new UserNotFoundException("User not found with id: %s".formatted(user.getId())));

        updateFields(user, existingUser);
        User savedUser = userRepository.save(existingUser);
        log.info("Updated user {}", savedUser);
        return savedUser;
    }

    private void updateFields(User source, User target) {
        if (source.getName() != null) {
            target.setName(source.getName());
        }
        if (source.getCity() != null) {
            target.setCity(source.getCity());
        }
        if (source.getDate() != null) {
            target.setDate(source.getDate());
        }
    }


    public void deleteJpa(Long id) {
        if (id != null) {
            userRepository.deleteById(id);
            log.info("Deleted user with id {}", id);
        }
    }


    //    JDBC
    public User getByIdJdbc(long id) {
        return userRepositoryJdbc.getUserById(id);
    }

    public List<User> getAllJdbc() {
        return userRepositoryJdbc.getAllUsers();
    }

    public void createJdbc(User user) {
        userRepositoryJdbc.createUser(user);
    }

    public void updateJdbc(User user) {
        userRepositoryJdbc.updateUser(user);
    }

    public void deleteJdbc(Long id) {
        userRepositoryJdbc.deleteUser(id);
    }
}


