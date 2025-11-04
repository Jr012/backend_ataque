package com.example.vulnapp.services;


import com.example.vulnapp.model.User;
import com.example.vulnapp.repository.UserRepository;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
public class UserService {

    private final UserRepository userRepository;

    @PersistenceContext
    private EntityManager em;

    public UserService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    public Optional<User> findByUsername(String username) {
        return userRepository.findByUsername(username);
    }

    public User save(User u) {
        return userRepository.save(u);
    }

    // Método inseguro: construye query nativa concatenando la entrada -> demuestra SQLi
    @Transactional(readOnly = true)
    public List<Object[]> insecureRawQuery(String idParam) {
        String sql = "SELECT id, username, fullname FROM users WHERE id = " + idParam;
        // Esto es deliberadamente inseguro: un atacante puede enviar "1 OR 1=1" o similar
        return em.createNativeQuery(sql).getResultList();
    }
}

