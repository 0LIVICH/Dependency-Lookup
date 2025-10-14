package ru.netology.repository;

import ru.netology.exception.NotFoundException;
import ru.netology.model.Post;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;

public class InMemoryPostRepository implements PostRepository {
    private final Map<Long, Post> idToPost = new ConcurrentHashMap<>();
    private final AtomicLong idSequence = new AtomicLong(0);

    @Override
    public List<Post> all() {
        Collection<Post> values = idToPost.values();
        return new ArrayList<>(values);
    }

    @Override
    public Optional<Post> getById(long id) {
        return Optional.ofNullable(idToPost.get(id));
    }

    @Override
    public Post save(Post post) {
        if (post.getId() == 0) {
            long newId = idSequence.incrementAndGet();
            Post toSave = new Post(newId, post.getContent());
            idToPost.put(newId, toSave);
            return toSave;
        }

        long id = post.getId();
        // Update existing if present, else strategy: throw NotFound
        return idToPost.compute(id, (key, existing) -> {
            if (existing == null) {
                throw new NotFoundException("Post with id=" + id + " not found");
            }
            existing.setContent(post.getContent());
            return existing;
        });
    }

    @Override
    public void removeById(long id) {
        if (idToPost.remove(id) == null) {
            throw new NotFoundException("Post with id=" + id + " not found");
        }
    }
}


