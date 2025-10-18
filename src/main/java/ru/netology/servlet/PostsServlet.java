package ru.netology.servlet;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.AnnotationConfigApplicationContext;
import ru.netology.exception.NotFoundException;
import ru.netology.model.Post;
import ru.netology.repository.PostRepository;

import javax.servlet.ServletException;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.PrintWriter;
import java.nio.charset.StandardCharsets;
import java.util.Optional;

public class PostsServlet extends HttpServlet {
    private static final String APPLICATION_JSON = "application/json";
    private static final String PATH_PREFIX = "/api/posts";

    private final Gson gson = new GsonBuilder().create();
    private PostRepository repository;
    private AnnotationConfigApplicationContext applicationContext;

    @Override
    public void init() {
        applicationContext = new AnnotationConfigApplicationContext("ru.netology.config");
        repository = applicationContext.getBean(PostRepository.class);
    }

    @Override
    public void destroy() {
        if (applicationContext != null) {
            applicationContext.close();
        }
    }

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        resp.setCharacterEncoding(StandardCharsets.UTF_8.name());
        resp.setContentType(APPLICATION_JSON);

        String path = req.getPathInfo();
        if (path == null || "/".equals(path)) {
            writeJson(resp, repository.all());
            return;
        }

        String idStr = path.substring(1);
        try {
            long id = Long.parseLong(idStr);
            Optional<Post> post = repository.getById(id);
            if (post.isPresent()) {
                writeJson(resp, post.get());
                return;
            }
            resp.setStatus(HttpServletResponse.SC_NOT_FOUND);
        } catch (NumberFormatException e) {
            resp.setStatus(HttpServletResponse.SC_BAD_REQUEST);
        }
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        resp.setCharacterEncoding(StandardCharsets.UTF_8.name());
        resp.setContentType(APPLICATION_JSON);
        Post incoming = readJson(req, Post.class);
        try {
            Post saved = repository.save(incoming);
            writeJson(resp, saved);
        } catch (NotFoundException e) {
            resp.setStatus(HttpServletResponse.SC_NOT_FOUND);
        }
    }

    @Override
    protected void doDelete(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        String path = req.getPathInfo();
        if (path == null || path.length() <= 1) {
            resp.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            return;
        }
        String idStr = path.substring(1);
        try {
            long id = Long.parseLong(idStr);
            repository.removeById(id);
            resp.setStatus(HttpServletResponse.SC_NO_CONTENT);
        } catch (NumberFormatException e) {
            resp.setStatus(HttpServletResponse.SC_BAD_REQUEST);
        } catch (NotFoundException e) {
            resp.setStatus(HttpServletResponse.SC_NOT_FOUND);
        }
    }

    private void writeJson(HttpServletResponse resp, Object obj) throws IOException {
        try (PrintWriter writer = resp.getWriter()) {
            writer.write(gson.toJson(obj));
        }
    }

    private <T> T readJson(HttpServletRequest req, Class<T> clazz) throws IOException {
        StringBuilder sb = new StringBuilder();
        try (BufferedReader reader = req.getReader()) {
            String line;
            while ((line = reader.readLine()) != null) {
                sb.append(line);
            }
        }
        return gson.fromJson(sb.toString(), clazz);
    }
}


