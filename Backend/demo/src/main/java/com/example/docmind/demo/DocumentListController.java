package com.example.docmind.demo;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/documents")
public class DocumentListController {

    private final JdbcTemplate jdbcTemplate;

    public DocumentListController(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    @GetMapping("/all")
    public List<Map<String, Object>> getAllDocuments() {

        String sql = """
                SELECT id, file_name, uploaded_at
                FROM documents
                ORDER BY uploaded_at DESC
                """;

        return jdbcTemplate.queryForList(sql);
    }
    @DeleteMapping("/{id}")
    public String deleteDocument(@PathVariable int id) {

        String sql = "DELETE FROM documents WHERE id = ?";

        int rows = jdbcTemplate.update(sql, id);

        if (rows > 0) {
            return "Document deleted successfully!";
        }

        return "Document not found!";
    }
}