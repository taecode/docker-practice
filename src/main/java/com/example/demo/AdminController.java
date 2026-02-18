package com.example.demo;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/admin")
public class AdminController {

    private final UserRepository userRepository;

    public AdminController(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    @GetMapping("/users")
    public ResponseEntity<?> getUsers() {
        List<Map<String, Object>> users = userRepository.findAll().stream()
                .map(this::toMap)
                .collect(Collectors.toList());
        return ResponseEntity.ok(users);
    }

    @PutMapping("/users/{id}/role")
    public ResponseEntity<?> changeRole(@PathVariable Long id, @RequestBody Map<String, String> body) {
        String newRole = body.get("role");
        if (!"USER".equals(newRole) && !"ADMIN".equals(newRole)) {
            return ResponseEntity.badRequest().body(Map.of("error", "유효하지 않은 역할입니다. (USER 또는 ADMIN)"));
        }
        User user = userRepository.findById(id).orElse(null);
        if (user == null) return ResponseEntity.notFound().build();
        user.setRole(newRole);
        userRepository.save(user);
        return ResponseEntity.ok(toMap(user));
    }

    @PutMapping("/users/{id}/lock")
    public ResponseEntity<?> lockUser(@PathVariable Long id, @RequestBody Map<String, Boolean> body) {
        User user = userRepository.findById(id).orElse(null);
        if (user == null) return ResponseEntity.notFound().build();
        Boolean locked = body.get("locked");
        user.setLocked(Boolean.TRUE.equals(locked));
        userRepository.save(user);
        return ResponseEntity.ok(toMap(user));
    }

    @DeleteMapping("/users/{id}")
    public ResponseEntity<?> deleteUser(@PathVariable Long id,
                                        @AuthenticationPrincipal AuthPrincipal principal) {
        if (principal.getId().equals(id)) {
            return ResponseEntity.badRequest().body(Map.of("error", "자신의 계정은 삭제할 수 없습니다."));
        }
        if (!userRepository.existsById(id)) return ResponseEntity.notFound().build();
        try {
            userRepository.deleteById(id);
        } catch (DataIntegrityViolationException e) {
            return ResponseEntity.badRequest().body(Map.of("error", "게시글·댓글이 있어 삭제할 수 없습니다."));
        }
        return ResponseEntity.ok(Map.of("message", "삭제되었습니다."));
    }

    private Map<String, Object> toMap(User u) {
        Map<String, Object> m = new LinkedHashMap<>();
        m.put("id", u.getId());
        m.put("username", u.getUsername());
        m.put("email", u.getEmail());
        m.put("role", u.getRole());
        m.put("provider", u.getProvider());
        m.put("locked", u.isLocked());
        m.put("createdAt", u.getCreatedAt());
        return m;
    }
}
