package com.fixittogether.service;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.fixittogether.dto.CommentDto;
import com.fixittogether.dto.CommentRequest;
import com.fixittogether.dto.LikeResponse;
import com.fixittogether.dto.PostDto;
import com.fixittogether.dto.PostRequest;
import com.fixittogether.entity.Comment;
import com.fixittogether.entity.Post;
import com.fixittogether.entity.PostLike;
import com.fixittogether.entity.User;
import com.fixittogether.exception.ApiException;
import com.fixittogether.repository.CommentRepository;
import com.fixittogether.repository.PostLikeRepository;
import com.fixittogether.repository.PostRepository;
import com.fixittogether.repository.UserRepository;

// Rules for the community feed: posts, likes and comments
@Service
public class PostService {

    private final PostRepository postRepository;
    private final PostLikeRepository likeRepository;
    private final CommentRepository commentRepository;
    private final UserRepository userRepository;
    private final FileStorageService fileStorageService;

    public PostService(PostRepository postRepository,
                       PostLikeRepository likeRepository,
                       CommentRepository commentRepository,
                       UserRepository userRepository,
                       FileStorageService fileStorageService) {
        this.postRepository = postRepository;
        this.likeRepository = likeRepository;
        this.commentRepository = commentRepository;
        this.userRepository = userRepository;
        this.fileStorageService = fileStorageService;
    }

    @Transactional(readOnly = true)
    public List<PostDto> findAll(String email) {
        User me = getUser(email);
        return postRepository.findAllByOrderByCreatedAtDesc().stream()
                .map(post -> toDto(post, me))
                .toList();
    }

    @Transactional
    public PostDto create(PostRequest request, String email) {
        User me = getUser(email);

        Post post = new Post();
        post.setUser(me);
        post.setContent(request.content().trim());
        post.setImagePath(fileStorageService.cleanPath(request.imagePath()));

        return toDto(postRepository.save(post), me);
    }

    @Transactional
    public void delete(Long postId, String email) {
        User me = getUser(email);
        Post post = getPost(postId);

        // Only the writer may delete. Its likes and comments are removed by the database (ON DELETE CASCADE).
        if (!post.getUser().getId().equals(me.getId())) {
            throw new ApiException(HttpStatus.FORBIDDEN, "You can only delete your own posts");
        }
        postRepository.delete(post);
    }

    // Click once to like, click again to remove the like
    @Transactional
    public LikeResponse toggleLike(Long postId, String email) {
        User me = getUser(email);
        Post post = getPost(postId);

        var existing = likeRepository.findByPostIdAndUserId(postId, me.getId());
        boolean liked;
        if (existing.isPresent()) {
            likeRepository.delete(existing.get());
            liked = false;
        } else {
            PostLike like = new PostLike();
            like.setPost(post);
            like.setUser(me);
            likeRepository.save(like);
            liked = true;
        }
        return new LikeResponse(liked, likeRepository.countByPostId(postId));
    }

    @Transactional
    public CommentDto addComment(Long postId, CommentRequest request, String email) {
        Comment comment = new Comment();
        comment.setPost(getPost(postId));
        comment.setUser(getUser(email));
        comment.setBody(request.body().trim());

        return toCommentDto(commentRepository.save(comment));
    }

    // ----- helpers -----

    private Post getPost(Long id) {
        return postRepository.findById(id)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Post not found"));
    }

    private User getUser(String email) {
        return userRepository.findByEmail(email)
                .orElseThrow(() -> new ApiException(HttpStatus.UNAUTHORIZED, "Please login again"));
    }

    private PostDto toDto(Post post, User me) {
        List<CommentDto> comments = commentRepository.findByPostIdOrderByCreatedAtAsc(post.getId()).stream()
                .map(this::toCommentDto)
                .toList();

        User author = post.getUser();
        return new PostDto(
                post.getId(), post.getContent(), post.getImagePath(),
                author.getId(), author.getFullName(), author.getUsername(), author.getProfileImagePath(),
                post.getCreatedAt(),
                likeRepository.countByPostId(post.getId()),
                comments.size(),
                likeRepository.existsByPostIdAndUserId(post.getId(), me.getId()),
                author.getId().equals(me.getId()),
                comments);
    }

    private CommentDto toCommentDto(Comment c) {
        return new CommentDto(c.getId(), c.getBody(),
                c.getUser().getFullName(), c.getUser().getUsername(),
                c.getUser().getProfileImagePath(), c.getCreatedAt());
    }
}
